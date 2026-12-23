#!/usr/bin/env bash
# Run on the maintainer's machine. Only the public signing changes enter Git.
set -euo pipefail
umask 077
if [[ $# != 3 || ! $1 =~ ^[0-9]+$ ]]; then
  echo "Usage: $0 BUILD_RUN_ID /path/to/unsigned.apk /private/path/release.p12" >&2
  exit 2
fi
run=$1
apk="$(realpath "$2")"
keystore="$(realpath "$3")"
root="$(git rev-parse --show-toplevel)"
cd "$root"
[[ $keystore != "$root/"* ]] || { echo "Keep the keystore outside the repository." >&2; exit 1; }
source_sha=$(git rev-parse HEAD)
version=$(awk -F'"' '/^appVersion = /{print $2}' gradle/libs.versions.toml)
code=$(awk -F'"' '/^appVersionCode = /{print $2}' gradle/libs.versions.toml)
[[ $version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ && $code =~ ^[0-9]+$ ]]
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
checksum() { sha256sum "$1" | cut -d' ' -f1; }
signer=${APKSIGNER:-apksigner}
if "$signer" verify "$apk" >/dev/null 2>&1; then
  echo "Expected an unsigned release from the Build Android workflow." >&2
  exit 1
fi
git -C "$stage" init -q
cp "$apk" "$stage/app.apk"
git -C "$stage" add -f -- app.apk
"$signer" sign --ks "$keystore" --ks-type PKCS12 --ks-key-alias teledrivenew \
  --ks-pass stdin --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true \
  --v4-signing-enabled false --out "$stage/app.apk" "$apk"
"$signer" verify --print-certs "$stage/app.apk" > "$stage/certs"
actual=$(awk '/certificate SHA-256 digest:/{print $NF}' "$stage/certs" | sort -u)
expected=$(cat .github/android-signer.sha256)
[[ $expected =~ ^[a-f0-9]{64}$ && $actual == "$expected" ]] || {
  echo "Signing certificate mismatch. Stopping before release." >&2
  exit 1
}
before=$(checksum "$apk")
after=$(checksum "$stage/app.apk")
git -C "$stage" -c core.bigFileThreshold=512m diff --binary --no-ext-diff --no-textconv -- app.apk > "$stage/signature.patch"
# A signature and ZIP bookkeeping should take only a small delta.
[[ $(wc -c < "$stage/signature.patch") -lt 131072 ]]
git -C "$stage" restore app.apk
git -C "$stage" apply "$stage/signature.patch"
[[ $(checksum "$stage/app.apk") == "$after" ]]
release=.github/android-release
mkdir -p "$release"
cp "$stage/signature.patch" "$release/signature.patch"
jq -n --argjson run "$run" --arg commit "$source_sha" --arg version "$version" \
  --argjson code "$code" --arg unsigned "$before" --arg signed "$after" \
  '{run: $run, commit: $commit, version: $version, code: $code, unsigned: $unsigned, signed: $signed}' \
  > "$release/manifest.json"
dest="$(dirname "$apk")/TeleDrive-$version-universal.apk"
cp "$stage/app.apk" "$dest"
printf '%s  %s\n' "$after" "$(basename "$dest")" | tee "$dest.sha256"
echo "Review the release notes, manifest and public signature before pushing."

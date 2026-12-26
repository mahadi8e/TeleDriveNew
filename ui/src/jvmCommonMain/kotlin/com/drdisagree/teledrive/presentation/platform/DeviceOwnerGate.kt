package com.drdisagree.teledrive.presentation.platform

import androidx.compose.runtime.staticCompositionLocalOf

/** Platforms without a secure lock confirm immediately, or there would be no way to recover. */
fun interface DeviceOwnerGate {

    fun require(
        title: String,
        subtitle: String,
        onDenied: (String?) -> Unit,
        onConfirmed: () -> Unit
    )
}

val LocalDeviceOwnerGate = staticCompositionLocalOf<DeviceOwnerGate> {
    error("DeviceOwnerGate is not provided")
}

/** Null on desktop; Android checks the configured system lock and denies on verification errors. */
val LocalHiddenFilesGate = staticCompositionLocalOf<DeviceOwnerGate?> {
    error("HiddenFilesGate is not provided")
}

/** Enabling is immediate; disabling must be confirmed by the configured device lock. */
internal fun requestHiddenFilesLockChange(
    enabled: Boolean,
    gate: DeviceOwnerGate,
    title: String,
    subtitle: String,
    onDenied: (String?) -> Unit,
    onChanged: (Boolean) -> Unit
) {
    if (enabled) {
        onChanged(true)
    } else {
        gate.require(title, subtitle, onDenied) { onChanged(false) }
    }
}

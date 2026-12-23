package com.drdisagree.teledrive.core.common

/**
 * Last line of defence for logs: call sites should never log secrets, but any
 * message or exception text that reaches SafeLog / the debug log file is
 * scrubbed of the shapes secrets and personal data take — login links, URLs
 * with query strings, absolute file paths, e-mail addresses, phone/chat ids
 * and long hex tokens.
 */
object LogRedactor {

    private val url = Regex("""(?i)\b(?:https?|tg|content|file|socks5?)://\S+""")
    private val sensitive = Regex(
        """(?i)\b(?:api[_ -]?(?:id|hash|key)|[a-z_]*token|otp|code|password|passphrase|secret|phone|chat(?:id)?|proxy|session)\b["']?\s*[:= ]\s*.+"""
    )
    private val unixPath = Regex("""(?:^|[\s=('"])/[^\r\n]*""")
    private val opaque = Regex("""[A-Za-z0-9_+/=-]{24,}""")
    private val windowsPath = Regex("""[A-Za-z]:\\(?:[\w.\- ]+\\)*[\w.\- ]*""")
    private val email = Regex("""[\w.+-]+@[\w-]+\.[\w.]+""")
    private val shortCode = Regex("""\b\d{4,7}\b""")
    private val longDigits = Regex("""\+?\d[\d\s\-]{6,}\d""")

    fun redact(text: String): String = text
        .replace(url, "[link]")
        .replace(sensitive, "[private]")
        .replace(opaque, "[secret]")
        .replace(windowsPath, "[path]")
        .replace(unixPath, "[path]")
        .replace(email, "[email]")
        .replace(longDigits, "[id]")
        .replace(shortCode, "[code]")
}

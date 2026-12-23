package com.drdisagree.teledrive.core.common

import org.junit.Assert.assertFalse
import org.junit.Test

class LogRedactorTest {

    @Test
    fun `short login codes and host-only URL queries are hidden`() {
        val samples = listOf("OTP=12345", "api_hash=private", "https://example.org?token=abc", "tg://login?token=abc")
        for (sample in samples) {
            val result = LogRedactor.redact(sample)
            assertFalse(result.contains("12345") || result.contains("abc") || result.contains("=private"))
        }
    }

    @Test
    fun `secrets and personal data are scrubbed`() {
        val secret = "0123456789abcdef0123456789abcdef"
        val line = LogRedactor.redact(
            "login tg://login?token=abc123 phone +8801712345678 chat -1001234567890 " +
                "path /storage/emulated/0/DCIM/secret.jpg mail user@example.com hash $secret " +
                "url https://example.com/path?token=abc123"
        )
        assertFalse(line.contains("abc123"))
        assertFalse(line.contains("1712345678"))
        assertFalse(line.contains("1001234567890"))
        assertFalse(line.contains("secret.jpg"))
        assertFalse(line.contains("user@example.com"))
        assertFalse(line.contains(secret))
    }
}

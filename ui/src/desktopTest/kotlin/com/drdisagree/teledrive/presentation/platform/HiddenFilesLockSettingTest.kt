package com.drdisagree.teledrive.presentation.platform

import com.drdisagree.teledrive.domain.model.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HiddenFilesLockSettingTest {
    @Test
    fun defaultHiddenLockIsSeparateFromAppLock() {
        val prefs = UserPreferences()
        assertTrue(prefs.hiddenFilesLockEnabled)
        assertEquals(false, prefs.appLockEnabled)
        assertEquals(false, prefs.copy(hiddenFilesLockEnabled = false).appLockEnabled)
    }

    @Test
    fun enablingDoesNotRequireVerification() {
        val gate = DeviceOwnerGate { _, _, _, _ -> error("enabling requested verification") }
        var changed: Boolean? = null
        requestHiddenFilesLockChange(true, gate, "", "", {}) { changed = it }
        assertEquals(true, changed)
    }

    @Test
    fun disablingIsNotAppliedUntilConfirmed() {
        var changed: Boolean? = null
        lateinit var confirm: () -> Unit
        lateinit var deny: (String?) -> Unit
        val gate = DeviceOwnerGate { _, _, onDenied, onConfirmed ->
            deny = onDenied
            confirm = onConfirmed
        }
        requestHiddenFilesLockChange(false, gate, "", "", {}) { changed = it }
        assertEquals(null, changed)
        deny(null)
        assertEquals(null, changed)
        requestHiddenFilesLockChange(false, gate, "", "", {}) { changed = it }
        confirm()
        assertEquals(false, changed)
    }
}

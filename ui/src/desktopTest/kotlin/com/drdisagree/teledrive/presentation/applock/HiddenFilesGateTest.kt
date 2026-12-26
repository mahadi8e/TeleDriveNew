package com.drdisagree.teledrive.presentation.applock

import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.drdisagree.teledrive.presentation.platform.DeviceOwnerGate
import com.drdisagree.teledrive.presentation.platform.LocalHiddenFilesGate
import org.junit.Rule
import org.junit.Test

class HiddenFilesGateTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun hiddenContentIsNotComposedUntilBiometricSuccess() {
        lateinit var confirmed: () -> Unit
        lateinit var denied: (String?) -> Unit
        val gate = DeviceOwnerGate { _, _, onDenied, onConfirmed ->
            denied = onDenied
            confirmed = onConfirmed
        }
        rule.setContent {
            CompositionLocalProvider(LocalHiddenFilesGate provides gate) {
                HiddenFilesGate(onBack = {}) { Text("private file fixture") }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("private file fixture").assertDoesNotExist()
        rule.runOnIdle { denied("Biometric verification unavailable") }
        rule.onNodeWithText("private file fixture").assertDoesNotExist()
        rule.onNodeWithText("Biometric verification unavailable").assertExists()
        // A fresh gate is required to unlock; no content was displayed on denial.
    }

    @Test
    fun confirmedBiometricRevealsCollection() {
        lateinit var confirmed: () -> Unit
        val gate = DeviceOwnerGate { _, _, _, onConfirmed -> confirmed = onConfirmed }
        rule.setContent {
            CompositionLocalProvider(LocalHiddenFilesGate provides gate) {
                HiddenFilesGate(onBack = {}) { Text("private file fixture") }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("private file fixture").assertDoesNotExist()
        rule.runOnIdle { confirmed() }
        rule.onNodeWithText("private file fixture").assertExists()
    }

    @Test
    fun unsecuredPhoneOpensCollectionWithoutAnAuthenticationPrompt() {
        val gate = DeviceOwnerGate { _, _, _, onConfirmed -> onConfirmed() }
        rule.setContent {
            CompositionLocalProvider(LocalHiddenFilesGate provides gate) {
                HiddenFilesGate(onBack = {}) { Text("private file fixture") }
            }
        }
        rule.onNodeWithText("private file fixture").assertExists()
    }

    @Test
    fun disabledHiddenLockNeverShowsAuthenticationPrompt() {
        val gate = DeviceOwnerGate { _, _, _, _ -> error("disabled lock requested authentication") }
        rule.setContent {
            CompositionLocalProvider(LocalHiddenFilesGate provides gate) {
                HiddenFilesGate(onBack = {}, lockEnabled = false) { Text("private file fixture") }
            }
        }
        rule.onNodeWithText("private file fixture").assertExists()
    }

    @Test
    fun desktopCollectionRemainsUnchanged() {
        rule.setContent {
            CompositionLocalProvider(LocalHiddenFilesGate provides null) {
                HiddenFilesGate(onBack = {}) { Text("private file fixture") }
            }
        }
        rule.onNodeWithText("private file fixture").assertExists()
    }

    @Test
    fun navigationWithinHiddenSessionDoesNotReprompt() {
        val screen = mutableIntStateOf(0)
        val authorization = HiddenFilesAuthorization()
        var prompts = 0
        lateinit var confirm: () -> Unit
        val gate = DeviceOwnerGate { _, _, _, onConfirmed ->
            prompts++
            confirm = onConfirmed
        }
        rule.setContent {
            CompositionLocalProvider(LocalHiddenFilesGate provides gate) {
                key(screen.intValue) {
                    HiddenFilesGate(onBack = {}, authorization = authorization) {
                        Text("hidden screen ${screen.intValue}")
                    }
                }
            }
        }
        rule.waitForIdle()
        rule.runOnIdle { confirm() }
        rule.onNodeWithText("hidden screen 0").assertExists()
        rule.runOnIdle { screen.intValue = 1 }
        rule.onNodeWithText("hidden screen 1").assertExists()
        rule.runOnIdle { screen.intValue = 2 }
        rule.onNodeWithText("hidden screen 2").assertExists()
        rule.runOnIdle { screen.intValue = 1 }
        rule.onNodeWithText("hidden screen 1").assertExists()
        rule.runOnIdle { screen.intValue = 0 }
        rule.onNodeWithText("hidden screen 0").assertExists()
        rule.runOnIdle { assertEquals(1, prompts) }
    }

    @Test
    fun backgroundRevokesAuthorizationAndForegroundAsksAgain() {
        val authorization = HiddenFilesAuthorization()
        var prompts = 0
        lateinit var confirm: () -> Unit
        val gate = DeviceOwnerGate { _, _, _, onConfirmed ->
            prompts++
            confirm = onConfirmed
        }
        rule.setContent {
            CompositionLocalProvider(LocalHiddenFilesGate provides gate) {
                HiddenFilesGate(onBack = {}, authorization = authorization) { Text("hidden child") }
            }
        }
        rule.waitForIdle()
        rule.runOnIdle { confirm() }
        rule.onNodeWithText("hidden child").assertExists()
        rule.runOnIdle { authorization.onStopped() }
        rule.onNodeWithText("hidden child").assertDoesNotExist()
        rule.runOnIdle { assertEquals(1, prompts); authorization.onStarted() }
        rule.waitForIdle()
        rule.onNodeWithText("hidden child").assertDoesNotExist()
        rule.runOnIdle { assertEquals(2, prompts); confirm() }
        rule.onNodeWithText("hidden child").assertExists()
    }

    @Test
    fun staleCallbackCannotUnlockNewSession() {
        val first = HiddenFilesAuthorization()
        val pending = requireNotNull(first.beginAuthentication())
        first.invalidate()
        first.confirm(pending)
        assertFalse(first.unlocked)
        val next = HiddenFilesAuthorization()
        assertFalse(next.unlocked)
        next.confirm(requireNotNull(next.beginAuthentication()))
        assertTrue(next.unlocked)
    }

    @Test
    fun systemCredentialCanPauseHostButContentStaysLockedUntilForeground() {
        val authorization = HiddenFilesAuthorization()
        val token = requireNotNull(authorization.beginAuthentication())
        authorization.onStopped()
        authorization.confirm(token)
        assertFalse(authorization.unlocked)
        authorization.onStarted()
        assertTrue(authorization.unlocked)
    }
}

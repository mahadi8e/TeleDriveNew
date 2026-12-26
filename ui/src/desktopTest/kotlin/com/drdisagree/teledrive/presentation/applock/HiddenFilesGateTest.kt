package com.drdisagree.teledrive.presentation.applock

import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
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
}

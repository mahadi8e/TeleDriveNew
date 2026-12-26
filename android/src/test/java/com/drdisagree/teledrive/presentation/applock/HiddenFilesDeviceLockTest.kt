package com.drdisagree.teledrive.presentation.applock

import androidx.biometric.BiometricManager
import org.junit.Assert.assertEquals
import org.junit.Test

class HiddenFilesDeviceLockTest {
    @Test
    fun onlyAnExplicitlyUnsecuredDeviceOpensDirectly() {
        assertEquals(HiddenFilesLockAction.OPEN, hiddenFilesLockAction(false))
        assertEquals(HiddenFilesLockAction.AUTHENTICATE, hiddenFilesLockAction(true))
        assertEquals(HiddenFilesLockAction.DENY, hiddenFilesLockAction(null))
    }

    @Test
    fun newerDevicesAllowStrongBiometricOrScreenCredential() {
        val expected = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        assertEquals(expected, hiddenFilesAuthenticators(30))
        assertEquals(expected, hiddenFilesAuthenticators(37))
    }

    @Test
    fun olderDevicesUseSupportedBiometricOrCredentialCombination() {
        val expected = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        for (sdk in 26..29) assertEquals(expected, hiddenFilesAuthenticators(sdk))
    }
}

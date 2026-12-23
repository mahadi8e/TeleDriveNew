package com.drdisagree.teledrive.core.transfer

import com.drdisagree.teledrive.core.network.NetworkStatus
import com.drdisagree.teledrive.core.power.PowerMonitor
import com.drdisagree.teledrive.domain.model.BackupTrigger
import com.drdisagree.teledrive.domain.model.UserPreferences
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupConditionsTest {
    @Test fun automaticScansRequireConsentPowerAndNetwork() {
        val prefs = UserPreferences(onboardingComplete = true, autoBackupEnabled = true, backupWifiOnly = true)
        fun allowed(status: NetworkStatus, plugged: Boolean, low: Boolean) = BackupConditions(
            FakeNetworkMonitor(status), object : PowerMonitor {
                override fun isCharging() = plugged
                override fun isBatteryLow() = low
                override val charging = flowOf(plugged)
            }
        ).allowsScan(prefs.copy(backupChargingOnly = true), BackupTrigger.SCHEDULED)
        assertFalse(allowed(NetworkStatus.UNAVAILABLE, true, false))
        assertFalse(allowed(NetworkStatus.METERED, true, false))
        assertFalse(allowed(NetworkStatus.UNMETERED, false, false))
        assertFalse(allowed(NetworkStatus.UNMETERED, true, true))
        assertTrue(allowed(NetworkStatus.UNMETERED, true, false))
    }
}

package com.drdisagree.teledrive.core.transfer

import com.drdisagree.teledrive.core.network.NetworkMonitor
import com.drdisagree.teledrive.core.network.NetworkStatus
import com.drdisagree.teledrive.core.power.PowerMonitor
import com.drdisagree.teledrive.domain.model.BackupTrigger
import com.drdisagree.teledrive.domain.model.UserPreferences
import com.drdisagree.teledrive.domain.model.permitsBackup

class BackupConditions(private val network: NetworkMonitor, private val power: PowerMonitor) {
    fun allowsScan(prefs: UserPreferences, trigger: BackupTrigger): Boolean {
        if (trigger == BackupTrigger.MANUAL) return true
        if (!prefs.permitsBackup(trigger)) return false
        val status = network.currentStatus()
        if (status == NetworkStatus.UNAVAILABLE ||
            (status == NetworkStatus.METERED && !prefs.allowMeteredTransfers)
        ) return false
        return !power.isBatteryLow() && BackupGate.hold(prefs, status, power.isCharging()) == null
    }
}

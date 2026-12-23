package com.drdisagree.teledrive.core.transfer

import com.drdisagree.teledrive.domain.model.UserPreferences
import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import com.drdisagree.teledrive.core.update.UpdateCheckWorker

class WorkMaintenanceScheduler(
    private val context: Context,
    private val mediaTriggerScheduler: MediaTriggerScheduler
) : MaintenanceScheduler {

    @Volatile private var hasReadableTargets = false

    fun updateBackupTargets(available: Boolean, prefs: UserPreferences) {
        hasReadableTargets = available
        scheduleBackups(
            available && prefs.backupIntervalHours > 0, prefs.backupIntervalHours,
            prefs.backupWifiOnly || !prefs.allowMeteredTransfers, prefs.backupChargingOnly,
            prefs.instantBackupEnabled
        )
    }

    override fun cancelAutomaticWork() {
        hasReadableTargets = false
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(TrashCleanupWorker.UNIQUE_NAME)
        workManager.cancelUniqueWork(CacheCleanupWorker.UNIQUE_NAME)
        workManager.cancelUniqueWork(UpdateCheckWorker.UNIQUE_NAME)
        mediaTriggerScheduler.cancel()
        workManager.cancelUniqueWork(MediaWatchWorker.UNIQUE_NAME)
        workManager.cancelUniqueWork(MediaSweepWorker.UNIQUE_NAME)
        workManager.cancelUniqueWork(ScheduledBackupWorker.UNIQUE_NAME)
        workManager.cancelUniqueWork(com.drdisagree.teledrive.core.publish.PublishOutboxWorker.UNIQUE_NAME)
        workManager.cancelUniqueWork(TransferQueueWorker.UNIQUE_NAME)
        workManager.cancelUniqueWork(BackupResumeWorker.UNIQUE_NAME)
    }

    override fun scheduleUpdateCheck(enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (!enabled) {
            workManager.cancelUniqueWork(UpdateCheckWorker.UNIQUE_NAME)
            return
        }
        workManager.enqueueUniquePeriodicWork(
            UpdateCheckWorker.UNIQUE_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<UpdateCheckWorker>(1, TimeUnit.DAYS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
        )
    }

    override fun scheduleAll(
        backupEnabled: Boolean,
        backupIntervalHours: Int,
        wifiOnly: Boolean,
        chargingOnly: Boolean,
        instantBackup: Boolean,
        updateChecks: Boolean
    ) {
        val workManager = WorkManager.getInstance(context)

        scheduleBackups(backupEnabled && hasReadableTargets, backupIntervalHours, wifiOnly, chargingOnly, instantBackup)
        scheduleUpdateCheck(updateChecks)

        workManager.enqueueUniquePeriodicWork(
            TrashCleanupWorker.UNIQUE_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<TrashCleanupWorker>(1, TimeUnit.DAYS).build()
        )

        workManager.enqueueUniquePeriodicWork(
            CacheCleanupWorker.UNIQUE_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<CacheCleanupWorker>(1, TimeUnit.DAYS).build()
        )
    }

    private fun scheduleBackups(
        backupEnabled: Boolean,
        backupIntervalHours: Int,
        wifiOnly: Boolean,
        chargingOnly: Boolean,
        instantBackup: Boolean
    ) {
        val workManager = WorkManager.getInstance(context)
        if (backupEnabled && instantBackup) {
            mediaTriggerScheduler.schedule()
        } else {
            mediaTriggerScheduler.cancel()
            workManager.cancelUniqueWork(MediaWatchWorker.UNIQUE_NAME)
        }

        if (backupEnabled && instantBackup) {
            workManager.enqueueUniquePeriodicWork(
                MediaSweepWorker.UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<MediaSweepWorker>(
                    SWEEP_INTERVAL_MINUTES,
                    TimeUnit.MINUTES
                ).setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(
                            if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
                        )
                        .setRequiresCharging(chargingOnly)
                        .setRequiresBatteryNotLow(true)
                        .build()
                ).build()
            )
        } else {
            workManager.cancelUniqueWork(MediaSweepWorker.UNIQUE_NAME)
        }

        if (backupEnabled) {
            val interval = backupIntervalHours.coerceAtLeast(1).toLong()
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(
                    if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
                )
                .setRequiresCharging(chargingOnly)
                .setRequiresBatteryNotLow(true)
                .build()
            workManager.enqueueUniquePeriodicWork(
                ScheduledBackupWorker.UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<ScheduledBackupWorker>(interval, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .build()
            )
        } else {
            workManager.cancelUniqueWork(ScheduledBackupWorker.UNIQUE_NAME)
        }
    }

    private companion object {
        /** Fast path is the media trigger; this is the floor under it. */
        const val SWEEP_INTERVAL_MINUTES = 60L
    }
}

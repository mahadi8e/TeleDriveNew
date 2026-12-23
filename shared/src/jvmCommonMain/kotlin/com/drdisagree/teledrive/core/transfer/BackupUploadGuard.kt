package com.drdisagree.teledrive.core.transfer

import com.drdisagree.teledrive.core.files.DownloadWriter
import com.drdisagree.teledrive.core.files.DriveFolderMapper
import com.drdisagree.teledrive.data.local.dao.BackupDao
import com.drdisagree.teledrive.data.local.dao.FileDao
import com.drdisagree.teledrive.data.local.entity.BackupRecordEntity
import com.drdisagree.teledrive.data.local.entity.TransferEntity
import com.drdisagree.teledrive.domain.model.BackupSessionStatus
import com.drdisagree.teledrive.domain.model.DriveChannel
import com.drdisagree.teledrive.domain.model.permitsBackup
import com.drdisagree.teledrive.domain.repository.ChannelRepository
import com.drdisagree.teledrive.domain.repository.SettingsRepository
import com.drdisagree.teledrive.domain.repository.TrashRepository
import java.io.File
import kotlinx.coroutines.flow.first

/** Re-read the selected source and drive for each send, including resumed parts. */
class BackupUploadGuard(
    private val backups: BackupDao,
    private val files: FileDao,
    private val channels: ChannelRepository,
    private val settings: SettingsRepository,
    private val downloads: DownloadWriter,
    private val trash: TrashRepository
) {
    private suspend fun selectedRoots(chatId: Long, source: File): Pair<DriveChannel, List<String>>? {
        val drive = channels.observeChannels().first().firstOrNull { it.chatId == chatId } ?: return null
        if (drive.needsEncryptionChoice || (drive.encryptUploads && !drive.keyReady)) return null
        val path = source.canonicalPath
        if (downloads.downloadRoot()?.let { DriveFolderMapper.isInside(path, it.canonicalPath) } == true) {
            return null
        }
        val roots = drive.backingUpFolders.filter {
            DriveFolderMapper.isInside(source.absolutePath, it) &&
                    DriveFolderMapper.isInside(path, File(it).canonicalPath)
        }
        return (drive to roots).takeIf { roots.isNotEmpty() }
    }

    suspend fun allows(row: TransferEntity, chatId: Long, source: File): Boolean {
        if (row.chatId != chatId || !source.isFile || !source.canRead()) return false
        val file = row.fileId?.let { files.byId(it) } ?: return false
        if (file.chatId != chatId || file.localPath != source.absolutePath || file.trashedAt != null) return false
        val session = row.backupSessionId?.let { backups.sessionById(it) } ?: return false
        val prefs = settings.preferences.first()
        return session.status == BackupSessionStatus.RUNNING && prefs.onboardingComplete &&
                prefs.permitsBackup(session.trigger) && selectedRoots(chatId, source) != null
    }

    /** Prefer retaining both copies if verification, the record or the selection changed. */
    suspend fun commit(record: BackupRecordEntity, check: UploadCheck) {
        val chatId = requireNotNull(record.chatId)
        val previous = backups.recordByPath(record.sourcePath, chatId)
        backups.upsertRecord(record)
        if (check != UploadCheck.VERIFIED || previous?.fileId == null || previous.fileId == record.fileId) return
        val (drive, roots) = selectedRoots(chatId, File(record.sourcePath)) ?: return
        if (roots.none { it in drive.replacingBackupFolders }) return
        val old = files.byId(previous.fileId) ?: return
        val replacement = record.fileId?.let { files.byId(it) } ?: return
        if (old.chatId != chatId || replacement.chatId != chatId ||
            replacement.messageId == null || old.messageId == null || old.messageId == replacement.messageId ||
            old.trashedAt != null || replacement.trashedAt != null || old.localPath != null
        ) return
        trash.moveFilesToTrash(listOf(old.id))
    }
}

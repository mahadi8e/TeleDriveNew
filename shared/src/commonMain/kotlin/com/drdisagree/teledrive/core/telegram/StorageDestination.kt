package com.drdisagree.teledrive.core.telegram

/** A private channel may still have subscribers or a linked discussion group. */
object StorageDestination {
    fun requireSafe(isChannel: Boolean, ownerPrivate: Boolean, isDrive: Boolean, members: Int, linked: Boolean) {
        if (!isChannel || !ownerPrivate || !isDrive) {
            throw TelegramException(403, "Upload blocked. Select a private TeleDrive channel you own.")
        }
        if (members != 1 || linked) {
            throw TelegramException(403, "Upload blocked. Check channel members and linked groups. Only you may have access.")
        }
    }
}

package com.drdisagree.teledrive.presentation.platform

import android.content.Context

/** A package name alone cannot authenticate a recipient of the QR login token.
 * Keep the token on screen for scanning from an already signed-in device. */
class AndroidTelegramLinkOpener(
    @Suppress("UNUSED_PARAMETER") context: Context
) : TelegramLinkOpener {
    override val canOpenTelegram: Boolean = false
    override fun open(link: String): Boolean = false
}

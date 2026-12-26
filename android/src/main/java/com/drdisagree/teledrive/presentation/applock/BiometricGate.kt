package com.drdisagree.teledrive.presentation.applock

import android.app.KeyguardManager
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/** Falls through without a secure lock, or there would be no way to recover. */
fun requireDeviceOwner(
    activity: FragmentActivity?,
    title: String,
    subtitle: String,
    onDenied: (String?) -> Unit = {},
    onConfirmed: () -> Unit
) {
    val host = activity ?: run {
        onConfirmed()
        return
    }
    val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
    if (BiometricManager.from(host).canAuthenticate(authenticators) !=
        BiometricManager.BIOMETRIC_SUCCESS
    ) {
        onConfirmed()
        return
    }

    val prompt = BiometricPrompt(
        host,
        ContextCompat.getMainExecutor(host),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onConfirmed()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                val silent = errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_CANCELED
                onDenied(if (silent) null else errString.toString())
            }
        }
    )
    prompt.authenticate(
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(authenticators)
            .build()
    )
}

/** Distinguish an explicitly unsecured device from unavailable lock information. */
internal enum class HiddenFilesLockAction { OPEN, AUTHENTICATE, DENY }

internal fun hiddenFilesLockAction(isDeviceSecure: Boolean?): HiddenFilesLockAction =
    when (isDeviceSecure) {
        false -> HiddenFilesLockAction.OPEN
        true -> HiddenFilesLockAction.AUTHENTICATE
        null -> HiddenFilesLockAction.DENY
    }

/** Android 10 and older do not support STRONG + DEVICE_CREDENTIAL together. */
internal fun hiddenFilesAuthenticators(sdk: Int): Int =
    (if (sdk >= Build.VERSION_CODES.R) {
        BiometricManager.Authenticators.BIOMETRIC_STRONG
    } else {
        BiometricManager.Authenticators.BIOMETRIC_WEAK
    }) or BiometricManager.Authenticators.DEVICE_CREDENTIAL

/** Use the system lock independently of App Lock. Only an unsecured device opens directly. */
fun requireHiddenFilesDeviceLock(
    activity: FragmentActivity?,
    title: String,
    subtitle: String,
    unavailableMessage: String,
    onDenied: (String?) -> Unit,
    onConfirmed: () -> Unit
) {
    val host = activity ?: run {
        onDenied(unavailableMessage)
        return
    }
    val secure = try {
        host.getSystemService(KeyguardManager::class.java)?.isDeviceSecure
    } catch (_: RuntimeException) {
        null
    }
    when (hiddenFilesLockAction(secure)) {
        HiddenFilesLockAction.OPEN -> {
            onConfirmed()
            return
        }
        HiddenFilesLockAction.DENY -> {
            onDenied(unavailableMessage)
            return
        }
        HiddenFilesLockAction.AUTHENTICATE -> Unit
    }

    try {
        val prompt = BiometricPrompt(
            host,
            ContextCompat.getMainExecutor(host),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onConfirmed()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    val cancelled = errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                            errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                            errorCode == BiometricPrompt.ERROR_CANCELED
                    onDenied(if (cancelled) null else errString.toString())
                }
            }
        )
        // With DEVICE_CREDENTIAL the system supplies its own fallback action.
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setAllowedAuthenticators(hiddenFilesAuthenticators(Build.VERSION.SDK_INT))
                .build()
        )
    } catch (_: RuntimeException) {
        onDenied(unavailableMessage)
    }
}

package com.kadhafi.smartklip.feature.collections

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Prompts the user with biometric or device-credential authentication before opening a private collection.
 */
internal fun authenticatePrivateCollection(
    context: Context,
    collectionName: String,
    onAuthenticated: () -> Unit,
) {
    val activity = context.findFragmentActivity()
    if (activity == null) {
        onAuthenticated()
        return
    }

    val authenticators =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
    val canAuthenticate =
        BiometricManager.from(context).canAuthenticate(authenticators) ==
            BiometricManager.BIOMETRIC_SUCCESS

    if (!canAuthenticate) {
        onAuthenticated()
        return
    }

    val executor = ContextCompat.getMainExecutor(context)
    val prompt =
        BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onAuthenticated()
                }
            },
        )

    val promptInfo =
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock \"$collectionName\"")
            .setSubtitle("Authenticate to view private bookmarks")
            .setAllowedAuthenticators(authenticators)
            .build()

    prompt.authenticate(promptInfo)
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? =
    when (this) {
        is FragmentActivity -> this
        is ContextWrapper -> baseContext.findFragmentActivity()
        else -> null
    }

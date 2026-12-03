package com.kadhafi.smartklip

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import com.kadhafi.smartklip.feature.quicksave.QuickSaveSheet
import dagger.hilt.android.AndroidEntryPoint

/**
 * Translucent share receiver activity launched from Android's system Share Sheet.
 * Finishes immediately after saving or dismissing to guarantee zero retained Activity leaks.
 */
@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sharedText =
            if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
                intent.getStringExtra(Intent.EXTRA_TEXT)
            } else {
                null
            }

        setContent {
            SmartKlipTheme {
                QuickSaveSheet(
                    initialSharedText = sharedText,
                    onDismiss = { finish() },
                    onSaved = { alreadyExisted ->
                        val message = if (alreadyExisted) "Klip already saved" else "Saved to Smart Klip"
                        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
                        finish()
                    },
                )
            }
        }
    }
}

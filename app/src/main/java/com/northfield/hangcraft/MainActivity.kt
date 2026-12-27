package com.northfield.hangcraft

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.hangcraft.ui.HangCraftStudioScreen
import com.northfield.hangcraft.ui.StudioAction
import com.northfield.hangcraft.ui.StudioModal
import com.northfield.hangcraft.ui.StudioViewModel
import com.northfield.hangcraft.ui.theme.HangCraftTheme

class MainActivity : ComponentActivity() {
    private val studioViewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            val uiState by studioViewModel.uiState.collectAsStateWithLifecycle()
            HangCraftTheme(
                dynamicColor = uiState.preferences.dynamicColorEnabled,
            ) {
                HangCraftStudioScreen(viewModel = studioViewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        studioViewModel.onResume()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            ACTION_NEW_WALL -> studioViewModel.dispatch(StudioAction.OpenModal(StudioModal.WALL_LIBRARY))
            ACTION_CALIBRATE_WALL -> studioViewModel.dispatch(StudioAction.OpenModal(StudioModal.CALIBRATOR))
            Intent.ACTION_SEND -> {
                val uri = extractSingleStreamUri(intent)
                if (uri != null) {
                    studioViewModel.dispatch(StudioAction.ImportSharedImages(listOf(uri)))
                }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val uris = extractMultipleStreamUris(intent)
                if (uris.isNotEmpty()) {
                    studioViewModel.dispatch(StudioAction.ImportSharedImages(uris))
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun extractSingleStreamUri(intent: Intent): Uri? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }
    }

    @Suppress("DEPRECATION")
    private fun extractMultipleStreamUris(intent: Intent): List<Uri> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
        } else {
            intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
        }
    }

    companion object {
        const val ACTION_NEW_WALL = "com.northfield.hangcraft.ACTION_NEW_WALL"
        const val ACTION_CALIBRATE_WALL = "com.northfield.hangcraft.ACTION_CALIBRATE_WALL"
    }
}

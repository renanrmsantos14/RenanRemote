package br.renan.renanremote

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import br.renan.renanremote.ir.IrSender
import br.renan.renanremote.ui.RemoteScreen
import br.renan.renanremote.update.UpdateViewModel

class MainActivity : ComponentActivity() {
    private val ir by lazy { IrSender(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = RemoteColors) {
                val context = LocalContext.current
                val updates: UpdateViewModel = viewModel()
                val update by updates.state.collectAsState()
                RemoteScreen(
                    irAvailable = ir.available,
                    update = update,
                    onKey = { key ->
                        if (!ir.send(key)) {
                            Toast.makeText(context, "Este celular não tem emissor IR", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onInstallUpdate = { updates.install(context) },
                )
            }
        }
    }
}

private val RemoteColors = darkColorScheme(
    background = Color(0xFF0B0F14),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF131A22),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF1C2631),
    onSurfaceVariant = Color(0xFF8B98A7),
    primary = Color(0xFF2EC4B6),
    onPrimary = Color(0xFF04201D),
    secondaryContainer = Color(0xFF3A1A1E),
    onSecondaryContainer = Color(0xFFFFB4AB),
    error = Color(0xFFE63946),
)

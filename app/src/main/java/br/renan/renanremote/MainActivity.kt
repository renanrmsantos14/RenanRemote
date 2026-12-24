package br.renan.renanremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import br.renan.renanremote.ir.IrSender
import br.renan.renanremote.ui.AcScreen
import br.renan.renanremote.ui.Device
import br.renan.renanremote.ui.RemoteScreen
import br.renan.renanremote.update.UpdateViewModel

class MainActivity : ComponentActivity() {
    private val ir by lazy { IrSender(this) }
    private val prefs by lazy { RemotePrefs(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = RemoteColors) {
                val context = LocalContext.current
                val updates: UpdateViewModel = viewModel()
                val update by updates.state.collectAsState()
                var device by remember { mutableStateOf(prefs.device) }
                var ac by remember { mutableStateOf(prefs.ac) }
                val onDevice: (Device) -> Unit = {
                    device = it
                    prefs.device = it
                }
                Crossfade(targetState = device, label = "aparelho") { current ->
                    when (current) {
                        Device.TV -> RemoteScreen(
                            irAvailable = ir.available,
                            update = update,
                            onDevice = onDevice,
                            onKey = { key -> ir.send(key) },
                            onInstallUpdate = { updates.install(context) },
                        )
                        Device.AC -> AcScreen(
                            irAvailable = ir.available,
                            update = update,
                            state = ac,
                            onDevice = onDevice,
                            onState = {
                                ac = it
                                prefs.ac = it
                            },
                            onSend = { state, action -> ir.send(state, action) },
                            onInstallUpdate = { updates.install(context) },
                        )
                    }
                }
            }
        }
    }
}

internal val RemoteColors = darkColorScheme(
    background = Color(0xFF000000),
    onBackground = Color(0xFFF2F2F7),
    surface = Color(0xFF111113),
    onSurface = Color(0xFFF2F2F7),
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceVariant = Color(0xFF8E8E93),
    primary = Color(0xFF2EC4B6),
    onPrimary = Color(0xFF04201D),
    secondaryContainer = Color(0xFF3A1A1E),
    onSecondaryContainer = Color(0xFFFFB4AB),
    error = Color(0xFFE63946),
)

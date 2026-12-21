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
import br.renan.renanremote.ui.Feedback
import br.renan.renanremote.ui.RemoteScreen
import br.renan.renanremote.ui.RemoteShell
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
                var feedback by remember { mutableStateOf<Feedback?>(null) }
                val onFeedback: (String, Boolean) -> Unit = { text, ok ->
                    feedback = Feedback(if (ok) text else "Sem emissor IR", ok, System.nanoTime())
                }
                RemoteShell(
                    device = device,
                    irAvailable = ir.available,
                    update = update,
                    feedback = feedback,
                    onDevice = {
                        device = it
                        prefs.device = it
                        feedback = null
                    },
                    onInstallUpdate = { updates.install(context) },
                ) {
                    Crossfade(targetState = device, label = "aparelho") { current ->
                        when (current) {
                            Device.TV -> RemoteScreen(
                                onKey = { key -> ir.send(key) },
                                onFeedback = onFeedback,
                            )
                            Device.AC -> AcScreen(
                                state = ac,
                                onState = {
                                    ac = it
                                    prefs.ac = it
                                },
                                onSend = { state, action -> ir.send(state, action) },
                                onFeedback = onFeedback,
                            )
                        }
                    }
                }
            }
        }
    }
}

private val RemoteColors = darkColorScheme(
    background = Color(0xFF000000),
    onBackground = Color(0xFFF2F2F7),
    surface = Color(0xFF1A1A1C),
    onSurface = Color(0xFFF2F2F7),
    surfaceVariant = Color(0xFF1A1A1C),
    onSurfaceVariant = Color(0xFF8A8A8E),
    primary = Color(0xFFFFB020),
    onPrimary = Color(0xFF000000),
    secondaryContainer = Color(0xFF3A1A1E),
    onSecondaryContainer = Color(0xFFFFB4AB),
    error = Color(0xFFFF4D5A),
)

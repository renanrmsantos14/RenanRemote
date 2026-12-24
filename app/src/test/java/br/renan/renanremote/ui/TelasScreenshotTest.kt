package br.renan.renanremote.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import br.renan.renanremote.RemoteColors
import br.renan.renanremote.ir.AcState
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Prints das telas, gerados em `app/build/prints` (na VM e no CI). Só dados fictícios. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h873dp-xxhdpi")
class TelasScreenshotTest {
    private fun shot(name: String, content: @Composable () -> Unit) {
        captureRoboImage("build/prints/$name.png") { MaterialTheme(colorScheme = RemoteColors) { content() } }
    }

    @Test
    fun tv() = shot("tv") {
        RemoteScreen(irAvailable = true, update = null, onDevice = {}, onKey = { true }, onInstallUpdate = {})
    }

    @Test
    fun ar() = shot("ar") {
        AcScreen(
            irAvailable = true,
            update = null,
            state = AcState(power = true, temp = 23),
            onDevice = {},
            onState = {},
            onSend = { _, _ -> true },
            onInstallUpdate = {},
        )
    }
}

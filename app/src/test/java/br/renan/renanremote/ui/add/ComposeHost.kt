package br.renan.renanremote.ui.add

import android.app.Application
import android.content.ComponentName
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import br.renan.renanremote.catalog.CatalogAssets
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.robolectric.Shadows.shadowOf
import java.io.InputStream

internal class ComposeHost {
    val compose = createAndroidComposeRule<ComponentActivity>()

    // Sem o ui-test-manifest, a atividade vazia precisa ser registrada antes da regra do Compose.
    private val register = object : ExternalResource() {
        override fun before() {
            val app = ApplicationProvider.getApplicationContext<Application>()
            shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app, ComponentActivity::class.java))
            // Sem animações: anéis e ondas ficam na pose parada.
            Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        }
    }

    val rules: RuleChain = RuleChain.outerRule(register).around(compose)

    fun open(path: String): InputStream = ApplicationProvider.getApplicationContext<Application>().assets.open(path)

    val catalog = CatalogAssets(::open)
}

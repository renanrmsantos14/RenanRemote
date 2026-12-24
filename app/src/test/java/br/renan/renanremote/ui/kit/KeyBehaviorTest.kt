package br.renan.renanremote.ui.kit

import android.app.Application
import android.content.ComponentName
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import br.renan.renanremote.ui.theme.RenanRemoteTheme
import br.renan.renanremote.ui.theme.animationsEnabled
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
class RepeatWhileHeldTest {
    private fun firesAfter(heldMs: Long): Int {
        var count = 0
        runTest {
            val job = launch { repeatWhileHeld({ count++ }, { count++ }) }
            advanceTimeBy(heldMs)
            runCurrent()
            job.cancel()
            val atRelease = count
            advanceTimeBy(1000)
            assertEquals("soltar para na hora", atRelease, count)
        }
        return count
    }

    @Test
    fun soltarAntesDaEsperaDisparaUmaVez() = assertEquals(1, firesAfter(399))

    @Test
    fun segurarUmSegundoRepete() {
        // No toque, depois em 400, 510, 620, 730, 840 e 950 ms.
        assertEquals(7, firesAfter(1000))
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KeyBehaviorTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    // Sem o ui-test-manifest, a atividade vazia do teste precisa ser registrada antes da regra do Compose.
    private val register = object : ExternalResource() {
        override fun before() {
            val app = ApplicationProvider.getApplicationContext<Application>()
            shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app, ComponentActivity::class.java))
        }
    }

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(register).around(compose)

    private var count = 0

    @Test
    fun teclaDesligadaNaoChama() {
        compose.setContent {
            RenanRemoteTheme {
                IconKey(RemoteIcons.Home, "Início", { count++ }, enabled = false)
            }
        }
        compose.onNodeWithContentDescription("Início").assertIsNotEnabled().performClick()
        compose.runOnIdle { assertEquals(0, count) }
    }

    @Test
    fun teclaDeRepetirDesligadaNaoChama() {
        compose.setContent {
            RenanRemoteTheme {
                CircleKey(RemoteIcons.Plus, "Volume mais", { count++ }, enabled = false, repeat = true)
            }
        }
        compose.onNodeWithContentDescription("Volume mais").assertIsNotEnabled().performTouchInput {
            down(center)
            advanceEventTime(1000)
            up()
        }
        compose.runOnIdle { assertEquals(0, count) }
    }

    @Test
    fun segurarATeclaRepeteESoltarPara() {
        compose.setContent {
            RenanRemoteTheme {
                CircleKey(RemoteIcons.Plus, "Volume mais", { count++ }, repeat = true)
            }
        }
        val key = compose.onNodeWithContentDescription("Volume mais")
        compose.mainClock.autoAdvance = false
        key.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(1000)
        key.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(1000)
        compose.runOnIdle { assertEquals(7, count) }
    }

    @Test
    fun toqueCurtoELeitorDeTelaDisparamUmaVezCada() {
        compose.setContent {
            RenanRemoteTheme {
                CircleKey(RemoteIcons.Plus, "Volume mais", { count++ }, repeat = true)
            }
        }
        val key = compose.onNodeWithContentDescription("Volume mais")
        key.performClick()
        compose.runOnIdle { assertEquals(1, count) }
        key.performSemanticsAction(SemanticsActions.OnClick)
        compose.runOnIdle { assertEquals(2, count) }
    }

    @Test
    fun animacoesDoSistemaDesligadasParamAsIlustracoes() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertTrue(animationsEnabled(app))
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        assertFalse(animationsEnabled(app))
    }
}

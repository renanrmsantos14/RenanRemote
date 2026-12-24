package br.renan.renanremote.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private val Scheme = darkColorScheme(
    background = RemotePalette.Background,
    onBackground = RemotePalette.Text,
    surface = RemotePalette.Card,
    onSurface = RemotePalette.Text,
    surfaceVariant = RemotePalette.Key,
    onSurfaceVariant = RemotePalette.TextSecondary,
    primary = RemotePalette.Accent,
    onPrimary = RemotePalette.OnAccent,
    error = RemotePalette.Danger,
    outline = RemotePalette.Border,
    outlineVariant = RemotePalette.Border,
    // Sem estes, diálogo, folha, menu e barra saem no roxo acinzentado do Material.
    primaryContainer = RemotePalette.KeyRaised,
    onPrimaryContainer = RemotePalette.Text,
    secondary = RemotePalette.TextKey,
    onSecondary = RemotePalette.Background,
    secondaryContainer = RemotePalette.KeyRaised,
    onSecondaryContainer = RemotePalette.Text,
    tertiary = RemotePalette.TextKey,
    onTertiary = RemotePalette.Background,
    tertiaryContainer = RemotePalette.KeyRaised,
    onTertiaryContainer = RemotePalette.Text,
    surfaceTint = RemotePalette.Card,
    surfaceBright = RemotePalette.KeyRaised,
    surfaceDim = RemotePalette.Background,
    surfaceContainerLowest = RemotePalette.Background,
    surfaceContainerLow = RemotePalette.CardDeep,
    surfaceContainer = RemotePalette.Card,
    surfaceContainerHigh = RemotePalette.Key,
    surfaceContainerHighest = RemotePalette.KeyRaised,
)

private val MaterialType = Typography().run {
    copy(
        headlineSmall = headlineSmall.copy(fontFamily = Geist),
        titleLarge = titleLarge.copy(fontFamily = Geist),
        titleMedium = titleMedium.copy(fontFamily = Geist),
        titleSmall = titleSmall.copy(fontFamily = Geist),
        bodyLarge = bodyLarge.copy(fontFamily = Geist),
        bodyMedium = bodyMedium.copy(fontFamily = Geist),
        bodySmall = bodySmall.copy(fontFamily = Geist),
        labelLarge = labelLarge.copy(fontFamily = Geist),
        labelMedium = labelMedium.copy(fontFamily = Geist),
        labelSmall = labelSmall.copy(fontFamily = Geist),
    )
}

@Composable
fun RenanRemoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = MaterialType) {
        CompositionLocalProvider(
            LocalContentColor provides RemotePalette.Text,
            LocalTextStyle provides RemoteType.Body,
            content = content,
        )
    }
}

/** Falso quando o sistema está com as animações desligadas. */
internal fun animationsEnabled(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

@Composable
internal fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) { animationsEnabled(context) }
}

package pe.edu.upeu.pharmamobil.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF174781),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD4E7FF),
    onPrimaryContainer = Color(0xFF112C4C),
    secondary = Color(0xFF4B617A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDAE8F8),
    onSecondaryContainer = Color(0xFF132D4A),
    tertiary = Color(0xFF3F6375),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC2E8FD),
    onTertiaryContainer = Color(0xFF001E2B),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF3F7FC),
    onBackground = Color(0xFF141D2A),
    surface = Color(0xFFF3F7FC),
    onSurface = Color(0xFF141D2A),
    surfaceVariant = Color(0xFFD9E4F3),
    onSurfaceVariant = Color(0xFF3D4C61),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5FB),
    surfaceContainer = Color(0xFFE8EFF8),
    surfaceContainerHigh = Color(0xFFE2EBF6),
    surfaceContainerHighest = Color(0xFFDCE6F3),
    outline = Color(0xFF67788F),
    outlineVariant = Color(0xFFBCCADC)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9CCFF),
    onPrimary = Color(0xFF08305D),
    primaryContainer = Color(0xFF234C81),
    onPrimaryContainer = Color(0xFFD4E7FF),
    secondary = Color(0xFFB7CBE6),
    onSecondary = Color(0xFF192D49),
    secondaryContainer = Color(0xFF304661),
    onSecondaryContainer = Color(0xFFDAE8F8),
    tertiary = Color(0xFFA7CCE0),
    onTertiary = Color(0xFF0B3446),
    tertiaryContainer = Color(0xFF264B5D),
    onTertiaryContainer = Color(0xFFC2E8FD),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF141D2A),
    onBackground = Color(0xFFDFE8F6),
    surface = Color(0xFF141D2A),
    onSurface = Color(0xFFDFE8F6),
    surfaceVariant = Color(0xFF3D4C61),
    onSurfaceVariant = Color(0xFFBCCADC),
    surfaceContainerLowest = Color(0xFF0F1723),
    surfaceContainerLow = Color(0xFF141D2A),
    surfaceContainer = Color(0xFF1B2736),
    surfaceContainerHigh = Color(0xFF263347),
    surfaceContainerHighest = Color(0xFF303E54),
    outline = Color(0xFF899BB3),
    outlineVariant = Color(0xFF3D4C61)
)

@Composable
fun PharmaMobilTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    val colors = if (darkTheme) {
        DarkColors
    } else {
        LightColors
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}

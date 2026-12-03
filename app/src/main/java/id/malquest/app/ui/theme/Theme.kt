package id.malquest.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** "Night shift in the SOC" palette: deep navy, neon teal accent, terminal green highlights. */
object MQ {
    val Bg = Color(0xFF0A0E16)
    val Surface = Color(0xFF121A26)
    val SurfaceHigh = Color(0xFF1B2534)
    val Outline = Color(0xFF283447)
    val Text = Color(0xFFE6EDF3)
    val TextDim = Color(0xFF8B98A9)

    val Accent = Color(0xFF2DE2C4)   // neon teal
    val Neon = Color(0xFF39E58C)     // terminal green
    val Glow = Color(0xFF00FFC6)
    val Info = Color(0xFF60A5FA)
    val Warn = Color(0xFFFBBF24)
    val Danger = Color(0xFFF87171)
    val Ok = Color(0xFF4ADE80)
    val Violet = Color(0xFFA78BFA)

    val CodeBg = Color(0xFF0A0E13)
    val CodeKeyword = Color(0xFFFF7AB2)
    val CodeString = Color(0xFFA5E075)
    val CodeComment = Color(0xFF6A7A8C)
    val CodeNumber = Color(0xFFFFB86C)
    val CodeType = Color(0xFF6CD3FF)
}

private val moduleColors = listOf(
    Color(0xFF2DD4BF), Color(0xFF60A5FA), Color(0xFFF59E0B), Color(0xFFA78BFA), Color(0xFF4ADE80), Color(0xFFF87171),
)

fun moduleColor(number: Int): Color = moduleColors[(number - 1).mod(moduleColors.size)]

private val moduleDeep = listOf(
    Color(0xFF0B5C52), Color(0xFF1E3A8A), Color(0xFF92400E), Color(0xFF4C1D95), Color(0xFF14532D), Color(0xFF7F1D1D),
)

/** Bold two-tone gradient for icon tiles and the "continue" card. */
fun moduleBrush(number: Int): Brush =
    Brush.linearGradient(listOf(moduleDeep[(number - 1).mod(moduleDeep.size)], moduleColor(number)))

/** Soft gradient used behind module/lesson headers. */
fun moduleGradient(number: Int): Brush {
    val c = moduleColor(number)
    return Brush.linearGradient(listOf(c.copy(alpha = 0.55f), MQ.Surface))
}

val Mono = FontFamily.Monospace

private val colors = darkColorScheme(
    primary = MQ.Accent,
    onPrimary = Color(0xFF00201C),
    secondary = MQ.Info,
    tertiary = MQ.Warn,
    background = MQ.Bg,
    onBackground = MQ.Text,
    surface = MQ.Surface,
    onSurface = MQ.Text,
    surfaceVariant = MQ.SurfaceHigh,
    onSurfaceVariant = MQ.TextDim,
    surfaceContainer = MQ.Surface,
    surfaceContainerHigh = MQ.SurfaceHigh,
    outline = MQ.Outline,
    error = MQ.Danger,
)

private val typography = Typography().let { t ->
    t.copy(
        headlineLarge = t.headlineLarge.copy(fontWeight = FontWeight.Black),
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = t.bodyLarge.copy(lineHeight = 26.sp),
        bodyMedium = t.bodyMedium.copy(lineHeight = 22.sp),
    )
}

val CodeStyle = TextStyle(fontFamily = Mono, fontSize = 13.sp, lineHeight = 20.sp, color = MQ.Text)

@Composable
fun MalQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}

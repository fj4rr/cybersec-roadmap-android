package id.malquest.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.Mono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Animated progress bar with a light sweep running across the filled part. */
@Composable
fun ShimmerMeter(fraction: Float, modifier: Modifier = Modifier, color: Color = MQ.Accent, height: Dp = 8.dp, track: Color = MQ.SurfaceHigh) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "meter")
    val shimmer = rememberInfiniteTransition(label = "shimmer")
    val shift by shimmer.animateFloat(0f, 1f, infiniteRepeatable(tween(2000, easing = LinearEasing)), label = "shift")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(track)
            .drawBehind {
                val w = size.width * animated
                if (w <= 0f) return@drawBehind
                val r = CornerRadius(size.height / 2)
                drawRoundRect(Brush.horizontalGradient(listOf(color.copy(alpha = 0.65f), color)), size = Size(w, size.height), cornerRadius = r)
                val x = -size.width * 0.3f + shift * size.width * 1.6f
                if (x < w) {
                    drawRoundRect(
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.4f), Color.Transparent), startX = x, endX = x + size.width * 0.25f),
                        size = Size(w, size.height),
                        cornerRadius = r,
                    )
                }
            },
    )
}

/** Circular course progress with a sweep gradient and the percentage in the middle. */
@Composable
fun ProgressRing(progress: Float, modifier: Modifier = Modifier, size: Dp = 76.dp, color: Color = MQ.Accent, label: String? = null) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(1100, easing = FastOutSlowInEasing), label = "ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            val tl = Offset(stroke / 2, stroke / 2)
            val sz = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(MQ.SurfaceHigh, 0f, 360f, false, style = Stroke(stroke), topLeft = tl, size = sz)
            if (animated > 0f) {
                drawArc(
                    Brush.sweepGradient(listOf(MQ.Neon, color, MQ.Info, MQ.Neon)),
                    -90f, 360f * animated, false,
                    style = Stroke(stroke, cap = StrokeCap.Round), topLeft = tl, size = sz,
                )
            }
        }
        val pct by animateIntAsState((progress.coerceIn(0f, 1f) * 100).toInt(), tween(1100, easing = FastOutSlowInEasing), label = "pct")
        Text(label ?: "$pct%", style = TextStyle(fontFamily = Mono, fontSize = (size.value / 4.6f).sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Black), color = MQ.Text)
    }
}

/** Gentle breathing scale for call-to-action buttons. */
@Composable
fun rememberPulse(min: Float = 0.94f, max: Float = 1.06f, durationMs: Int = 900): Float {
    val t = rememberInfiniteTransition(label = "pulse")
    val v by t.animateFloat(min, max, infiniteRepeatable(tween(durationMs, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulseValue")
    return v
}

/** Number that counts up when it changes. */
@Composable
fun CountUpText(value: Int, style: TextStyle, color: Color = MQ.Text, suffix: String = "") {
    val animated by animateIntAsState(value, tween(900, easing = FastOutSlowInEasing), label = "count")
    Text("$animated$suffix", style = style, color = color)
}

/**
 * Fades and slides content in once, staggered by [index]. The state is remembered by the caller's
 * key so scrolling a lazy list back and forth doesn't replay it.
 */
@Composable
fun StaggeredAppear(index: Int, content: @Composable () -> Unit) {
    val state = remember { MutableTransitionState(false).apply { targetState = true } }
    val delay = (index * 80).coerceAtMost(480)
    AnimatedVisibility(
        visibleState = state,
        enter = fadeIn(tween(380, delayMillis = delay)) + slideInVertically(tween(380, delayMillis = delay)) { it / 3 },
    ) { content() }
}

private val HEX = listOf("4D", "5A", "90", "00", "E8", "FF", "C3", "55", "8B", "EC", "6A", "50", "PE", "7F", "CC", "31")

/**
 * The home screen banner: a dark analysis grid with falling hex bytes, a scan line
 * sweeping down, and a radar on the right that picks up blinking "suspicious" blips.
 */
@Composable
fun ScannerHeader(modifier: Modifier = Modifier, accent: Color = MQ.Accent) {
    val time = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) withFrameMillis { time.longValue = it - start }
    }
    val measurer = rememberTextMeasurer()
    val style = remember { TextStyle(fontFamily = Mono, fontSize = 10.sp) }
    // Measure every byte once and draw the layouts directly (drawText with a string re-measures and
    // limits the text to the space left, which breaks near the canvas edge).
    val glyphs = remember(measurer) { HEX.map { measurer.measure(it, style) } }
    val columns = 16
    val seeds = remember { List(columns) { i -> ((i * 37) % 23) / 23f to 0.5f + ((i * 13) % 7) / 7f } }
    val blips = remember { listOf(Triple(0.55f, 40f, 0f), Triple(0.8f, 160f, 1.3f), Triple(0.35f, 250f, 2.1f), Triple(0.7f, 310f, 0.7f)) }

    Canvas(modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val t = time.longValue / 1000f
        val w = size.width; val h = size.height

        drawRect(Brush.verticalGradient(listOf(Color(0xFF07111C), Color(0xFF0B1F2A), MQ.Bg)))

        // Grid
        val cell = 22.dp.toPx()
        var gx = 0f
        while (gx < w) { drawLine(accent.copy(alpha = 0.06f), Offset(gx, 0f), Offset(gx, h), 1f); gx += cell }
        var gy = 0f
        while (gy < h) { drawLine(accent.copy(alpha = 0.06f), Offset(0f, gy), Offset(w, gy), 1f); gy += cell }

        // Falling hex bytes
        val colW = w / columns
        val rowH = 13.dp.toPx()
        val rows = (h / rowH).toInt().coerceAtLeast(1)
        seeds.forEachIndexed { c, (offset, speed) ->
            val head = (t * speed * 5f + offset * rows) % (rows + 7)
            for (r in 0 until rows) {
                val dist = head - r
                if (dist < 0 || dist > 7) continue
                val alpha = (1f - dist / 7f) * (if (dist < 1f) 0.55f else 0.22f)
                val g = glyphs[(r * 7 + c * 5 + (t * 1.5f).toInt()) % glyphs.size]
                drawText(g, color = if (dist < 1f) MQ.Neon else accent, topLeft = Offset(c * colW + 2f, r * rowH), alpha = alpha)
            }
        }

        // Scan line sweeping top to bottom
        val scanY = ((t * 0.35f) % 1f) * h
        drawRect(
            Brush.verticalGradient(listOf(Color.Transparent, accent.copy(alpha = 0.18f)), startY = scanY - 40.dp.toPx(), endY = scanY),
            topLeft = Offset(0f, scanY - 40.dp.toPx()), size = Size(w, 40.dp.toPx()),
        )
        drawLine(accent.copy(alpha = 0.7f), Offset(0f, scanY), Offset(w, scanY), 1.5.dp.toPx())

        // Radar
        val radius = h * 0.36f
        val center = Offset(w - radius - 18.dp.toPx(), h * 0.46f)
        drawCircle(Color.Black.copy(alpha = 0.35f), radius, center)
        for (i in 1..3) drawCircle(accent.copy(alpha = 0.25f), radius * i / 3f, center, style = Stroke(1.dp.toPx()))
        drawLine(accent.copy(alpha = 0.2f), Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1f)
        drawLine(accent.copy(alpha = 0.2f), Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 1f)
        val sweep = (t * 90f) % 360f
        drawArc(
            Brush.sweepGradient(listOf(Color.Transparent, accent.copy(alpha = 0.0f), accent.copy(alpha = 0.45f)), center),
            sweep - 60f, 60f, true,
            topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2),
        )
        val rad = sweep * PI.toFloat() / 180f
        drawLine(accent, center, Offset(center.x + cos(rad) * radius, center.y + sin(rad) * radius), 1.5.dp.toPx())
        blips.forEach { (dist, angle, phase) ->
            // A blip lights up when the sweep passes it, then fades.
            val since = ((sweep - angle) % 360f + 360f) % 360f
            val glow = (1f - since / 300f).coerceIn(0f, 1f)
            val a = angle * PI.toFloat() / 180f
            val p = Offset(center.x + cos(a) * radius * dist, center.y + sin(a) * radius * dist)
            val pulse = 1f + 0.25f * sin(t * 6f + phase)
            drawCircle(MQ.Danger.copy(alpha = 0.25f * glow), 7.dp.toPx() * pulse, p)
            drawCircle(MQ.Danger.copy(alpha = 0.3f + 0.7f * glow), 2.5.dp.toPx(), p)
        }
        drawCircle(accent, 2.5.dp.toPx(), center)

        // Fade into the page background at the bottom
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, MQ.Bg), startY = h * 0.7f, endY = h), topLeft = Offset(0f, h * 0.7f), size = Size(w, h * 0.3f))
    }
}

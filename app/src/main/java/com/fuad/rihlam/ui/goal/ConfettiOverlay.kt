package com.fuad.rihlam.ui.goal

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

private val TAU = (2.0 * PI).toFloat()

private enum class Shape { Paper, Dot, Ribbon, Triangle, Star, Sparkle }

private class Particle(
    val xFrac: Float,       // position across the screen, 0..1
    val y0Dp: Float,        // start height above the screen
    val vx0Dp: Float,       // initial sideways drift (dp/s)
    val vy0Dp: Float,       // initial downward speed (dp/s)
    val vtDp: Float,        // terminal (floating) fall speed (dp/s)
    val delay: Float,       // seconds before this piece appears
    val swayAmpDp: Float,
    val swayFreq: Float,
    val swayPhase: Float,
    val rot0: Float,
    val rotSpeed: Float,    // degrees per second
    val flipSpeed: Float,
    val flipPhase: Float,
    val wDp: Float,
    val hDp: Float,
    val depthAlpha: Float,  // farther pieces are a little softer
    val shape: Shape,
    val color: Color,
    val ribbon: Path?,      // built in dp units, only for ribbons
)

private class UnitShapes(val triangle: Path, val star: Path, val sparkle: Path)

@Composable
fun defaultConfettiColors(): List<Color> {
    val primary = MaterialTheme.colorScheme.primary
    return listOf(
        primary,
        lerp(primary, Color.White, 0.45f),
        lerp(primary, Color.Black, 0.30f),
        MaterialTheme.colorScheme.onBackground,
        Color(0xFFF5C84B), // warm gold
        Color(0xFFFFFFFF),
    )
}

@Composable
fun ConfettiOverlay(
    trigger: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    particleCount: Int = 140,       // 90 = light, 140 = medium, 200 = heavy
    durationSeconds: Float = 5.4f,
    colors: List<Color> = defaultConfettiColors(),
    haptics: Boolean = true,
) {
    if (!trigger) return

    val finished by rememberUpdatedState(onFinished)
    val haptic = LocalHapticFeedback.current
    val time = remember { Animatable(0f) }
    val particles = remember { buildParticles(particleCount, colors) }
    val shapes = remember { buildUnitShapes() }

    LaunchedEffect(Unit) {
        if (haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        launch {
            delay(600.milliseconds)
            if (haptics) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        time.animateTo(
            targetValue = durationSeconds,
            animationSpec = tween((durationSeconds * 1000).toInt(), easing = LinearEasing),
        )
        finished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = time.value
        if (t <= 0f || t >= durationSeconds) return@Canvas

        val fadeSeconds = 0.9f
        val fadeStart = durationSeconds - fadeSeconds
        val globalAlpha = if (t < fadeStart) 1f else ((durationSeconds - t) / fadeSeconds).coerceIn(0f, 1f)

        particles.forEach { drawParticle(it, t, globalAlpha, shapes) }
    }
}

// ---------- building ----------

private fun buildParticles(count: Int, colors: List<Color>): List<Particle> =
    List(count) { makeParticle(colors) }
        .sortedBy { it.depthAlpha } // far pieces are drawn first, near pieces on top

private fun makeParticle(colors: List<Color>): Particle {
    val r = Random.nextFloat()
    val shape = when {
        r < 0.38f -> Shape.Paper
        r < 0.52f -> Shape.Dot
        r < 0.66f -> Shape.Ribbon
        r < 0.78f -> Shape.Triangle
        r < 0.90f -> Shape.Star
        else -> Shape.Sparkle
    }

    // Depth: 0.7 = far (small, slow, softer), 1.25 = near (big, fast)
    val depth = 0.7f + Random.nextFloat() * 0.55f
    val base = (9f + Random.nextFloat() * 7f) * depth // about 6 to 20 dp

    var w = base
    var h = base
    when (shape) {
        Shape.Paper -> { w = base; h = base * 0.62f }
        Shape.Dot -> { w = base * 0.62f; h = w }
        Shape.Ribbon -> { w = (4f + Random.nextFloat() * 2f) * depth; h = base * 2.2f }
        Shape.Triangle -> { w = base * 0.9f; h = w }
        Shape.Star -> { w = base * 0.95f; h = w }
        Shape.Sparkle -> { w = base; h = w }
    }

    val ribbon = if (shape == Shape.Ribbon) {
        Path().apply {
            moveTo(0f, -h / 2f)
            quadraticTo(w * 1.8f, -h / 4f, 0f, 0f)
            quadraticTo(-w * 1.8f, h / 4f, 0f, h / 2f)
        }
    } else null

    return Particle(
        xFrac = Random.nextFloat(),
        y0Dp = -(20f + Random.nextFloat() * 90f),
        vx0Dp = (Random.nextFloat() - 0.5f) * 320f,
        vy0Dp = (140f + Random.nextFloat() * 280f) * depth,
        vtDp = (190f + Random.nextFloat() * 150f) * depth,
        delay = Random.nextFloat() * 1.6f, // pours in over ~1.6 seconds
        swayAmpDp = 12f + Random.nextFloat() * 26f,
        swayFreq = 0.6f + Random.nextFloat() * 0.9f,
        swayPhase = Random.nextFloat() * TAU,
        rot0 = Random.nextFloat() * 360f,
        rotSpeed = (Random.nextFloat() - 0.5f) * 2f * 420f,
        flipSpeed = 4f + Random.nextFloat() * 6f,
        flipPhase = Random.nextFloat() * TAU,
        wDp = w,
        hDp = h,
        depthAlpha = 0.72f + 0.28f * ((depth - 0.7f) / 0.55f),
        shape = shape,
        color = colors.random(),
        ribbon = ribbon,
    )
}

private fun buildUnitShapes(): UnitShapes {
    val triangle = Path().apply {
        moveTo(0f, -0.5f); lineTo(0.5f, 0.5f); lineTo(-0.5f, 0.5f); close()
    }
    val star = Path().apply {
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) 0.5f else 0.22f
            val a = (-PI / 2.0 + i * PI / 5.0).toFloat()
            val px = cos(a) * radius
            val py = sin(a) * radius
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    val sparkle = Path().apply {
        moveTo(0f, -0.5f)
        quadraticTo(0f, 0f, 0.5f, 0f)
        quadraticTo(0f, 0f, 0f, 0.5f)
        quadraticTo(0f, 0f, -0.5f, 0f)
        quadraticTo(0f, 0f, 0f, -0.5f)
        close()
    }
    return UnitShapes(triangle, star, sparkle)
}

// ---------- drawing ----------

private fun DrawScope.drawParticle(p: Particle, t: Float, globalAlpha: Float, shapes: UnitShapes) {
    val lt = t - p.delay
    if (lt <= 0f) return

    val d = density // read here, outside the transform blocks
    val k = 2.2f
    val decay = exp(-k * lt)

    // Starts with a small push, then settles into a steady floating fall
    val dx = p.vx0Dp * (1f - decay) / k
    val dy = p.vtDp * lt + (p.vy0Dp - p.vtDp) * (1f - decay) / k
    // Shared wind plus each piece's own sway, both easing in after the start
    val settle = 1f - exp(-2f * lt)
    val wind = sin(t * 0.9f) * 22f * settle
    val sway = sin(lt * p.swayFreq * TAU + p.swayPhase) * p.swayAmpDp * settle

    val x = p.xFrac * size.width + (dx + wind + sway) * d
    val y = (p.y0Dp + dy) * d
    if (y > size.height + 60f * d) return // already past the bottom

    val w = p.wDp * d
    val h = p.hDp * d
    val rotation = p.rot0 + lt * p.rotSpeed
    val alpha = globalAlpha * p.depthAlpha

    if (p.shape == Shape.Sparkle) {
        // Twinkle while falling instead of flipping
        val twinkle = 0.45f + 0.55f * (0.5f + 0.5f * sin(t * 9f + p.flipPhase))
        val c = lerp(p.color, Color.White, 0.35f).copy(alpha = alpha * twinkle)
        withTransform({
            translate(x, y)
            rotate(rotation * 0.25f, Offset.Zero)
            scale(w * (0.6f + 0.5f * twinkle), h * (0.6f + 0.5f * twinkle), Offset.Zero)
        }) { drawPath(shapes.sparkle, c) }
        return
    }

    // Fake 3D tumble: squash the piece edge-on, highlight the face, darken the back
    val flip = cos(lt * p.flipSpeed + p.flipPhase)
    val scaleY = max(abs(flip), 0.12f)
    val shade = if (flip >= 0f) lerp(p.color, Color.White, 0.16f * flip) else lerp(p.color, Color.Black, 0.25f)
    val c = shade.copy(alpha = alpha)

    withTransform({
        translate(x, y)
        rotate(rotation, Offset.Zero)
        scale(1f, scaleY, Offset.Zero)
    }) {
        when (p.shape) {
            Shape.Paper -> drawRoundRect(c, Offset(-w / 2f, -h / 2f), Size(w, h), CornerRadius(w * 0.12f))
            Shape.Dot -> drawCircle(c, radius = w / 2f, center = Offset.Zero)
            Shape.Ribbon -> withTransform({ scale(d, d, Offset.Zero) }) {
                drawPath(p.ribbon!!, c, style = Stroke(width = p.wDp, cap = StrokeCap.Round))
            }
            Shape.Triangle -> withTransform({ scale(w, h, Offset.Zero) }) { drawPath(shapes.triangle, c) }
            Shape.Star -> withTransform({ scale(w, h, Offset.Zero) }) { drawPath(shapes.star, c) }
            Shape.Sparkle -> Unit
        }
    }
}

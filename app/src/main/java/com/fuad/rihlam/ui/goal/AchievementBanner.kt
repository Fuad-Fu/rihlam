package com.fuad.rihlam.ui.goal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fuad.rihlam.ui.components.Squiggle
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val TAU = (2.0 * PI).toFloat()
private val Gold = Color(0xFFF5C84B)

@Composable
fun AchievementBanner(
    visible: Boolean,
    modifier: Modifier = Modifier,
    title: String = "Congratulations!",
    subtitle: String = "You've have archived all of your goals",
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)) +
            scaleIn(spring(dampingRatio = 0.62f, stiffness = 380f), initialScale = 0.72f),
        exit = fadeOut(tween(350)) +
            scaleOut(tween(350), targetScale = 0.94f),
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            shadowElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(min = 280.dp)
                    .padding(horizontal = RihlamSpacing.xl, vertical = RihlamSpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AchievementSeal()

                Spacer(Modifier.height(RihlamSpacing.xs))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(RihlamSpacing.xs))
                Squiggle(width = 72.dp)

                Spacer(Modifier.height(RihlamSpacing.sm))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ---------- the seal ----------

private class Orbit(val angle: Float, val radiusDp: Float, val sizeDp: Float, val sparkle: Boolean, val colorIndex: Int)

private val orbits = listOf(
    Orbit(-62f, 63f, 10f, true, 0),
    Orbit(-14f, 66f, 5f, false, 1),
    Orbit(38f, 61f, 8f, true, 1),
    Orbit(96f, 66f, 5f, false, 2),
    Orbit(142f, 62f, 11f, true, 2),
    Orbit(196f, 65f, 6f, false, 0),
    Orbit(238f, 60f, 8f, true, 0),
)

@Composable
private fun AchievementSeal(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val onBackground = MaterialTheme.colorScheme.onBackground
    val sparkleColors = listOf(primary, Gold, onBackground)

    val pop = remember { Animatable(0f) }    // badge springs in
    val draw = remember { Animatable(0f) }   // the check draws itself
    val pulse = remember { Animatable(0f) }  // ring that expands once

    LaunchedEffect(Unit) {
        launch { pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 300f)) }
        launch { delay(260); draw.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
        launch { delay(200); pulse.animateTo(1f, tween(1000, easing = LinearOutSlowInEasing)) }
    }

    val infinite = rememberInfiniteTransition(label = "seal")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing)),
        label = "spin",
    )
    val twinkle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "twinkle",
    )

    // Shapes built once, in unit coordinates (radius 1, centred on 0,0)
    val scallop = remember { unitScallop() }
    val sparklePath = remember { unitSparkle() }
    val checkPath = remember {
        Path().apply {
            moveTo(-0.38f, 0.02f)
            lineTo(-0.10f, 0.30f)
            lineTo(0.40f, -0.28f)
        }
    }
    val measure = remember { PathMeasure().also { it.setPath(checkPath, false) } }
    val segment = remember { Path() }

    Canvas(modifier.size(150.dp)) {
        val c = center
        val u = 40.dp.toPx() // badge radius
        val popV = pop.value.coerceAtLeast(0f)

        // soft glow behind the badge
        drawCircle(
            brush = Brush.radialGradient(
                listOf(primary.copy(alpha = 0.16f * popV.coerceAtMost(1f)), Color.Transparent),
                center = c,
                radius = u * 1.9f,
            ),
            radius = u * 1.9f,
            center = c,
        )

        // pulse ring, expands once
        val pv = pulse.value
        if (pv > 0f && pv < 1f) {
            drawCircle(
                color = primary.copy(alpha = 0.45f * (1f - pv)),
                radius = u * (1f + 0.8f * pv),
                center = c,
                style = Stroke(2.dp.toPx()),
            )
        }

        // slowly turning dashed halo
        rotate(spin, c) {
            drawCircle(
                color = primary.copy(alpha = 0.35f * popV.coerceAtMost(1f)),
                radius = u + 14.dp.toPx(),
                center = c,
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 7.dp.toPx())),
                ),
            )
        }

        // twinkling sparkles and dots around the badge
        orbits.forEachIndexed { i, o ->
            val phase = (twinkle + i / orbits.size.toFloat()) % 1f
            val tw = 0.5f + 0.5f * sin(phase * TAU)
            val a = o.angle / 180f * PI.toFloat()
            val pos = Offset(c.x + cos(a) * o.radiusDp.dp.toPx(), c.y + sin(a) * o.radiusDp.dp.toPx())
            val color = sparkleColors[o.colorIndex].copy(alpha = (0.35f + 0.65f * tw) * popV.coerceAtMost(1f))
            val s = o.sizeDp.dp.toPx() * (0.65f + 0.45f * tw)
            if (o.sparkle) {
                withTransform({
                    translate(pos.x, pos.y)
                    scale(s, s, Offset.Zero)
                }) { drawPath(sparklePath, color) }
            } else {
                drawCircle(color, radius = s / 2f, center = pos)
            }
        }

        // the badge and its check
        withTransform({ scale(popV, popV, c) }) {
            withTransform({
                translate(c.x, c.y)
                scale(u, u, Offset.Zero)
            }) { drawPath(scallop, primary) }

            drawCircle(
                color = onPrimary.copy(alpha = 0.35f),
                radius = u - 8.dp.toPx(),
                center = c,
                style = Stroke(1.2.dp.toPx()),
            )

            segment.reset()
            measure.getSegment(0f, measure.length * draw.value, segment, true)
            withTransform({
                translate(c.x, c.y)
                scale(u, u, Offset.Zero)
            }) {
                drawPath(
                    segment,
                    onPrimary,
                    style = Stroke(width = 5.dp.toPx() / u, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

/** A circle with a gentle scalloped edge, radius 1, centred on 0,0. */
private fun unitScallop(bumps: Int = 14, depth: Float = 0.06f): Path = Path().apply {
    val steps = 240
    for (i in 0..steps) {
        val a = i / steps.toFloat() * TAU
        val r = 1f + depth * cos(bumps * a)
        val x = cos(a) * r
        val y = sin(a) * r
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Four-point sparkle, spans -0.5..0.5. */
private fun unitSparkle(): Path = Path().apply {
    moveTo(0f, -0.5f)
    quadraticBezierTo(0f, 0f, 0.5f, 0f)
    quadraticBezierTo(0f, 0f, 0f, 0.5f)
    quadraticBezierTo(0f, 0f, -0.5f, 0f)
    quadraticBezierTo(0f, 0f, 0f, -0.5f)
    close()
}

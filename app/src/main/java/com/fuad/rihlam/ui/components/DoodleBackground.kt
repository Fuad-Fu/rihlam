package com.fuad.rihlam.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

private const val TILE = 240f // one tile = 240dp, same as the web version

/** x, y = position in the tile, rot = degrees, d = SVG path strings centred on (0,0). Empty d = a dot. */
private class Doodle(val x: Float, val y: Float, val rot: Float, val d: List<String>)

private fun circle(r: Float) = "M${-r} 0A$r $r 0 1 0 $r 0A$r $r 0 1 0 ${-r} 0Z"
private fun dot(x: Float, y: Float) = Doodle(x, y, 0f, emptyList())
private val PLUS = listOf("M-5 0H5M0 -5V5")
private val SPARKLE = listOf("M0 -12C1.2 -4.5 4.5 -1.2 12 0C4.5 1.2 1.2 4.5 0 12C-1.2 4.5 -4.5 1.2 -12 0C-4.5 -1.2 -1.2 -4.5 0 -12Z")

private val NEUTRAL = listOf(
    Doodle(30f, 34f, -8f, listOf(circle(12f), "M-5.5 .5L-1.5 4.5L6 -4")),                          // check
    Doodle(118f, 24f, 0f, SPARKLE),
    Doodle(196f, 38f, 7f, listOf(                                                                     // calendar
        "M-8 -10H8A4 4 0 0 1 12 -6V8A4 4 0 0 1 8 12H-8A4 4 0 0 1 -12 8V-6A4 4 0 0 1 -8 -10Z",
        "M-12 -3H12M-6 -14V-7M6 -14V-7M-6 4h2M0 4h2M6 4h.1")),
    Doodle(62f, 104f, 0f, listOf(circle(13f), circle(7.5f), circle(1.4f), "M4 -4L15 -15M15 -15H10M15 -15V-10")), // target
    Doodle(150f, 100f, -6f, listOf("M-18 0Q-13 -9 -9 0T0 0T9 0T18 0")),                              // squiggle
    Doodle(212f, 128f, 8f, listOf("M-12 12L-10 5L7 -12L12 -7L-5 10Z", "M4 -9L9 -4M-10 5L-5 10")),   // pencil
    Doodle(28f, 176f, -5f, listOf(circle(12f), "M0 -6V0L5 3")),                                      // clock
    Doodle(112f, 168f, 3f, listOf("M-16 11L-5 -5L1 3L6 -3L16 11Z", "M-5 -5V-14L2 -11L-5 -8")),      // peak + flag
    Doodle(190f, 200f, -4f, listOf(                                                                   // mug
        "M-10 -6H8V6A5 5 0 0 1 3 11H-5A5 5 0 0 1 -10 6Z",
        "M8 -3h3a3.5 3.5 0 0 1 0 7H8M-5 -11q2 -3 0 -6M1 -11q2 -3 0 -6")),
    Doodle(66f, 222f, 12f, listOf("M9 5A11 11 0 1 1 -3 -9 8.5 8.5 0 0 0 9 5Z")),                      // moon
    Doodle(84f, 58f, 0f, PLUS), Doodle(166f, 148f, 20f, PLUS), Doodle(12f, 120f, 10f, PLUS), Doodle(232f, 224f, 0f, PLUS),
    dot(146f, 52f), dot(236f, 84f), dot(100f, 128f), dot(150f, 226f), dot(230f, 172f), dot(8f, 70f), dot(108f, 206f),
)

private val ACCENT = listOf(
    Doodle(60f, 146f, -6f, listOf(                                                                    // sprout
        "M0 12V0", "M0 2C-2 -8 -9 -9 -13 -6C-12 1 -6 4 0 2Z", "M0 -2C1 -11 8 -13 13 -10C12 -3 5 0 0 -2Z")),
    Doodle(112f, 64f, 10f, listOf("M0 -12L3.5 -3.7L12.5 -3.6L5.3 1.8L7.9 10.3L0 5.3L-7.9 10.3L-5.3 1.8L-12.5 -3.6L-3.5 -3.7Z")), // star
    Doodle(200f, 84f, 0f, listOf(                                                                     // leaf branch
        "M-14 12C-6 6 0 -2 10 -12", "M-4 4C-9 -2 -6 -8 -1 -9C0 -4 -1 0 -4 4Z", "M3 -3C8 -3 12 0 13 5C8 6 4 3 3 -3Z")),
    Doodle(150f, 188f, 0f, listOf("M-16 10L-6 0L0 5L14 -9", "M6 -10H14V-2")),                        // trend arrow
    Doodle(12f, 226f, 0f, SPARKLE),
    Doodle(226f, 10f, 0f, PLUS),
)

fun Modifier.doodleBackground(
    neutral: Color,                 // e.g. MaterialTheme.colorScheme.onBackground
    accent: Color,                  // e.g. MaterialTheme.colorScheme.primary
    fade: Color,                    // the screen background colour, used for the soft fade at the top
    neutralAlpha: Float = 0.11f,
    accentAlpha: Float = 0.30f,
    fadeHeight: Dp = 210.dp,
): Modifier = drawWithCache {
    fun parse(list: List<Doodle>) = list.map { doodle ->
        doodle to doodle.d.map { PathParser().parsePathString(it).toPath() }
    }
    val neutralItems = parse(NEUTRAL)
    val accentItems = parse(ACCENT)
    val tilePx = TILE * density
    val stroke = Stroke(width = 1.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val fadePx = fadeHeight.toPx()
    val fadeBrush = Brush.verticalGradient(
        listOf(fade.copy(alpha = 0.84f), Color.Transparent), startY = 0f, endY = fadePx,
    )

    onDrawBehind {
        drawTiles(neutralItems, neutral.copy(alpha = neutralAlpha), tilePx, stroke)
        drawTiles(accentItems, accent.copy(alpha = accentAlpha), tilePx, stroke)
        drawRect(fadeBrush, size = Size(size.width, fadePx))
    }
}

private fun DrawScope.drawTiles(
    items: List<Pair<Doodle, List<Path>>>,
    color: Color,
    tilePx: Float,
    stroke: Stroke,
) {
    val dp = density // read it here, outside the transform blocks
    val cols = ceil(size.width / tilePx).toInt()
    val rows = ceil(size.height / tilePx).toInt()
    for (ty in 0 until rows) for (tx in 0 until cols) {
        withTransform({
            translate(tx * tilePx, ty * tilePx)
            scale(dp, dp, Offset.Zero) // 1 unit = 1dp, stroke scales with it
        }) {
            items.forEach { (doodle, paths) ->
                withTransform({
                    translate(doodle.x, doodle.y)
                    rotate(doodle.rot, Offset.Zero)
                }) {
                    if (paths.isEmpty()) drawCircle(color, radius = 1.5f, center = Offset.Zero)
                    else paths.forEach { drawPath(it, color, style = stroke) }
                }
            }
        }
    }
}

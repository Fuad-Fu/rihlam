package com.fuad.rihlam.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Squiggle(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    width: Dp = 92.dp,
    height: Dp = 10.dp,
    strokeWidth: Dp = 2.2.dp,
    waves: Int = 7,
) {
    Canvas(modifier.size(width, height)) {
        val sw = strokeWidth.toPx()
        val mid = size.height / 2f
        val peak = size.height * 0.35f
        val seg = (size.width - sw) / waves

        val path = Path().apply {
            moveTo(sw / 2f, mid)
            for (i in 0 until waves) {
                val x0 = sw / 2f + seg * i
                val dir = if (i % 2 == 0) -1f else 1f
                // A quadratic curve only reaches half its control offset, so double it.
                quadraticBezierTo(x0 + seg / 2f, mid + dir * peak * 2f, x0 + seg, mid)
            }
        }
        drawPath(
            path, color,
            style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

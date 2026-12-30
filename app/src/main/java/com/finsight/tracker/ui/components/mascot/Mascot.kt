package com.finsight.tracker.ui.components.mascot

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/**
 * The FinSight AI chat mark: a clean rounded speech bubble with a 4-point AI spark inside.
 * Parameters are kept for source compatibility with existing screen call sites.
 */
@Composable
fun Mascot(
    size: Dp,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") mood: MascotMood = MascotMood.Calm,
    @Suppress("UNUSED_PARAMETER") shape: MascotShape = MascotShape.Owl,
    tint: Color = MaterialTheme.colorScheme.primary,
    @Suppress("UNUSED_PARAMETER") value: Float = 0f,
    @Suppress("UNUSED_PARAMETER") look: Offset? = null,
    @Suppress("UNUSED_PARAMETER") interactive: Boolean = false,
    @Suppress("UNUSED_PARAMETER") alive: Boolean = false,
    @Suppress("UNUSED_PARAMETER") cue: MascotCue? = null,
    @Suppress("UNUSED_PARAMETER") containerColor: Color = Color.Unspecified,
) {
    Canvas(modifier = modifier.size(size)) {
        drawAiChatMark(tint)
    }
}

/** Draws the static FinSight AI chat mark for widgets/bitmaps. */
internal fun DrawScope.drawStaticOwl(
    @Suppress("UNUSED_PARAMETER") mood: MascotMood,
    tint: Color,
    @Suppress("UNUSED_PARAMETER") rtl: Boolean,
) {
    drawAiChatMark(tint)
}

/** Draws a rounded chat bubble outline with a 4-point AI sparkle centered inside. */
private fun DrawScope.drawAiChatMark(color: Color) {
    val u = size.minDimension / 24f

    // Rounded speech bubble with small tail at bottom-left
    val bubble = Path().apply {
        moveTo(7f * u, 4f * u)
        lineTo(17f * u, 4f * u)
        quadraticTo(21f * u, 4f * u, 21f * u, 8f * u)
        lineTo(21f * u, 13.5f * u)
        quadraticTo(21f * u, 17.5f * u, 17f * u, 17.5f * u)
        lineTo(10f * u, 17.5f * u)
        lineTo(5.5f * u, 20.5f * u)
        lineTo(6.2f * u, 17.3f * u)
        quadraticTo(3f * u, 16.8f * u, 3f * u, 13.5f * u)
        lineTo(3f * u, 8f * u)
        quadraticTo(3f * u, 4f * u, 7f * u, 4f * u)
        close()
    }
    drawPath(
        path = bubble,
        color = color,
        style = Stroke(width = 1.9f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // 4-point AI spark inside the bubble
    val cx = 12f * u
    val cy = 10.75f * u
    val outer = 3.8f * u
    val inner = 1.15f * u
    val spark = Path().apply {
        moveTo(cx, cy - outer)
        quadraticTo(cx + inner * 0.6f, cy - inner * 0.6f, cx + outer, cy)
        quadraticTo(cx + inner * 0.6f, cy + inner * 0.6f, cx, cy + outer)
        quadraticTo(cx - inner * 0.6f, cy + inner * 0.6f, cx - outer, cy)
        quadraticTo(cx - inner * 0.6f, cy - inner * 0.6f, cx, cy - outer)
        close()
    }
    drawPath(path = spark, color = color)
}

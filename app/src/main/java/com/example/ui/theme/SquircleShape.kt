package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Continuous-curvature squircle (superellipse-inspired) shape.
 * Uses smooth cubic Bezier corners with balanced handle tension for soft,
 * pillowy continuous curves without looking boxy or harshly rectangular.
 */
@Immutable
data class SquircleShape(
    val cornerRadius: Dp,
    val cornerControlFactor: Float = 0.28f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val width = size.width
        val height = size.height
        val maxRadius = min(width, height) / 2f
        val r = with(density) { cornerRadius.toPx() }.coerceIn(0f, maxRadius)
        val p = r * cornerControlFactor.coerceIn(0f, 0.55f)

        val path = Path().apply {
            moveTo(r, 0f)
            lineTo(width - r, 0f)
            cubicTo(width - p, 0f, width, p, width, r)
            lineTo(width, height - r)
            cubicTo(width, height - p, width - p, height, width - r, height)
            lineTo(r, height)
            cubicTo(p, height, 0f, height - p, 0f, height - r)
            lineTo(0f, r)
            cubicTo(0f, p, p, 0f, r, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Smooth squircle shape for primary and secondary action buttons. */
val AppButtonSquircle: Shape = SquircleShape(cornerRadius = 22.dp)

/** Soft squircle shape for chips, filter pills, and date options. */
val AppCompactSquircle: Shape = SquircleShape(cornerRadius = 18.dp)

/** Soft squircle shape for square icon buttons and cancel badges. */
val AppIconSquircle: Shape = SquircleShape(cornerRadius = 15.dp)

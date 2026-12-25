package com.example.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset

/**
 * Shared Rebound-inspired harmonic spring presets used across Rosaline for
 * tactile button compression, springy selection overshoot, and fluid sheet/list motion.
 */
object ReboundSprings {
    val PressFloat: SpringSpec<Float> = spring(
        dampingRatio = 0.52f,
        stiffness = 680f
    )

    val SelectionFloat: SpringSpec<Float> = spring(
        dampingRatio = 0.58f,
        stiffness = 520f
    )

    val SheetProgress: SpringSpec<Float> = spring(
        dampingRatio = 0.82f,
        stiffness = 380f
    )

    val SheetOffset: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.82f,
        stiffness = 380f
    )

    val PageFloat: SpringSpec<Float> = spring(
        dampingRatio = 0.84f,
        stiffness = 460f
    )

    val PageOffset: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.84f,
        stiffness = 460f
    )

    val ItemFade: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 420f
    )

    val ItemPlacement: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.74f,
        stiffness = 380f
    )
}

/**
 * Applies Rebound-style tactile press-and-rebound spring scaling driven by [interactionSource].
 */
fun Modifier.reboundPress(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.93f,
    enabled: Boolean = true
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = ReboundSprings.PressFloat,
        label = "rebound_press_scale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

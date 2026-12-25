package com.example.ui

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Controls whether app buttons use the classic flat style (true) or the Figma pop-out 3D inner
 * shadow style (false). Provided at the app root from user settings.
 */
val LocalFlatButtonsEnabled = compositionLocalOf { false }

/**
 * Secondary/light button surface color:
 * - Pop-out mode: pure white (#FFFFFF) on light themes and surfaceVariant on dark theme.
 * - Flat mode: classic Material 3 tonal primaryContainer surface so flat buttons contrast cleanly
 *   against white cards without needing 3D shadows.
 */
@Composable
fun popOutLightContainerColor(): Color {
    if (LocalFlatButtonsEnabled.current) {
        return MaterialTheme.colorScheme.primaryContainer
    }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.35f
    return if (isDarkTheme) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        Color.White
    }
}

/**
 * Subtle hairline outline for white pop-out buttons so edges remain crisp on white cards.
 * Returns null in Flat Buttons mode so flat tonal buttons stay clean and borderless like before.
 */
@Composable
fun popOutLightBorderStroke(): BorderStroke? {
    if (LocalFlatButtonsEnabled.current) {
        return null
    }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.35f
    return if (isDarkTheme) {
        BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    } else {
        BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.08f))
    }
}

/**
 * Draws a GPU-native, Figma-faithful inner shadow inside [shape] to create a tactile 3D "pop-out"
 * effect without washing or tinting the center of the button.
 *
 * Uses an EVEN_ODD inverse path (outer bounding frame minus the offset button shape) rendered with
 * plain SRC_OVER + [BlurMaskFilter] clipped to [shape], avoiding hardware DST_OUT blur artifacts
 * and keeping the button interior 100% pure container color.
 *
 * Default parameters match Figma's Inner Shadow: X = 0, Y = -2, Blur = 4, Spread = 0, #000000 @ 25%.
 */
fun Modifier.popOutInnerShadow(
    shape: Shape,
    color: Color = Color.Black.copy(alpha = 0.25f),
    blur: Dp = 4.dp,
    offsetX: Dp = 0.dp,
    offsetY: Dp = (-2).dp
): Modifier = drawWithContent {
    if (size.width > 0f && size.height > 0f && color.alpha > 0f) {
        val outline = shape.createOutline(size, layoutDirection, this)
        val composePath = Path().apply {
            when (outline) {
                is Outline.Rectangle -> addRect(outline.rect)
                is Outline.Rounded -> addRoundRect(outline.roundRect)
                is Outline.Generic -> addPath(outline.path)
            }
        }
        val androidPath = composePath.asAndroidPath()
        // Match Figma's CSS Gaussian blur (sigma = blur / 2) to Android Skia's BlurMaskFilter radius
        val blurPx = (blur.toPx() * 0.85f).coerceAtLeast(1f)
        val dxPx = offsetX.toPx()
        val dyPx = offsetY.toPx()
        val pad = blurPx * 4f + abs(dxPx) + abs(dyPx) + 16f

        val inverseShadowPath = android.graphics.Path().apply {
            fillType = android.graphics.Path.FillType.EVEN_ODD
            addRect(
                -pad,
                -pad,
                size.width + pad,
                size.height + pad,
                android.graphics.Path.Direction.CW
            )
            addPath(androidPath, dxPx, dyPx)
        }

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color.toArgb()
            style = Paint.Style.FILL
            maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
        }

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas
            val clipSave = nativeCanvas.save()
            nativeCanvas.clipPath(androidPath)
            nativeCanvas.drawPath(inverseShadowPath, shadowPaint)
            nativeCanvas.restoreToCount(clipSave)
        }
    }

    drawContent()
}

/**
 * Applies the pop-out inner shadow adapted cleanly for both light and dark button fills:
 * - Light buttons: Figma Inner Shadow (X: 0, Y: -2.dp, Blur: 4.dp, #000000 @ 25%).
 * - Dark/Black buttons: Subtle top inner sheen (Y: +2.dp, Blur: 4.dp, #FFFFFF @ 20%) paired with
 *   a deep bottom inner shadow (Y: -2.dp, Blur: 4.dp, #000000 @ 45%) so dark buttons pop out
 *   while keeping a rich, true-black center.
 */
fun Modifier.popOutButtonShadow(
    shape: Shape,
    isDarkFill: Boolean
): Modifier = if (isDarkFill) {
    this
        .popOutInnerShadow(
            shape = shape,
            color = Color.White.copy(alpha = 0.20f),
            blur = 4.dp,
            offsetX = 0.dp,
            offsetY = 2.dp
        )
        .popOutInnerShadow(
            shape = shape,
            color = Color.Black.copy(alpha = 0.45f),
            blur = 4.dp,
            offsetX = 0.dp,
            offsetY = (-2).dp
        )
} else {
    this.popOutInnerShadow(
        shape = shape,
        color = Color.Black.copy(alpha = 0.25f),
        blur = 4.dp,
        offsetX = 0.dp,
        offsetY = (-2).dp
    )
}

@Composable
fun PopOutButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(50),
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    minWidth: Dp = 58.dp,
    minHeight: Dp = 40.dp,
    content: @Composable RowScope.() -> Unit
) {
    val isFlat = LocalFlatButtonsEnabled.current
    val effectiveContainerColor = if (enabled) {
        containerColor
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }
    val effectiveContentColor = if (enabled) {
        contentColor
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }
    val isDarkFill = effectiveContainerColor.luminance() < 0.35f
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = effectiveContainerColor,
        contentColor = effectiveContentColor,
        border = border,
        interactionSource = interactionSource,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .reboundPress(
                interactionSource = interactionSource,
                pressedScale = 0.94f,
                enabled = enabled
            )
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
                .then(
                    if (enabled && !isFlat) {
                        Modifier.popOutButtonShadow(shape = shape, isDarkFill = isDarkFill)
                    } else {
                        Modifier
                    }
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            ProvideTextStyle(value = MaterialTheme.typography.labelLarge) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

@Composable
fun PopOutCircleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 40.dp,
    containerColor: Color = popOutLightContainerColor(),
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    border: BorderStroke? = popOutLightBorderStroke(),
    content: @Composable () -> Unit
) {
    val isFlat = LocalFlatButtonsEnabled.current
    val resolvedContainerColor = if (isFlat) Color.Transparent else containerColor
    val resolvedBorder = if (isFlat) null else border
    val isDarkFill = resolvedContainerColor.luminance() < 0.35f
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = resolvedContainerColor,
        contentColor = contentColor,
        border = resolvedBorder,
        interactionSource = interactionSource,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .reboundPress(
                interactionSource = interactionSource,
                pressedScale = 0.88f,
                enabled = enabled
            )
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .then(
                    if (enabled && !isFlat) {
                        Modifier.popOutButtonShadow(shape = CircleShape, isDarkFill = isDarkFill)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

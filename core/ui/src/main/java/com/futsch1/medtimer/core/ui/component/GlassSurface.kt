package com.futsch1.medtimer.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/**
 * Translucent, lightly highlighted container used for the app's liquid-glass surfaces.
 *
 * The glass is painted rather than blurred: a translucent fill, a diagonal sheen, and a bright
 * top-left edge over the backdrop keep it cheap to draw and readable at any text contrast. The fill
 * turns more opaque in dark mode so the text keeps its contrast; [fillAlphaScale] lets a surface sit
 * closer to the backdrop (the floating navigation pill) without changing the shared defaults.
 *
 * No drop shadow is drawn: on a large translucent shape `Modifier.shadow` renders as a hard,
 * offset slab on some renderers (observed on the emulator), which reads as a second panel rather
 * than a shadow. Separation comes from the edge highlight and the backdrop instead.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    tint: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    fillAlphaScale: Float = 1f,
    sheenAlphaScale: Float = 1f,
    content: @Composable BoxScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.surface.luminance() < 0.5f
    val topAlpha = (if (isDark) 0.78f else 0.58f) * fillAlphaScale
    val bottomAlpha = (if (isDark) 0.60f else 0.40f) * fillAlphaScale
    val sheen = Color.White.copy(alpha = (if (isDark) 0.10f else 0.24f) * sheenAlphaScale)
    val borderTop = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.86f)
    val borderBottom = if (isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.26f)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(tint.copy(alpha = topAlpha), tint.copy(alpha = bottomAlpha)),
                ),
            )
            .drawBehind {
                // Diagonal specular sheen: a soft light source above the surface, fading before it
                // reaches the middle, so the lower half stays dark enough for labels.
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(sheen, Color.Transparent),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.85f, size.height * 0.75f),
                    ),
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(borderTop, borderBottom)),
                shape = shape,
            ),
    ) {
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/** Translucent container colour for glass-styled cards, tuned to stay legible in both themes. */
@Composable
fun glassCardColor(): Color {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.surface.luminance() < 0.5f
    return colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.82f else 0.70f)
}

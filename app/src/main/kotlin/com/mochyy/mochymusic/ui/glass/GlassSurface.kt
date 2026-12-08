// GlassSurface.kt
//
// The Glass Music panel: a live backdrop blur (GlassPillBackground, which
// samples the screen the app already records in GlassState) plus the demo's
// recipe on top — a faint white tint, a lit rim that is brighter at the top,
// a top sheen and a soft shadow. Over a flat black background it reads as
// dark glass; over blurred artwork it reads as the demo's liquid glass.
// When no glass root is in scope (dialogs, detached sheets) the blur step
// draws nothing and the panel falls back to its tint alone, so it never
// crashes and never shows a hole.

package com.mochyy.mochymusic.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.LocalGlassState
import com.mochyy.mochymusic.ui.component.GlassPillBackground
import com.mochyy.mochymusic.ui.component.GlassState

/**
 * The rim: a 1dp vertical gradient, bright at the top edge fading to dim at
 * the bottom — the demo's lit rim.
 */
@Composable
fun glassRimBrush(): Brush {
    val colors = LocalGlassColors.current
    return remember(colors) {
        Brush.verticalGradient(
            0f to colors.borderTop,
            0.5f to colors.border,
            1f to colors.borderBottom,
        )
    }
}

/**
 * A glass panel. [tint] is the faint white fill; [blurRadius] is the live
 * backdrop blur (the demo's 20px). The rim is drawn last, on top of the
 * content, so it stays crisp.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(GlassRadii.Panel),
    // null keeps the demo's panel fill; a caller's tint overrides it.
    tint: Color? = null,
    blurRadius: Float = GlassBlurRadius,
    border: Boolean = true,
    sheen: Boolean = true,
    shadow: Shadow? = GlassShadow,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalGlassColors.current
    val resolvedTint = tint ?: colors.panelFill
    val glassState = LocalGlassState.current ?: remember { GlassState() }
    val rim = glassRimBrush()
    // The content drives the size; the blur, sheen and rim layers match it
    // (matchParentSize), so a panel wraps its content like a Card does.
    Box(
        modifier = modifier
            .clip(shape)
            .then(if (shadow != null) Modifier.dropShadow(shape, shadow) else Modifier),
    ) {
        GlassPillBackground(
            state = glassState,
            blurRadius = { blurRadius },
            tint = resolvedTint,
            shape = shape,
            modifier = Modifier.matchParentSize(),
        )
        if (sheen) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to colors.sheen,
                            0.45f to Color.Transparent,
                        ),
                        shape,
                    ),
            )
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            content()
        }
        if (border) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(1.dp, rim, shape),
            )
        }
    }
}

/**
 * A glass card: a panel with the demo's control radius, for list rows,
 * settings groups and small tiles.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    tint: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassPanel(
        modifier = modifier,
        shape = RoundedCornerShape(GlassRadii.Control),
        tint = tint,
        content = content,
    )
}

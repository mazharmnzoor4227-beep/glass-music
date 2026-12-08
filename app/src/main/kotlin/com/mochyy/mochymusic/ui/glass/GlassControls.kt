// GlassControls.kt
//
// Glass Music controls, rebuilt from the Glassy UI web demo
// (glass-button, glass-segmented-control, glass-input, glass-switch,
// glass-slider, glass-badge, glass-progress, glass-avatar, glass-skeleton):
// the same shapes, fills and spring motion, in Compose. Small surfaces use
// a static translucent fill (the demo caps blur on small controls too);
// panels and fields use the live blur through GlassPanel.

package com.mochyy.mochymusic.ui.glass

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Button kinds from the demo: primary is a solid surface, prominent is the blue fill, ghost is clear glass, soft is a faint fill. */
enum class GlassButtonVariant { Primary, Prominent, Ghost, Soft }

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: GlassButtonVariant = GlassButtonVariant.Ghost,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = LocalGlassColors.current
    val shape = RoundedCornerShape(GlassRadii.Control)
    val fill = when (variant) {
        GlassButtonVariant.Primary -> colors.opaqueSurface
        GlassButtonVariant.Prominent -> colors.prominentFill
        GlassButtonVariant.Ghost -> colors.controlFill
        GlassButtonVariant.Soft -> colors.controlFill
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill, shape)
            .border(1.dp, glassRimBrush(), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** A pill chip, selected or not — the demo's badge/chip on glass. */
@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = LocalGlassColors.current
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) colors.controlFillPressed else colors.controlFill,
                shape,
            )
            .border(1.dp, glassRimBrush(), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Box(modifier = Modifier.padding(end = 6.dp)) { leadingIcon() }
            }
            Text(
                text = text,
                style = TextStyle(fontSize = 13.sp, color = colors.foreground),
            )
        }
    }
}

/** A small pill badge — count, format tag, "NEW" — the demo's glass badge. */
@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalGlassColors.current
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.controlFill, CircleShape)
            .border(1.dp, glassRimBrush(), CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyle(fontSize = 11.sp, color = colors.mutedForeground),
        )
    }
}

/** A recessed glass text field — the demo's glass input. */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
) {
    val colors = LocalGlassColors.current
    GlassPanel(
        modifier = modifier,
        shape = RoundedCornerShape(GlassRadii.Control),
        tint = colors.controlFill,
        sheen = false,
        shadow = null,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = LocalTextStyle.current.copy(color = colors.foreground),
            cursorBrush = SolidColor(colors.foreground),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            decorationBox = { inner ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (leadingIcon != null) {
                        Box(modifier = Modifier.padding(end = 8.dp)) { leadingIcon() }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = TextStyle(fontSize = 15.sp, color = colors.mutedForeground),
                            )
                        }
                        inner()
                    }
                    if (trailingIcon != null) {
                        Box(modifier = Modifier.padding(start = 8.dp)) { trailingIcon() }
                    }
                }
            },
        )
    }
}

/**
 * The demo's segmented control: a spring bubble slides behind the selected
 * item. The same pill is the demo's tab row, so [GlassTabs] is this with tab
 * labels.
 */
@Composable
fun GlassSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalGlassColors.current
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(GlassRadii.Control))
            .background(colors.controlFill, RoundedCornerShape(GlassRadii.Control))
            .border(1.dp, glassRimBrush(), RoundedCornerShape(GlassRadii.Control))
            .height(40.dp),
    ) {
        val count = items.size.coerceAtLeast(1)
        val itemWidth = maxWidth / count
        val pillX by animateDpAsState(
            targetValue = itemWidth * selectedIndex.coerceIn(0, count - 1),
            animationSpec = spring(
                stiffness = Spring.StiffnessMediumLow,
                dampingRatio = 0.8f,
            ),
            label = "segmented_pill",
        )
        Box(
            modifier = Modifier
                .offset(x = pillX)
                .width(itemWidth)
                .fillMaxHeight()
                .padding(3.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                .border(1.dp, glassRimBrush(), RoundedCornerShape(12.dp)),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = if (index == selectedIndex) colors.foreground else colors.mutedForeground,
                        ),
                    )
                }
            }
        }
    }
}

/** Pill tabs — the demo's glass tab row. */
@Composable
fun GlassTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSegmentedControl(
        items = items,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        modifier = modifier,
    )
}

/** iOS-style switch on glass: white knob, green when on. */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = Color(0xFF34C759),
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
            uncheckedBorderColor = Color.Transparent,
        ),
    )
}

/** A slider on glass: white thumb and track. */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Color.White,
            inactiveTrackColor = Color.White.copy(alpha = 0.30f),
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent,
        ),
    )
}

/** Linear progress on glass. */
@Composable
fun GlassProgress(
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    LinearProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = Color.White,
        trackColor = Color.White.copy(alpha = 0.20f),
    )
}

/** Circular progress on glass. */
@Composable
fun GlassSpinner(
    modifier: Modifier = Modifier,
) {
    CircularProgressIndicator(
        modifier = modifier,
        color = Color.White,
        trackColor = Color.White.copy(alpha = 0.20f),
    )
}

/**
 * A circular avatar with a glass ring. The image itself is the caller's
 * content, so any image loader works.
 */
@Composable
fun GlassAvatar(
    size: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(2.dp, glassRimBrush(), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** A pulsing glass placeholder — the demo's skeleton, for loading rows. */
@Composable
fun GlassSkeleton(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(GlassRadii.Control),
) {
    val transition = rememberInfiniteTransition(label = "glass_skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeleton_alpha",
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Color.White.copy(alpha = 0.08f + 0.10f * alpha),
                shape,
            ),
    )
}

/** A glass toast surface — content is the caller's text or row. */
@Composable
fun GlassToast(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassPanel(
        modifier = modifier,
        shape = RoundedCornerShape(GlassRadii.Control),
        tint = LocalGlassColors.current.overlaySurface,
        content = content,
    )
}

// GlassTokens.kt
//
// Glass Music design tokens, taken from the Glassy UI web demo
// (glassy-ui-demo, src/components/glassyui/styles/liquid.css, dark theme):
// frosted surfaces are a live backdrop blur plus a faint white tint, a lit
// rim that is brighter at the top, a top sheen, large radii and soft shadows.
// Glass only reads over photo / gradient / busy content, so these tokens are
// paired with the app's real backdrop blur (GlassPillBackground) and with
// blurred artwork backdrops on the player, never over a flat colour.

package com.mochyy.mochymusic.ui.glass

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.dp

@Immutable
data class GlassColors(
    /** main text on glass — #f5f5f7 */
    val foreground: Color,
    /** secondary text on glass — #e5e5ea */
    val mutedForeground: Color,
    /** panel fill — rgba(255, 255, 255, 0.04) */
    val panelFill: Color,
    /** control fill — rgba(245, 245, 247, 0.08) */
    val controlFill: Color,
    /** control fill, pressed/hover — rgba(245, 245, 247, 0.14) */
    val controlFillPressed: Color,
    /** hairline rim — rgba(245, 245, 247, 0.22) */
    val border: Color,
    /** rim at the top edge, brighter so the light catches it */
    val borderTop: Color,
    /** rim at the bottom edge, dimmer */
    val borderBottom: Color,
    /** solid surface for buttons — #2c2c2e */
    val opaqueSurface: Color,
    /** raised overlay surface — rgb(44 44 46 / 0.78) */
    val overlaySurface: Color,
    /** dim behind dialogs and sheets — rgb(0 0 0 / 0.45) */
    val scrim: Color,
    /** prominent button fill — #0067d9 */
    val prominentFill: Color,
    /** switch/slider knob — #ffffff */
    val knob: Color,
    /** top sheen over a panel */
    val sheen: Color,
    /** floating chrome (nav dock, mini player) — #131313 */
    val chrome: Color,
)

val DefaultGlassColors = GlassColors(
    foreground = Color(0xFFF5F5F7),
    mutedForeground = Color(0xFFE5E5EA),
    panelFill = Color.White.copy(alpha = 0.04f),
    controlFill = Color.White.copy(alpha = 0.08f),
    controlFillPressed = Color.White.copy(alpha = 0.14f),
    border = Color(0xFFF5F5F7).copy(alpha = 0.22f),
    borderTop = Color.White.copy(alpha = 0.35f),
    borderBottom = Color.White.copy(alpha = 0.08f),
    opaqueSurface = Color(0xFF2C2C2E),
    overlaySurface = Color(0xFF2C2C2E).copy(alpha = 0.78f),
    scrim = Color.Black.copy(alpha = 0.45f),
    prominentFill = Color(0xFF0067D9),
    knob = Color.White,
    sheen = Color.White.copy(alpha = 0.10f),
    chrome = Color(0xFF131313),
)

val LocalGlassColors = staticCompositionLocalOf { DefaultGlassColors }

/** Radii from the demo: panels 24, controls 16. */
object GlassRadii {
    val Panel = 24.dp
    val Control = 16.dp
    val Sheet = 28.dp
    val Dialog = 28.dp
}

/** Live backdrop blur radius for panels — the demo's --lg-glass-blur (20px). */
const val GlassBlurRadius = 20f

/** The demo's panel shadow: 0 1px 2px black/0.18, 0 8px 24px -4px black/0.28. */
val GlassShadow = Shadow(
    radius = 8.dp,
    color = Color.Black.copy(alpha = 0.28f),
    spread = 2.dp,
)

/** The demo's raised shadow for dialogs and sheets. */
val GlassShadowRaised = Shadow(
    radius = 30.dp,
    color = Color.Black.copy(alpha = 0.55f),
    spread = 6.dp,
)

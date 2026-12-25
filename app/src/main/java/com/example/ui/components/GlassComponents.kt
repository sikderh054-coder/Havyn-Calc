package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.WordLanguage
import com.example.ui.theme.GlassTheme
import com.example.ui.theme.NotoSansBengaliFamily
import com.example.ui.theme.PlusJakartaSansFamily

private val PillShape = RoundedCornerShape(percent = 50)
private val DefaultCardShape = RoundedCornerShape(30.dp)
private val KeySpringSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessHigh
)
private val FastFlashOutSpec = tween<Float>(durationMillis = 120)
private val InstantFlashInSpec = tween<Float>(durationMillis = 32)
private val FastColorSpec = tween<Color>(durationMillis = 180)

/**
 * Pure monochrome Liquid Glass canvas (#000000 pitch-black in Dark Mode, #F5F5F7 in Light Mode).
 * Uses drawWithCache so all radial caustic gradients are computed ONCE per size/theme change
 * with ZERO per-frame allocations and ZERO continuous UI-thread animation churn.
 */
@Composable
fun AuroraGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = GlassTheme.palette
    val bgStart by animateColorAsState(palette.bgStart, FastColorSpec, label = "bgStart")
    val bgMid by animateColorAsState(palette.bgMid, FastColorSpec, label = "bgMid")
    val bgEnd by animateColorAsState(palette.bgEnd, FastColorSpec, label = "bgEnd")

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val baseDim = maxOf(w, h)
                val causticAlpha = if (palette.isDark) 0.085f else 0.55f

                val baseBrush = Brush.linearGradient(
                    colors = listOf(bgStart, bgMid, bgEnd),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )

                val c1 = Offset(w * 0.16f, h * 0.12f)
                val r1 = baseDim * 0.44f
                val orbBrush1 = Brush.radialGradient(
                    colors = listOf(palette.orbOne.copy(alpha = causticAlpha), Color.Transparent),
                    center = c1,
                    radius = r1
                )

                val c2 = Offset(w * 0.88f, h * 0.40f)
                val r2 = baseDim * 0.40f
                val orbBrush2 = Brush.radialGradient(
                    colors = listOf(palette.orbTwo.copy(alpha = causticAlpha * 0.72f), Color.Transparent),
                    center = c2,
                    radius = r2
                )

                val c3 = Offset(w * 0.25f, h * 0.88f)
                val r3 = baseDim * 0.38f
                val orbBrush3 = Brush.radialGradient(
                    colors = listOf(palette.orbThree.copy(alpha = causticAlpha * 0.60f), Color.Transparent),
                    center = c3,
                    radius = r3
                )

                onDrawBehind {
                    drawRect(brush = baseBrush)
                    drawCircle(brush = orbBrush1, center = c1, radius = r1)
                    drawCircle(brush = orbBrush2, center = c2, radius = r2)
                    drawCircle(brush = orbBrush3, center = c3, radius = r3)
                }
            },
        content = content
    )
}

/**
 * Refined Liquid Glass surface with cached gradient fills, specular border, and upper inner reflection.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = DefaultCardShape,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    elevation: Dp = 8.dp,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = GlassTheme.palette
    val resolvedBorder = borderColor ?: palette.cardBorder
    val shadowAlpha = if (palette.isDark) 0.55f else 0.08f
    val shadowColor = remember(shadowAlpha) { Color.Black.copy(alpha = shadowAlpha) }

    val fillBrush = remember(palette.cardFillTop, palette.cardFillBottom) {
        Brush.verticalGradient(colors = listOf(palette.cardFillTop, palette.cardFillBottom))
    }
    val borderBrush = remember(palette.cardSpecular, resolvedBorder) {
        Brush.linearGradient(
            colors = listOf(
                palette.cardSpecular,
                resolvedBorder,
                resolvedBorder.copy(alpha = resolvedBorder.alpha * 0.35f),
                palette.cardSpecular.copy(alpha = palette.cardSpecular.alpha * 0.55f)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(brush = fillBrush)
            .drawWithCache {
                val glowHeight = size.height * 0.24f
                val cornerPx = 30.dp.toPx()
                val glowBrush = Brush.verticalGradient(
                    colors = listOf(palette.cardInnerGlow, Color.Transparent),
                    startY = 0f,
                    endY = glowHeight
                )
                val glowSize = Size(size.width, glowHeight)
                val glowRadius = CornerRadius(cornerPx, cornerPx)
                onDrawWithContent {
                    drawContent()
                    drawRoundRect(
                        brush = glowBrush,
                        topLeft = Offset.Zero,
                        size = glowSize,
                        cornerRadius = glowRadius
                    )
                }
            }
            .border(width = 0.85.dp, brush = borderBrush, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

enum class GlassKeyStyle {
    NUMBER,
    UTILITY,
    DANGER,
    OPERATOR,
    EQUALS
}

/**
 * Tactile iPhone-inspired Liquid Glass circular/pill key optimized for zero-lag taps:
 * all brushes are cached per palette/style and press scale/refraction execute purely in the
 * graphics/draw phase without recomposing the button label.
 */
@Composable
fun GlassCalcKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GlassKeyStyle = GlassKeyStyle.NUMBER,
    testTag: String? = null,
    icon: (@Composable () -> Unit)? = null
) {
    val palette = GlassTheme.palette
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = KeySpringSpec,
        label = "key_scale"
    )
    val flashState = animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = if (isPressed) InstantFlashInSpec else FastFlashOutSpec,
        label = "key_flash"
    )

    val bgBrush = remember(palette, style) {
        when (style) {
            GlassKeyStyle.NUMBER -> Brush.verticalGradient(
                listOf(palette.keyNumberFillTop, palette.keyNumberFillBottom)
            )
            GlassKeyStyle.UTILITY, GlassKeyStyle.DANGER -> Brush.verticalGradient(
                listOf(palette.keyUtilityFillTop, palette.keyUtilityFillBottom)
            )
            GlassKeyStyle.OPERATOR -> Brush.verticalGradient(
                listOf(palette.keyOperatorFillTop, palette.keyOperatorFillBottom)
            )
            GlassKeyStyle.EQUALS -> Brush.verticalGradient(
                listOf(palette.keyEqualsStart, palette.keyEqualsEnd)
            )
        }
    }
    val borderBrush = remember(palette, style) {
        val borderColor = when (style) {
            GlassKeyStyle.NUMBER -> palette.keyNumberBorder
            GlassKeyStyle.UTILITY, GlassKeyStyle.DANGER -> palette.keyUtilityBorder
            GlassKeyStyle.OPERATOR -> palette.keyOperatorBorder
            GlassKeyStyle.EQUALS -> if (palette.isDark) Color.White else Color.Black.copy(alpha = 0.35f)
        }
        Brush.linearGradient(
            listOf(
                borderColor,
                borderColor.copy(alpha = borderColor.alpha * 0.35f),
                borderColor.copy(alpha = borderColor.alpha * 0.72f)
            )
        )
    }
    val contentColor = when (style) {
        GlassKeyStyle.NUMBER -> palette.keyNumberContent
        GlassKeyStyle.UTILITY -> palette.keyUtilityContent
        GlassKeyStyle.DANGER -> palette.keyDangerContent
        GlassKeyStyle.OPERATOR -> palette.keyOperatorContent
        GlassKeyStyle.EQUALS -> palette.keyEqualsContent
    }
    val shadowColor = remember(palette.isDark, style) {
        if (style == GlassKeyStyle.EQUALS && palette.isDark) {
            Color.White.copy(alpha = 0.16f)
        } else {
            Color.Black.copy(alpha = if (palette.isDark) 0.45f else 0.08f)
        }
    }
    val rippleIndication = remember(contentColor) {
        ripple(bounded = true, color = contentColor.copy(alpha = 0.18f))
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .shadow(
                elevation = if (style == GlassKeyStyle.EQUALS) 8.dp else 4.dp,
                shape = PillShape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(PillShape)
            .background(bgBrush)
            .drawWithCache {
                val specularBrush = if (style != GlassKeyStyle.EQUALS) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.12f else 0.42f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.42f
                    )
                } else null
                val baseFlashAlpha = palette.pressFlash.alpha
                onDrawWithContent {
                    drawContent()
                    if (specularBrush != null) {
                        drawRect(brush = specularBrush)
                    }
                    val f = flashState.value
                    if (f > 0.01f) {
                        drawRect(color = palette.pressFlash.copy(alpha = baseFlashAlpha * f))
                    }
                }
            }
            .border(width = 0.85.dp, brush = borderBrush, shape = PillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = rippleIndication,
                role = Role.Button,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            icon()
        } else {
            Text(
                text = label,
                color = contentColor,
                fontFamily = PlusJakartaSansFamily,
                fontWeight = when (style) {
                    GlassKeyStyle.OPERATOR, GlassKeyStyle.EQUALS -> FontWeight.Medium
                    GlassKeyStyle.UTILITY, GlassKeyStyle.DANGER -> FontWeight.SemiBold
                    else -> FontWeight.Normal
                },
                fontSize = when (style) {
                    GlassKeyStyle.OPERATOR, GlassKeyStyle.EQUALS -> 30.sp
                    GlassKeyStyle.UTILITY, GlassKeyStyle.DANGER -> 20.sp
                    else -> 28.sp
                },
                maxLines = 1
            )
        }
    }
}

/**
 * Monochrome Liquid Glass pill toggle for switching Number-to-Words output between EN and বাংলা.
 */
@Composable
fun WordLanguageToggle(
    selected: WordLanguage,
    onSelect: (WordLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = GlassTheme.palette
    Row(
        modifier = modifier
            .clip(PillShape)
            .background(palette.pillTrack)
            .border(0.8.dp, palette.cardBorder, PillShape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LanguageChip(
            label = stringResource(R.string.lang_en),
            isSelected = selected == WordLanguage.ENGLISH,
            useBengaliFont = false,
            testTag = "lang_toggle_en",
            onClick = { onSelect(WordLanguage.ENGLISH) }
        )
        LanguageChip(
            label = stringResource(R.string.lang_bn),
            isSelected = selected == WordLanguage.BENGALI,
            useBengaliFont = true,
            testTag = "lang_toggle_bn",
            onClick = { onSelect(WordLanguage.BENGALI) }
        )
    }
}

@Composable
private fun LanguageChip(
    label: String,
    isSelected: Boolean,
    useBengaliFont: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = GlassTheme.palette
    val bgState = animateColorAsState(
        targetValue = if (isSelected) palette.pillActive else Color.Transparent,
        animationSpec = FastColorSpec,
        label = "lang_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (isSelected) {
            if (palette.isDark) Color.Black else Color.White
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = FastColorSpec,
        label = "lang_fg"
    )
    Box(
        modifier = Modifier
            .testTag(testTag)
            .defaultMinSize(minWidth = 48.dp, minHeight = 34.dp)
            .clip(PillShape)
            .drawBehind { drawRect(bgState.value) }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontFamily = if (useBengaliFont) NotoSansBengaliFamily else PlusJakartaSansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

/**
 * Monochrome Liquid Glass pill button to copy the current result with instant visual inversion feedback.
 */
@Composable
fun CopyResultButton(
    copied: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "copy_result_button"
) {
    val palette = GlassTheme.palette
    val bg by animateColorAsState(
        targetValue = if (copied) palette.pillActive else palette.pillTrack,
        animationSpec = FastColorSpec,
        label = "copy_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (copied) {
            if (palette.isDark) Color.Black else Color.White
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = FastColorSpec,
        label = "copy_fg"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .testTag(testTag)
            .defaultMinSize(minHeight = 48.dp),
        shape = PillShape,
        color = bg,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (copied) palette.pillActive else palette.cardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_result),
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (copied) stringResource(R.string.copied_label) else stringResource(R.string.copy_label),
                color = fg,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * High-contrast monochrome Liquid Glass preset chip with >= 48.dp minimum touch target.
 */
@Composable
fun GlassPresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val palette = GlassTheme.palette
    val bg = if (selected) palette.pillActive else palette.pillTrack
    val fg = if (selected) {
        if (palette.isDark) Color.Black else Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Surface(
        onClick = onClick,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        shape = PillShape,
        color = bg,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (selected) palette.pillActive else palette.cardBorder
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg
            )
        }
    }
}

package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.drawWithContent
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
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure monochrome Liquid Glass canvas (#000000 pitch-black in Dark Mode, #F5F5F7 in Light Mode)
 * with ultra-subtle drifting silver/white caustic light glows for realistic glass refraction.
 */
@Composable
fun AuroraGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = GlassTheme.palette
    val bgStart by animateColorAsState(palette.bgStart, tween(340), label = "bgStart")
    val bgMid by animateColorAsState(palette.bgMid, tween(340), label = "bgMid")
    val bgEnd by animateColorAsState(palette.bgEnd, tween(340), label = "bgEnd")
    val orbOne by animateColorAsState(palette.orbOne, tween(380), label = "orbOne")
    val orbTwo by animateColorAsState(palette.orbTwo, tween(380), label = "orbTwo")
    val orbThree by animateColorAsState(palette.orbThree, tween(380), label = "orbThree")

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_caustic_drift")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 26000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "caustic_phase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseDim = maxOf(w, h)

            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(bgStart, bgMid, bgEnd),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            )

            // Whisper-subtle silver/white liquid light caustics so #000000 stays crisp & pitch black
            val causticAlpha = if (palette.isDark) 0.085f else 0.55f

            val c1 = Offset(
                x = w * (0.16f + 0.07f * sin(phase)),
                y = h * (0.12f + 0.05f * cos(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbOne.copy(alpha = causticAlpha), Color.Transparent),
                    center = c1,
                    radius = baseDim * 0.44f
                ),
                center = c1,
                radius = baseDim * 0.44f
            )

            val c2 = Offset(
                x = w * (0.88f + 0.06f * cos(phase + 1.4f)),
                y = h * (0.40f + 0.07f * sin(phase + 1.4f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbTwo.copy(alpha = causticAlpha * 0.72f), Color.Transparent),
                    center = c2,
                    radius = baseDim * 0.40f
                ),
                center = c2,
                radius = baseDim * 0.40f
            )

            val c3 = Offset(
                x = w * (0.25f + 0.08f * sin(phase + 2.8f)),
                y = h * (0.88f + 0.05f * cos(phase + 2.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbThree.copy(alpha = causticAlpha * 0.60f), Color.Transparent),
                    center = c3,
                    radius = baseDim * 0.38f
                ),
                center = c3,
                radius = baseDim * 0.38f
            )
        }
        content()
    }
}

/**
 * Refined Liquid Glass surface with translucent frosted fill, delicate diagonal specular border,
 * and subtle upper-edge inner glass reflection.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(30.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    elevation: Dp = 8.dp,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = GlassTheme.palette
    val resolvedBorder = borderColor ?: palette.cardBorder
    val shadowAlpha = if (palette.isDark) 0.55f else 0.08f

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = shadowAlpha),
                spotColor = Color.Black.copy(alpha = shadowAlpha)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.cardFillTop, palette.cardFillBottom)
                )
            )
            .drawWithContent {
                drawContent()
                // Subtle top specular highlight band simulating curved liquid glass refraction
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.cardInnerGlow, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.24f
                    ),
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height * 0.24f),
                    cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx())
                )
            }
            .border(
                width = 0.85.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.cardSpecular,
                        resolvedBorder,
                        resolvedBorder.copy(alpha = resolvedBorder.alpha * 0.35f),
                        palette.cardSpecular.copy(alpha = palette.cardSpecular.alpha * 0.55f)
                    )
                ),
                shape = shape
            )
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
 * Tactile iPhone-inspired Liquid Glass circular/pill key with crisp B&W contrast,
 * inner specular rim, spring press bounce, and liquid press refraction flash.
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

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "key_scale"
    )
    val flashAlpha by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (isPressed) 60 else 180),
        label = "key_flash"
    )

    val shape = RoundedCornerShape(percent = 50)
    val bgBrush = when (style) {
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
    val borderColor = when (style) {
        GlassKeyStyle.NUMBER -> palette.keyNumberBorder
        GlassKeyStyle.UTILITY, GlassKeyStyle.DANGER -> palette.keyUtilityBorder
        GlassKeyStyle.OPERATOR -> palette.keyOperatorBorder
        GlassKeyStyle.EQUALS -> if (palette.isDark) Color.White else Color.Black.copy(alpha = 0.35f)
    }
    val contentColor = when (style) {
        GlassKeyStyle.NUMBER -> palette.keyNumberContent
        GlassKeyStyle.UTILITY -> palette.keyUtilityContent
        GlassKeyStyle.DANGER -> palette.keyDangerContent
        GlassKeyStyle.OPERATOR -> palette.keyOperatorContent
        GlassKeyStyle.EQUALS -> palette.keyEqualsContent
    }
    val shadowColor = if (style == GlassKeyStyle.EQUALS && palette.isDark) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.Black.copy(alpha = if (palette.isDark) 0.45f else 0.08f)
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .shadow(
                elevation = if (style == GlassKeyStyle.EQUALS) 8.dp else 4.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(bgBrush)
            .drawWithContent {
                drawContent()
                // Delicate top specular crescent inside the liquid-glass key
                if (style != GlassKeyStyle.EQUALS) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (palette.isDark) 0.12f else 0.42f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.42f
                        )
                    )
                }
                // Liquid refraction highlight flash on press
                if (flashAlpha > 0.01f) {
                    drawRect(
                        color = palette.pressFlash.copy(alpha = palette.pressFlash.alpha * flashAlpha)
                    )
                }
            }
            .border(
                width = 0.85.dp,
                brush = Brush.linearGradient(
                    listOf(
                        borderColor,
                        borderColor.copy(alpha = borderColor.alpha * 0.35f),
                        borderColor.copy(alpha = borderColor.alpha * 0.72f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = contentColor.copy(alpha = 0.18f)),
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
            .clip(RoundedCornerShape(50))
            .background(palette.pillTrack)
            .border(0.8.dp, palette.cardBorder, RoundedCornerShape(50))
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
    val bg by animateColorAsState(
        targetValue = if (isSelected) palette.pillActive else Color.Transparent,
        animationSpec = tween(220),
        label = "lang_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (isSelected) {
            if (palette.isDark) Color.Black else Color.White
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(220),
        label = "lang_fg"
    )
    Box(
        modifier = Modifier
            .testTag(testTag)
            .defaultMinSize(minWidth = 48.dp, minHeight = 34.dp)
            .clip(RoundedCornerShape(50))
            .background(bg)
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
        animationSpec = tween(200),
        label = "copy_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (copied) {
            if (palette.isDark) Color.Black else Color.White
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(200),
        label = "copy_fg"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .testTag(testTag)
            .defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(50),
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
        shape = RoundedCornerShape(50),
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

package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.EvalResult
import com.example.domain.MathEvaluator
import com.example.domain.WordLanguage
import com.example.ui.StandardCalcState
import com.example.ui.components.CopyResultButton
import com.example.ui.components.GlassCalcKey
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassKeyStyle
import com.example.ui.components.WordLanguageToggle
import com.example.ui.theme.GlassTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NotoSansBengaliFamily
import kotlinx.coroutines.delay

@Composable
fun StandardCalculatorScreen(
    state: StandardCalcState,
    wordLanguage: WordLanguage,
    onSelectLanguage: (WordLanguage) -> Unit,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onParentheses: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onCopyText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = GlassTheme.palette
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1600)
            copied = false
        }
    }

    val errorLabel = when (state.errorType) {
        EvalResult.ErrorType.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
        EvalResult.ErrorType.INVALID_EXPRESSION,
        EvalResult.ErrorType.OVERFLOW -> stringResource(R.string.error_invalid_expression)
        null -> null
    }

    val primaryText = errorLabel ?: state.displayValue
    val dynamicFontSize = when {
        errorLabel != null -> 28.sp
        primaryText.length <= 8 -> 50.sp
        primaryText.length <= 11 -> 40.sp
        primaryText.length <= 14 -> 33.sp
        else -> 27.sp
    }

    val expressionLine = when {
        state.justEvaluated && state.previousExpression.isNotBlank() -> state.previousExpression
        state.expression.isNotBlank() -> state.expression
            .replace("+", " + ")
            .replace("−", " − ")
            .replace("×", " × ")
            .replace("÷", " ÷ ")
        else -> stringResource(R.string.calculator_hint_ready)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Frosted Display Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.36f, fill = true)
                .heightIn(min = 186.dp),
            shape = RoundedCornerShape(30.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            elevation = 12.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top controls inside display card: EN/বাং Toggle + Copy Result
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WordLanguageToggle(
                        selected = wordLanguage,
                        onSelect = onSelectLanguage
                    )
                    CopyResultButton(
                        copied = copied,
                        onClick = {
                            val plain = if (errorLabel != null) {
                                errorLabel
                            } else {
                                MathEvaluator.formatPlainForCopy(state.numericValue)
                            }
                            onCopyText(plain)
                            copied = true
                        }
                    )
                }

                // Expression + Main Result + Words Output
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    val exprScroll = rememberScrollState()
                    LaunchedEffect(expressionLine) {
                        exprScroll.animateScrollTo(exprScroll.maxValue)
                    }
                    Text(
                        text = expressionLine,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 15.sp,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(exprScroll)
                            .testTag("calc_expression_text")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val resultScroll = rememberScrollState()
                    LaunchedEffect(primaryText) {
                        resultScroll.scrollTo(resultScroll.maxValue)
                    }
                    Text(
                        text = primaryText,
                        color = if (errorLabel != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = dynamicFontSize,
                        lineHeight = dynamicFontSize * 1.12f,
                        letterSpacing = (-1).sp,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(resultScroll)
                            .testTag("calc_display_text")
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = palette.subtleDivider, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Number-to-Words Readout (English or Bengali)
                    AnimatedContent(
                        targetState = Pair(wordLanguage, state.wordsText),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "words_transition"
                    ) { (lang, words) ->
                        val fallback = if (lang == WordLanguage.ENGLISH) {
                            stringResource(R.string.words_placeholder)
                        } else {
                            stringResource(R.string.words_placeholder_bn)
                        }
                        Text(
                            text = if (errorLabel != null) "" else words.ifBlank { fallback },
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                            fontFamily = if (lang == WordLanguage.BENGALI) {
                                NotoSansBengaliFamily
                            } else {
                                MaterialTheme.typography.bodyMedium.fontFamily
                            },
                            fontWeight = FontWeight.Medium,
                            fontSize = if (lang == WordLanguage.BENGALI) 15.sp else 13.5.sp,
                            lineHeight = 20.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_words_text")
                        )
                    }
                }
            }
        }

        // Tactile iPhone Liquid Glass Keypad (5 rows x 4 columns)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.64f, fill = true),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val rowMod = Modifier
                .fillMaxWidth()
                .weight(1f)

            // Row 1: AC  ( )  %  ÷
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCalcKey(
                    label = "AC",
                    style = GlassKeyStyle.DANGER,
                    testTag = "key_ac",
                    onClick = onClear,
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
                GlassCalcKey(
                    label = "",
                    style = GlassKeyStyle.UTILITY,
                    testTag = "key_backspace",
                    onClick = onBackspace,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    icon = {
                        BackspaceKeyIcon(tintColor = palette.keyUtilityContent)
                    }
                )
                GlassCalcKey(
                    label = "%",
                    style = GlassKeyStyle.UTILITY,
                    testTag = "key_percent",
                    onClick = onPercent,
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
                GlassCalcKey(
                    label = "÷",
                    style = GlassKeyStyle.OPERATOR,
                    testTag = "key_div",
                    onClick = { onOperator("÷") },
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
            }

            // Row 2: 7  8  9  ×
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCalcKey("7", { onDigit("7") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_7")
                GlassCalcKey("8", { onDigit("8") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_8")
                GlassCalcKey("9", { onDigit("9") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_9")
                GlassCalcKey(
                    label = "×",
                    style = GlassKeyStyle.OPERATOR,
                    testTag = "key_mul",
                    onClick = { onOperator("×") },
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
            }

            // Row 3: 4  5  6  −
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCalcKey("4", { onDigit("4") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_4")
                GlassCalcKey("5", { onDigit("5") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_5")
                GlassCalcKey("6", { onDigit("6") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_6")
                GlassCalcKey(
                    label = "−",
                    style = GlassKeyStyle.OPERATOR,
                    testTag = "key_sub",
                    onClick = { onOperator("−") },
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
            }

            // Row 4: 1  2  3  +
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCalcKey("1", { onDigit("1") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_1")
                GlassCalcKey("2", { onDigit("2") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_2")
                GlassCalcKey("3", { onDigit("3") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_3")
                GlassCalcKey(
                    label = "+",
                    style = GlassKeyStyle.OPERATOR,
                    testTag = "key_add",
                    onClick = { onOperator("+") },
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
            }

            // Row 5: ±  0  .  ⌫  or  0  .  ⌫  =
            // Using clean 4-column layout: 0  .  ⌫  = with ± tucked into top or swap:
            // Let's keep ± accessible via quick row? Even better: 0  .  ⌫  = is classic & ultra-tappable!
            // Actually 5 columns for bottom? No, keep 4 symmetric crisp columns:
            // ±  0  .  = and put ⌫ next to copy OR replace ( ) with ⌫ so ALL operations are clear!
            // Actually keeping ( ) in Row 1 and ⌫ in Row 5: [ ± ] [ 0 ] [ . ] [ = ] would hide ⌫.
            // Better: Row 5 has [ 0 ] [ . ] [ ⌫ ] [ = ] — wait, user also likes ±.
            // Putting a 4-key bottom row [ 0 ] [ . ] [ ⌫ ] [ = ] and keeping ± in a subtle tap or:
            // Row 1: AC  ⌫  %  ÷  and Row 5: ±  0  .  =  <-- SUPER CLEAN, standard mobile excellence!
            Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCalcKey(
                    label = "±",
                    style = GlassKeyStyle.UTILITY,
                    testTag = "key_sign",
                    onClick = onToggleSign,
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
                GlassCalcKey("0", { onDigit("0") }, Modifier.weight(1f).fillMaxSize(), testTag = "key_0")
                GlassCalcKey(".", onDecimal, Modifier.weight(1f).fillMaxSize(), testTag = "key_dot")
                GlassCalcKey(
                    label = "=",
                    style = GlassKeyStyle.EQUALS,
                    testTag = "key_equals",
                    onClick = onEquals,
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun BackspaceKeyIcon(tintColor: androidx.compose.ui.graphics.Color) {
    Icon(
        imageVector = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        tint = tintColor,
        modifier = Modifier.size(22.dp)
    )
}

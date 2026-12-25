package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.MathEvaluator
import com.example.domain.NumberToWordsConverter
import com.example.domain.WordLanguage
import com.example.ui.DiscountState
import com.example.ui.components.CopyResultButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.WordLanguageToggle
import com.example.ui.theme.GlassTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NotoSansBengaliFamily
import kotlinx.coroutines.delay
import java.math.BigDecimal

private val DISCOUNT_PRESETS = listOf("5", "10", "15", "20", "25", "50", "75")

@Composable
fun DiscountScreen(
    state: DiscountState,
    wordLanguage: WordLanguage,
    onSelectLanguage: (WordLanguage) -> Unit,
    onOriginalPriceChange: (String) -> Unit,
    onDiscountPercentChange: (String) -> Unit,
    onCopyResult: (String) -> Unit,
    onSaveToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = GlassTheme.palette
    val scrollState = rememberScrollState()
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1600)
            copied = false
        }
    }

    val b = state.breakdown
    val finalFormatted = remember(b.finalPrice) { MathEvaluator.formatCurrency(b.finalPrice) }
    val savedFormatted = remember(b.savedAmount) { MathEvaluator.formatCurrency(b.savedAmount) }
    val finalWords = remember(b.finalPrice, wordLanguage) {
        NumberToWordsConverter.convert(b.finalPrice, wordLanguage)
    }
    val pctFloat = remember(b.discountPercent) { (b.discountPercent.toFloat()).coerceIn(0f, 100f) }
    val payFraction = remember(pctFloat) { ((100f - pctFloat) / 100f).coerceIn(0f, 1f) }
    val payBarBrush = remember(palette.keyEqualsStart, palette.keyEqualsEnd) {
        Brush.horizontalGradient(listOf(palette.keyEqualsStart, palette.keyEqualsEnd))
    }
    var sliderDragValue by remember(pctFloat) { mutableStateOf(pctFloat.coerceIn(0f, 95f)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.discount_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.discount_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Hero Result Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(20.dp),
                elevation = 10.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.discount_final_price),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        WordLanguageToggle(
                            selected = wordLanguage,
                            onSelect = onSelectLanguage
                        )
                    }

                    Text(
                        text = finalFormatted,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 42.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("discount_final_price")
                    )

                    Text(
                        text = finalWords,
                        fontFamily = if (wordLanguage == WordLanguage.BENGALI) {
                            NotoSansBengaliFamily
                        } else {
                            MaterialTheme.typography.bodyMedium.fontFamily
                        },
                        fontSize = if (wordLanguage == WordLanguage.BENGALI) 14.5.sp else 13.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Savings pill + proportional bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.savingsContainer)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Savings,
                                contentDescription = null,
                                tint = palette.savingsAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.discount_you_save),
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.savingsAccent
                            )
                        }
                        Text(
                            text = savedFormatted,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = palette.savingsAccent,
                            modifier = Modifier.testTag("discount_saved_amount")
                        )
                    }

                    // Visual savings ratio bar (monochrome liquid glass)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.pillTrack)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(payFraction)
                                .clip(RoundedCornerShape(50))
                                .background(payBarBrush)
                        )
                    }

                    // Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CopyResultButton(
                            copied = copied,
                            testTag = "discount_copy_button",
                            onClick = {
                                onCopyResult("Final: $finalFormatted (Saved: $savedFormatted)")
                                copied = true
                            }
                        )
                        Button(
                            onClick = onSaveToHistory,
                            enabled = b.originalPrice > BigDecimal.ZERO,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .weight(1f)
                                .testTag("discount_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(stringResource(R.string.save_label))
                        }
                    }
                }
            }

            // Input Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = state.originalPriceInput,
                        onValueChange = onOriginalPriceChange,
                        label = { Text(stringResource(R.string.discount_original_price)) },
                        placeholder = { Text(stringResource(R.string.discount_price_placeholder)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 20.sp
                        ),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.inputFill,
                            unfocusedContainerColor = palette.inputFill,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = palette.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("discount_price_input")
                    )

                    OutlinedTextField(
                        value = state.discountPercentInput,
                        onValueChange = onDiscountPercentChange,
                        label = { Text(stringResource(R.string.discount_percentage)) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Percent,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 20.sp
                        ),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.inputFill,
                            unfocusedContainerColor = palette.inputFill,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = palette.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("discount_percent_input")
                    )

                    Slider(
                        value = sliderDragValue,
                        onValueChange = { next ->
                            sliderDragValue = next
                            val nextInt = next.toInt().toString()
                            if (nextInt != state.discountPercentInput) {
                                onDiscountPercentChange(nextInt)
                            }
                        },
                        valueRange = 0f..95f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("discount_slider")
                    )

                    Text(
                        text = stringResource(R.string.discount_presets),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DISCOUNT_PRESETS.forEach { preset ->
                            GlassPresetChip(
                                label = "$preset%",
                                selected = state.discountPercentInput == preset,
                                testTag = "discount_preset_$preset",
                                onClick = { onDiscountPercentChange(preset) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

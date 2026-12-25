package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.MathEvaluator
import com.example.domain.NumberToWordsConverter
import com.example.domain.WordLanguage
import com.example.ui.SplitBillState
import com.example.ui.components.CopyResultButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.WordLanguageToggle
import com.example.ui.theme.GlassTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NotoSansBengaliFamily
import kotlinx.coroutines.delay
import java.math.BigDecimal

private val TIP_PRESETS = listOf("0", "5", "10", "15", "20")

@Composable
fun SplitBillScreen(
    state: SplitBillState,
    wordLanguage: WordLanguage,
    onSelectLanguage: (WordLanguage) -> Unit,
    onTotalBillChange: (String) -> Unit,
    onFriendsCountChange: (Int) -> Unit,
    onTipPercentChange: (String) -> Unit,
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
    val perPersonFormatted = remember(b.perPerson) { MathEvaluator.formatCurrency(b.perPerson) }
    val grandTotalFormatted = remember(b.grandTotal) { MathEvaluator.formatCurrency(b.grandTotal) }
    val tipFormatted = remember(b.tipAmount) { MathEvaluator.formatCurrency(b.tipAmount) }
    val words = remember(b.perPerson, wordLanguage) {
        NumberToWordsConverter.convert(b.perPerson, wordLanguage)
    }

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
                    text = stringResource(R.string.split_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.split_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Result Hero Card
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
                            text = stringResource(R.string.split_each_pays),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        WordLanguageToggle(
                            selected = wordLanguage,
                            onSelect = onSelectLanguage
                        )
                    }

                    Text(
                        text = perPersonFormatted,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 42.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("split_per_person_result")
                    )

                    Text(
                        text = words,
                        fontFamily = if (wordLanguage == WordLanguage.BENGALI) {
                            NotoSansBengaliFamily
                        } else {
                            MaterialTheme.typography.bodyMedium.fontFamily
                        },
                        fontSize = if (wordLanguage == WordLanguage.BENGALI) 14.5.sp else 13.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider(color = palette.subtleDivider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.split_total_with_tip),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = grandTotalFormatted,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.split_tip_amount),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = tipFormatted,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                color = palette.savingsAccent
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CopyResultButton(
                            copied = copied,
                            testTag = "split_copy_button",
                            onClick = {
                                onCopyResult("Total: $grandTotalFormatted | ${b.friendsCount} friends → $perPersonFormatted each")
                                copied = true
                            }
                        )
                        Button(
                            onClick = onSaveToHistory,
                            enabled = b.totalBill > BigDecimal.ZERO,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .weight(1f)
                                .testTag("split_save_button")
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

            // Inputs Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = state.totalBillInput,
                        onValueChange = onTotalBillChange,
                        label = { Text(stringResource(R.string.split_total_bill)) },
                        placeholder = { Text("0") },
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
                            .testTag("split_total_input")
                    )

                    // Friends Stepper with >= 48.dp touch targets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(R.string.split_friends_count),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { onFriendsCountChange(state.friendsCount - 1) },
                                enabled = state.friendsCount > 1,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = palette.pillTrack
                                ),
                                modifier = Modifier.testTag("split_friends_minus")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = stringResource(R.string.cd_decrease_friends)
                                )
                            }

                            Text(
                                text = state.friendsCount.toString(),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .widthIn(min = 38.dp)
                                    .testTag("split_friends_value")
                            )

                            IconButton(
                                onClick = { onFriendsCountChange(state.friendsCount + 1) },
                                enabled = state.friendsCount < 99,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier.testTag("split_friends_plus")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_increase_friends),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Tip % chips
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.split_tip_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TIP_PRESETS.forEach { preset ->
                                GlassPresetChip(
                                    label = "$preset%",
                                    selected = state.tipPercentInput == preset,
                                    testTag = "split_tip_$preset",
                                    onClick = { onTipPercentChange(preset) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.local.BuyQuantity
import com.aistudio.aethelgard.kxrqzp.data.model.BulkPurchaseQuote
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary

data class PendingMaxPurchase(
    val title: String,
    val quote: BulkPurchaseQuote,
    val previewBefore: String,
    val previewAfter: String,
    val powerDelta: Double,
    val onConfirm: () -> Unit
)

@Composable
fun BuyQuantitySelector(
    selected: BuyQuantity,
    onSelect: (BuyQuantity) -> Unit,
    testTagPrefix: String = "buy_qty",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BuyQuantity.entries.forEach { qty ->
            val label = if (qty == BuyQuantity.MAX) {
                stringResource(R.string.buy_qty_max_short)
            } else {
                qty.badgeLabel
            }
            FilterChip(
                selected = selected == qty,
                onClick = { onSelect(qty) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected == qty,
                    borderColor = ObsidianBorder,
                    selectedBorderColor = BrightGold
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = ObsidianCard,
                    labelColor = TextSecondary,
                    selectedContainerColor = BurnishedGold,
                    selectedLabelColor = ObsidianVoid
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("${testTagPrefix}_${qty.name.lowercase()}")
            )
        }
    }
}

@Composable
fun bulkBuyButtonText(
    quote: BulkPurchaseQuote,
    isMaxed: Boolean,
    mode: BuyQuantity
): String = when {
    isMaxed -> stringResource(R.string.common_max)
    mode == BuyQuantity.MAX -> {
        if (quote.levelsToBuy > 0) {
            stringResource(
                R.string.buy_btn_max_fmt,
                quote.levelsToBuy,
                RpgGameCatalog.formatCompactNumber(quote.totalCost)
            )
        } else {
            stringResource(R.string.buy_btn_max_none)
        }
    }
    quote.levelsToBuy > 1 -> stringResource(
        R.string.buy_btn_multi_fmt,
        quote.levelsToBuy,
        RpgGameCatalog.formatCompactNumber(quote.totalCost)
    )
    else -> stringResource(
        R.string.heroes_gold_cost,
        RpgGameCatalog.formatCompactNumber(quote.singleNextCost)
    )
}

@Composable
fun MaxPurchaseConfirmDialog(
    pending: PendingMaxPurchase,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.buy_confirm_max_title),
                color = BrightGold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(
                        R.string.buy_confirm_max_body,
                        pending.quote.levelsToBuy,
                        pending.title,
                        RpgGameCatalog.formatCompactNumber(pending.quote.totalCost)
                    ),
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.buy_confirm_max_preview,
                                pending.previewBefore,
                                pending.previewAfter
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                        if (pending.powerDelta > 0.0) {
                            Text(
                                text = stringResource(
                                    R.string.buy_confirm_max_power,
                                    RpgGameCatalog.formatCompactNumber(pending.powerDelta)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldReady
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            GothicButton(
                onClick = {
                    val action = pending.onConfirm
                    onDismiss()
                    action()
                },
                containerColor = BurnishedGold,
                contentColor = ObsidianVoid,
                modifier = Modifier.testTag("confirm_max_purchase_button")
            ) {
                Text(
                    text = stringResource(R.string.buy_confirm_max_cta, pending.quote.levelsToBuy),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel), color = TextSecondary)
            }
        }
    )
}

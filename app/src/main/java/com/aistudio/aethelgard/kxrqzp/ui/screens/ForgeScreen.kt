package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.annotation.StringRes
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.local.BuyQuantity
import com.aistudio.aethelgard.kxrqzp.data.model.BulkPurchaseQuote
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.WeeklyEventType
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicPanel
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData
import kotlin.math.abs

private enum class InventorySortMode(@StringRes val labelRes: Int) {
    POWER(R.string.forge_sort_power),
    RARITY(R.string.forge_sort_rarity)
}

private data class StatDiff(
    val label: String,
    val deltaText: String,
    val isPositive: Boolean
)

@Composable
private fun computeStatDiffs(candidate: EquipmentItem, current: EquipmentItem?): List<StatDiff> {
    val diffs = mutableListOf<StatDiff>()
    val atkDelta = candidate.atkBonus - (current?.atkBonus ?: 0.0)
    if (abs(atkDelta) >= 0.5) {
        val sign = if (atkDelta > 0) "+" else "-"
        diffs.add(
            StatDiff(
                label = stringResource(R.string.stat_tap),
                deltaText = "$sign${RpgGameCatalog.formatCompactNumber(abs(atkDelta))}",
                isPositive = atkDelta > 0
            )
        )
    }
    val dpsDelta = candidate.dpsMultiplierPct - (current?.dpsMultiplierPct ?: 0.0)
    if (abs(dpsDelta) >= 0.5) {
        val sign = if (dpsDelta > 0) "+" else "-"
        diffs.add(
            StatDiff(
                label = stringResource(R.string.stat_dps),
                deltaText = "$sign${RpgGameCatalog.formatCompactNumber(abs(dpsDelta))}%",
                isPositive = dpsDelta > 0
            )
        )
    }
    val critDelta = candidate.critBonusPct - (current?.critBonusPct ?: 0L)
    if (critDelta != 0L) {
        val sign = if (critDelta > 0) "+" else "-"
        diffs.add(
            StatDiff(
                label = stringResource(R.string.stat_crit),
                deltaText = "$sign${abs(critDelta)}%",
                isPositive = critDelta > 0
            )
        )
    }
    val goldDelta = candidate.goldBonusPct - (current?.goldBonusPct ?: 0L)
    if (goldDelta != 0L) {
        val sign = if (goldDelta > 0) "+" else "-"
        diffs.add(
            StatDiff(
                label = stringResource(R.string.stat_gold),
                deltaText = "$sign${abs(goldDelta)}%",
                isPositive = goldDelta > 0
            )
        )
    }
    return diffs
}

@Composable
fun ForgeScreen(
    data: RpgDashboardData,
    reduceEffects: Boolean,
    reduceFlashes: Boolean = false,
    leftHandedMode: Boolean = false,
    buyQuantity: BuyQuantity = BuyQuantity.X1,
    onSelectBuyQuantity: (BuyQuantity) -> Unit = {},
    onForgeNormal: () -> Unit,
    onForgeMythic: () -> Unit,
    onForgeWithAutoSalvage: (mythic: Boolean) -> Unit,
    onEquipItem: (EquipmentItem) -> Unit,
    onEquipBest: () -> Unit = {},
    onUpgradeItem: (EquipmentItem, BuyQuantity, BulkPurchaseQuote, Long) -> Unit,
    onEmpowerItem: (EquipmentItem) -> Unit = {},
    onSalvageItem: (EquipmentItem) -> Unit,
    onSalvageAllCommon: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = data.profile
    val isMasterForgeEvent = data.activeWeeklyEvent.type == WeeklyEventType.MASTER_FORGE
    val normalCost = RpgGameCatalog.forgeGoldCost(profile.maxStage, data.activeWeeklyEvent.type, profile.talents)
    val normalOdds = remember(isMasterForgeEvent, profile.talents) {
        RpgGameCatalog.forgeRarityProbabilities(mythicForge = false, masterForgeEvent = isMasterForgeEvent, talents = profile.talents)
    }
    val mythicOdds = remember(isMasterForgeEvent, profile.talents) {
        RpgGameCatalog.forgeRarityProbabilities(mythicForge = true, masterForgeEvent = isMasterForgeEvent, talents = profile.talents)
    }
    val mythicGemCost = 30L
    val inventorySize = data.equipment.size
    val isInventoryFull = !RpgGameCatalog.canForgeIntoInventory(inventorySize)
    val equippedBySlot = remember(data.equipment) {
        RpgGameCatalog.effectiveEquippedBySlot(data.equipment)
    }
    val weakestUnequipped = remember(data.equipment) {
        RpgGameCatalog.weakestUnequippedItem(data.equipment)
    }
    val commonUnequipped = remember(data.equipment) {
        RpgGameCatalog.commonUnequippedItems(data.equipment)
    }
    val commonSalvageGems = remember(commonUnequipped) {
        RpgGameCatalog.totalSalvageGems(commonUnequipped)
    }

    var sortMode by remember { mutableStateOf(InventorySortMode.POWER) }
    var filterSlot by remember { mutableStateOf<EquipSlot?>(null) }
    var filterRarity by remember { mutableStateOf<Rarity?>(null) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var pendingMaxConfirm by remember { mutableStateOf<PendingMaxPurchase?>(null) }

    val equipBestPlan = remember(data.equipment) {
        RpgGameCatalog.computeEquipBestPlan(data.equipment)
    }

    val filteredEquipment = remember(data.equipment, filterSlot, filterRarity) {
        data.equipment.filter { item ->
            (filterSlot == null || EquipSlot.fromRaw(item.slot) == filterSlot) &&
                (filterRarity == null || Rarity.fromRaw(item.rarity) == filterRarity)
        }
    }

    val sortedEquipment = remember(filteredEquipment, sortMode) {
        when (sortMode) {
            InventorySortMode.POWER -> filteredEquipment.sortedWith(
                compareByDescending<EquipmentItem> { it.equipped }
                    .thenByDescending { RpgGameCatalog.equipmentPowerScore(it) }
                    .thenByDescending { Rarity.fromRaw(it.rarity).ordinal }
                    .thenByDescending { it.upgradeLevel }
            )
            InventorySortMode.RARITY -> filteredEquipment.sortedWith(
                compareByDescending<EquipmentItem> { it.equipped }
                    .thenByDescending { Rarity.fromRaw(it.rarity).ordinal }
                    .thenByDescending { RpgGameCatalog.equipmentPowerScore(it) }
                    .thenByDescending { it.upgradeLevel }
            )
        }
    }

    val selectedCompareItem = remember(data.equipment, sortedEquipment, selectedItemId) {
        data.equipment.firstOrNull { it.id == selectedItemId }
            ?: sortedEquipment.firstOrNull { !it.equipped }
            ?: sortedEquipment.firstOrNull()
            ?: data.equipment.firstOrNull()
    }

    // Pure UI state to display the tiered ForgeRevealOverlay for newly forged items
    var awaitingForgeReveal by remember { mutableStateOf(false) }
    var knownItemKeys by remember { mutableStateOf(data.equipment.map { it.id.ifBlank { it.name + it.atkBonus } }.toSet()) }
    var revealedItem by remember { mutableStateOf<EquipmentItem?>(null) }

    // Dialog states
    var pendingAutoSalvageMythic by remember { mutableStateOf<Boolean?>(null) }
    var showBulkCommonConfirm by remember { mutableStateOf(false) }
    var bulkSalvageSummary by remember { mutableStateOf<Pair<Int, Long>?>(null) }
    var pendingEquipCandidate by remember { mutableStateOf<EquipmentItem?>(null) }

    pendingMaxConfirm?.let { pending ->
        MaxPurchaseConfirmDialog(
            pending = pending,
            onDismiss = { pendingMaxConfirm = null }
        )
    }

    LaunchedEffect(data.equipment) {
        val currentKeys = data.equipment.map { it.id.ifBlank { it.name + it.atkBonus } }.toSet()
        if (awaitingForgeReveal) {
            val newest = data.equipment.firstOrNull { (it.id.ifBlank { it.name + it.atkBonus }) !in knownItemKeys }
            if (newest != null) {
                revealedItem = newest
                awaitingForgeReveal = false
            }
        }
        knownItemKeys = currentKeys
    }

    // Full inventory auto-salvage confirmation dialog
    pendingAutoSalvageMythic?.let { isMythic ->
        val weak = weakestUnequipped
        val weakGems = weak?.let { Rarity.fromRaw(it.rarity).gemSalvage } ?: 0L
        AlertDialog(
            onDismissRequest = { pendingAutoSalvageMythic = null },
            containerColor = ObsidianCard,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = BrightGold)
                    Text(stringResource(R.string.forge_inv_full_title, inventorySize, RpgGameCatalog.MAX_INVENTORY_SIZE), color = BrightGold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (weak != null) {
                        val weakRarity = Rarity.fromRaw(weak.rarity)
                        val weakSlot = EquipSlot.fromRaw(weak.slot)
                        Text(
                            stringResource(R.string.forge_inv_full_auto_desc),
                            color = TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, GothicArtwork.rarityColor(weakRarity)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "${weak.name} (Lv.${weak.upgradeLevel}/${weakRarity.maxUpgradeLevel})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GothicArtwork.rarityColor(weakRarity)
                                )
                                Text(
                                    "${stringResource(weakRarity.nameRes)} • ${stringResource(weakSlot.nameRes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    stringResource(R.string.forge_salvage_value, weakGems),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ArcaneCyan
                                )
                            }
                        }
                    } else {
                        Text(
                            stringResource(R.string.forge_inv_full_manual_desc),
                            color = TextPrimary
                        )
                    }
                }
            },
            confirmButton = {
                if (weak != null) {
                    GothicButton(
                        onClick = {
                            pendingAutoSalvageMythic = null
                            awaitingForgeReveal = true
                            onForgeWithAutoSalvage(isMythic)
                        },
                        containerColor = if (isMythic) AmethystEpic else BurnishedGold,
                        contentColor = if (isMythic) TextPrimary else ObsidianVoid,
                        modifier = Modifier.testTag("confirm_auto_salvage_forge_button")
                    ) {
                        Text(stringResource(R.string.forge_salvage_and_forge), style = MaterialTheme.typography.labelLarge)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAutoSalvageMythic = null }) {
                    Text(stringResource(R.string.common_cancel), color = TextSecondary)
                }
            }
        )
    }

    // Bulk salvage common items confirmation dialog
    if (showBulkCommonConfirm) {
        AlertDialog(
            onDismissRequest = { showBulkCommonConfirm = false },
            containerColor = ObsidianCard,
            title = { Text(stringResource(R.string.forge_bulk_title), color = BrightGold) },
            text = {
                Text(
                    stringResource(R.string.forge_bulk_desc, commonUnequipped.size, commonSalvageGems),
                    color = TextPrimary
                )
            },
            confirmButton = {
                GothicButton(
                    onClick = {
                        val count = commonUnequipped.size
                        val gems = commonSalvageGems
                        showBulkCommonConfirm = false
                        if (count > 0) {
                            onSalvageAllCommon()
                            bulkSalvageSummary = count to gems
                        }
                    },
                    containerColor = CrimsonBoss,
                    contentColor = TextPrimary,
                    modifier = Modifier.testTag("confirm_salvage_common_button")
                ) {
                    Text(stringResource(R.string.forge_bulk_confirm), style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkCommonConfirm = false }) {
                    Text(stringResource(R.string.common_cancel), color = TextSecondary)
                }
            }
        )
    }

    // Bulk salvage result summary dialog
    bulkSalvageSummary?.let { (count, gems) ->
        AlertDialog(
            onDismissRequest = { bulkSalvageSummary = null },
            containerColor = ObsidianCard,
            title = { Text(stringResource(R.string.forge_bulk_done_title), color = EmeraldReady) },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(GothicIcons.AstralGem, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(22.dp))
                    Text(
                        stringResource(R.string.forge_bulk_done_desc, count, gems),
                        color = TextPrimary
                    )
                }
            },
            confirmButton = {
                GothicButton(
                    onClick = { bulkSalvageSummary = null },
                    containerColor = BurnishedGold,
                    contentColor = ObsidianVoid,
                    modifier = Modifier.testTag("dismiss_salvage_summary_button")
                ) {
                    Text(stringResource(R.string.common_great), style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    // Equip comparison dialog when replacing an already equipped relic in the same slot
    pendingEquipCandidate?.let { candidate ->
        val slot = EquipSlot.fromRaw(candidate.slot)
        val currentlyEquipped = equippedBySlot[slot]
        val diffs = computeStatDiffs(candidate, currentlyEquipped)
        val candRarity = Rarity.fromRaw(candidate.rarity)

        AlertDialog(
            onDismissRequest = { pendingEquipCandidate = null },
            containerColor = ObsidianCard,
            title = { Text(stringResource(R.string.forge_compare_title, stringResource(slot.nameRes)), color = BrightGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (currentlyEquipped != null) {
                        val oldRarity = Rarity.fromRaw(currentlyEquipped.rarity)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    stringResource(R.string.forge_compare_current, currentlyEquipped.name, currentlyEquipped.upgradeLevel) + " / ${oldRarity.maxUpgradeLevel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GothicArtwork.rarityColor(oldRarity)
                                )
                                Text(formatItemStatsLine(currentlyEquipped), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.2.dp, GothicArtwork.rarityColor(candRarity)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                stringResource(R.string.forge_compare_new, candidate.name, candidate.upgradeLevel) + " / ${candRarity.maxUpgradeLevel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GothicArtwork.rarityColor(candRarity)
                            )
                            Text(formatItemStatsLine(candidate), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                    if (diffs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(stringResource(R.string.forge_compare_delta_header), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            diffs.forEach { diff ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(diff.label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text(
                                        diff.deltaText,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (diff.isPositive) EmeraldReady else CrimsonBoss
                                    )
                                }
                            }
                        }
                    } else {
                        Text(stringResource(R.string.forge_compare_identical), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            },
            confirmButton = {
                GothicButton(
                    onClick = {
                        pendingEquipCandidate = null
                        onEquipItem(candidate)
                    },
                    containerColor = EmeraldReady,
                    contentColor = ObsidianVoid,
                    modifier = Modifier.testTag("confirm_equip_comparison_button")
                ) {
                    Text(stringResource(R.string.forge_equip_button), style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingEquipCandidate = null }) {
                    Text(stringResource(R.string.common_cancel), color = TextSecondary)
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Forge Summon Altar
            item {
                GothicPanel(
                    accentColor = if (isInventoryFull) CrimsonBoss else BurnishedGold,
                    backgroundColor = ObsidianCard,
                    cornerRadius = 20.dp,
                    borderWidth = 1.5.dp,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(BurnishedGold.copy(alpha = 0.12f), ObsidianCard)
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianVoid,
                                border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.8f)),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = GothicArtwork.equipSlotDrawable(EquipSlot.WEAPON)),
                                    contentDescription = stringResource(R.string.cd_forged_relic),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.forge_anvil_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BurnishedGold
                                )
                                Text(
                                    text = stringResource(R.string.forge_anvil_desc, profile.maxStage),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                if (isMasterForgeEvent) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ArcaneCyan.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, ArcaneCyan),
                                        modifier = Modifier.testTag("forge_event_discount_badge")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.forge_event_discount_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArcaneCyan,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isInventoryFull) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CrimsonBoss.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, CrimsonBoss),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("inventory_full_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (weakestUnequipped != null) {
                                            stringResource(R.string.forge_inv_full_banner_auto, inventorySize, RpgGameCatalog.MAX_INVENTORY_SIZE)
                                        } else {
                                            stringResource(R.string.forge_inv_full_banner_manual, inventorySize, RpgGameCatalog.MAX_INVENTORY_SIZE)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val canAffordNormal = profile.gold >= normalCost
                            val normalForgeBtn: @Composable (Modifier) -> Unit = { btnMod ->
                                GothicButton(
                                    onClick = {
                                        if (isInventoryFull) {
                                            pendingAutoSalvageMythic = false
                                        } else {
                                            awaitingForgeReveal = true
                                            onForgeNormal()
                                        }
                                    },
                                    enabled = canAffordNormal,
                                    containerColor = BurnishedGold,
                                    contentColor = ObsidianVoid,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = btnMod
                                        .heightIn(min = 56.dp)
                                        .testTag("forge_standard_button")
                                ) {
                                    Icon(GothicIcons.RunicAnvil, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Column {
                                        Text(stringResource(R.string.forge_normal_title), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(
                                            stringResource(R.string.heroes_gold_cost, RpgGameCatalog.formatCompactNumber(normalCost)),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }

                            val weakestGems = weakestUnequipped?.let { Rarity.fromRaw(it.rarity).gemSalvage } ?: 0L
                            val canAffordMythic = profile.gems + (if (isInventoryFull) weakestGems else 0L) >= mythicGemCost
                            val mythicForgeBtn: @Composable (Modifier) -> Unit = { btnMod ->
                                GothicButton(
                                    onClick = {
                                        if (isInventoryFull) {
                                            pendingAutoSalvageMythic = true
                                        } else {
                                            awaitingForgeReveal = true
                                            onForgeMythic()
                                        }
                                    },
                                    enabled = canAffordMythic,
                                    containerColor = AmethystEpic,
                                    contentColor = TextPrimary,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = btnMod
                                        .heightIn(min = 56.dp)
                                        .testTag("forge_mythic_button")
                                ) {
                                    Icon(GothicIcons.AstralGem, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Column {
                                        Text(stringResource(R.string.forge_mythic_title), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(stringResource(R.string.forge_gems_cost, mythicGemCost), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }

                            if (leftHandedMode) {
                                mythicForgeBtn(Modifier.weight(1f))
                                normalForgeBtn(Modifier.weight(1f))
                            } else {
                                normalForgeBtn(Modifier.weight(1f))
                                mythicForgeBtn(Modifier.weight(1f))
                            }
                        }

                        // Declared Forge Odds Card
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forge_odds_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.forge_odds_header),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ArcaneCyan
                                )
                                Text(
                                    text = stringResource(
                                        R.string.forge_odds_standard_fmt,
                                        normalOdds[Rarity.COMMON] ?: 0,
                                        normalOdds[Rarity.RARE] ?: 0,
                                        normalOdds[Rarity.EPIC] ?: 0,
                                        normalOdds[Rarity.LEGENDARY] ?: 0
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = stringResource(
                                        R.string.forge_odds_mythic_fmt,
                                        mythicOdds[Rarity.RARE] ?: 0,
                                        mythicOdds[Rarity.EPIC] ?: 0,
                                        mythicOdds[Rarity.LEGENDARY] ?: 0
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmethystEpic
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                ForgeSetAndAffixOddsPanel()
                            }
                        }
                    }
                }
            }

            // 4 Equipped Slots Summary
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActiveSetsSummaryPanel(activeSets = data.stats.setAndAffixBonuses.activeSets)
                    Text(
                        text = stringResource(R.string.forge_active_equip_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EquipSlot.entries.forEach { slot ->
                            val item = equippedBySlot[slot]
                            val rarity = item?.let { Rarity.fromRaw(it.rarity) }
                            val rarityAccent = if (rarity != null) GothicArtwork.rarityColor(rarity) else ObsidianBorder
                            GothicPanel(
                                accentColor = rarityAccent,
                                backgroundColor = ObsidianCard,
                                cornerRadius = 14.dp,
                                borderWidth = if (rarity == Rarity.LEGENDARY) 1.8.dp else 1.1.dp,
                                showFiligree = rarity == Rarity.LEGENDARY || rarity == Rarity.EPIC,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("equipped_slot_${slot.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val slotLabel = stringResource(slot.nameRes)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ObsidianVoid,
                                        border = BorderStroke(1.dp, rarityAccent.copy(alpha = 0.7f)),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = GothicArtwork.equipSlotDrawable(slot)),
                                            contentDescription = slotLabel,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .alpha(if (item != null) 1f else 0.35f)
                                        )
                                    }
                                    Text(
                                        text = slotLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = item?.name ?: stringResource(R.string.common_empty),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (item != null) rarityAccent else TextSecondary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (item != null) {
                                        Text(
                                            text = stringResource(R.string.forge_level_cap_fmt, item.upgradeLevel, rarity?.maxUpgradeLevel ?: Rarity.COMMON.maxUpgradeLevel),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BurnishedGold
                                        )
                                        Text(
                                            text = primaryBonusShort(item, slot),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldReady,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Inventory Header with Counter, Sort Chips & Bulk Common Salvage
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.forge_inventory_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = ArcaneCyan
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isInventoryFull) CrimsonBoss.copy(alpha = 0.22f) else ObsidianCard,
                            border = BorderStroke(1.2.dp, if (isInventoryFull) CrimsonBoss else ArcaneCyan.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("inventory_capacity_badge")
                        ) {
                            Text(
                                text = "$inventorySize / ${RpgGameCatalog.MAX_INVENTORY_SIZE}" + if (isInventoryFull) stringResource(R.string.forge_inventory_full_tag) else "",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isInventoryFull) CrimsonBoss else BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.buy_qty_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        BuyQuantitySelector(
                            selected = buyQuantity,
                            onSelect = onSelectBuyQuantity,
                            testTagPrefix = "forge_buy_qty"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InventorySortMode.entries.forEach { mode ->
                            FilterChip(
                                selected = sortMode == mode,
                                onClick = { sortMode = mode },
                                label = {
                                    Text(
                                        stringResource(R.string.forge_sort_prefix, stringResource(mode.labelRes)),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = sortMode == mode,
                                    borderColor = ObsidianBorder,
                                    selectedBorderColor = BurnishedGold
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianCard,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = BurnishedGold,
                                    selectedLabelColor = ObsidianVoid
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sort_inventory_${mode.name.lowercase()}")
                            )
                        }
                    }

                    // Slot filters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = filterSlot == null,
                            onClick = { filterSlot = null },
                            label = { Text(stringResource(R.string.forge_filter_all), style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = ArcaneCyan,
                                selectedLabelColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("filter_slot_all")
                        )
                        EquipSlot.entries.forEach { slot ->
                            FilterChip(
                                selected = filterSlot == slot,
                                onClick = { filterSlot = if (filterSlot == slot) null else slot },
                                label = { Text(stringResource(slot.nameRes), style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianCard,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = ArcaneCyan,
                                    selectedLabelColor = ObsidianVoid
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("filter_slot_${slot.name.lowercase()}")
                            )
                        }
                    }

                    // Rarity filters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = filterRarity == null,
                            onClick = { filterRarity = null },
                            label = { Text(stringResource(R.string.forge_filter_all), style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = BrightGold,
                                selectedLabelColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("filter_rarity_all")
                        )
                        Rarity.entries.forEach { rarity ->
                            val rColor = GothicArtwork.rarityColor(rarity)
                            FilterChip(
                                selected = filterRarity == rarity,
                                onClick = { filterRarity = if (filterRarity == rarity) null else rarity },
                                label = { Text(stringResource(rarity.nameRes), style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianCard,
                                    labelColor = rColor,
                                    selectedContainerColor = rColor,
                                    selectedLabelColor = ObsidianVoid
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("filter_rarity_${rarity.name.lowercase()}")
                            )
                        }
                    }

                    GothicButton(
                        onClick = onEquipBest,
                        enabled = equipBestPlan.changes.isNotEmpty(),
                        containerColor = EmeraldReady,
                        contentColor = ObsidianVoid,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("equip_best_button")
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.forge_equip_best_btn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { showBulkCommonConfirm = true },
                        enabled = commonUnequipped.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (commonUnequipped.isNotEmpty()) CrimsonBoss.copy(alpha = 0.75f) else ObsidianBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("salvage_all_common_button")
                    ) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            tint = if (commonUnequipped.isNotEmpty()) CrimsonBoss else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (commonUnequipped.isNotEmpty()) {
                                stringResource(R.string.forge_salvage_all_common_btn, commonUnequipped.size, commonSalvageGems)
                            } else {
                                stringResource(R.string.forge_no_common_btn)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (commonUnequipped.isNotEmpty()) TextPrimary else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Persistent Selected Item vs Equipped Comparison Panel
                    selectedCompareItem?.let { sel ->
                        val selSlot = EquipSlot.fromRaw(sel.slot)
                        val selRarity = Rarity.fromRaw(sel.rarity)
                        val eqInSlot = equippedBySlot[selSlot]
                        val selDiffs = if (!sel.equipped && eqInSlot != null) {
                            computeStatDiffs(sel, eqInSlot)
                        } else emptyList()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.2.dp, GothicArtwork.rarityColor(selRarity).copy(alpha = 0.75f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forge_selected_compare_panel")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.forge_selected_compare_title),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ArcaneCyan
                                )
                                Text(
                                    text = "${sel.name} (${stringResource(R.string.forge_level_cap_fmt, sel.upgradeLevel, selRarity.maxUpgradeLevel)}) • ${stringResource(selSlot.nameRes)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GothicArtwork.rarityColor(selRarity),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatItemStatsLine(sel),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                                when {
                                    sel.equipped -> Text(
                                        text = stringResource(R.string.cd_equipped),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldReady
                                    )
                                    eqInSlot == null -> Text(
                                        text = stringResource(R.string.forge_selected_none_equipped),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldReady
                                    )
                                    else -> {
                                        val eqRarity = Rarity.fromRaw(eqInSlot.rarity)
                                        Text(
                                            text = stringResource(R.string.forge_compare_current, eqInSlot.name, eqInSlot.upgradeLevel) + " / ${eqRarity.maxUpgradeLevel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (selDiffs.isNotEmpty()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                selDiffs.forEach { diff ->
                                                    val diffColor = if (diff.isPositive) EmeraldReady else CrimsonBoss
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = diffColor.copy(alpha = 0.15f),
                                                        border = BorderStroke(0.8.dp, diffColor.copy(alpha = 0.6f))
                                                    ) {
                                                        Text(
                                                            text = "${diff.deltaText} ${diff.label}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = diffColor,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (sortedEquipment.isEmpty()) {
                item {
                    GothicPanel(
                        accentColor = ObsidianBorder,
                        showFiligree = false,
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = GothicIcons.RunicAnvil,
                                contentDescription = null,
                                tint = BurnishedGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = stringResource(R.string.forge_empty_inventory),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(sortedEquipment, key = { it.id.ifBlank { it.name + it.atkBonus } }) { item ->
                    val rarity = Rarity.fromRaw(item.rarity)
                    val slot = EquipSlot.fromRaw(item.slot)
                    val rarityLabel = stringResource(rarity.nameRes)
                    val slotLabel = stringResource(slot.nameRes)
                    val accent = GothicArtwork.rarityColor(rarity)
                    val isSelected = selectedCompareItem?.id == item.id
                    val currentlyEquippedInSlot = equippedBySlot[slot]
                    val statDiffs = if (!item.equipped) {
                        computeStatDiffs(item, currentlyEquippedInSlot)
                    } else emptyList()

                    GothicPanel(
                        accentColor = if (isSelected) ArcaneCyan else accent,
                        backgroundColor = ObsidianCard,
                        cornerRadius = 16.dp,
                        borderWidth = if (isSelected || rarity == Rarity.LEGENDARY || item.equipped) 1.8.dp else 1.1.dp,
                        showFiligree = rarity == Rarity.LEGENDARY || rarity == Rarity.EPIC,
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxWidth()
                            .clickable { selectedItemId = item.id }
                            .testTag("inventory_item_card_${item.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianVoid,
                                    border = BorderStroke(1.6.dp, accent),
                                    shadowElevation = if (rarity == Rarity.LEGENDARY) 10.dp else 5.dp,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = GothicArtwork.equipSlotDrawable(slot)),
                                        contentDescription = "${item.name} ($slotLabel)",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = accent.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "$rarityLabel • $slotLabel",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (item.equipped) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = stringResource(R.string.cd_equipped),
                                                tint = EmeraldReady,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${item.name} (${stringResource(R.string.forge_level_cap_fmt, item.upgradeLevel, rarity.maxUpgradeLevel)})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (rarity == Rarity.LEGENDARY) accent else TextPrimary
                                    )
                                }
                            }

                            Text(
                                text = formatItemStatsLine(item),
                                style = MaterialTheme.typography.labelMedium,
                                color = BurnishedGold
                            )
                            ItemSetAffixBadges(item = item)

                            val isItemMaxLevel = RpgGameCatalog.isItemAtMaxLevel(item)
                            val upgradeQuote = RpgGameCatalog.quoteEquipmentUpgrade(item, profile.gold, buyQuantity.fixedLevels)
                            val previewLevels = if (upgradeQuote.levelsToBuy > 0) upgradeQuote.levelsToBuy else 1
                            val upgradedTarget = RpgGameCatalog.applyEquipmentMultiUpgrade(item, previewLevels)
                            val upgradePreview = RpgGameCatalog.previewEquipmentMultiUpgrade(
                                profile = profile,
                                equipment = data.equipment,
                                item = item,
                                levelsToAdd = previewLevels,
                                weeklyEvent = data.activeWeeklyEvent.type
                            )
                            val empowerCost = RpgGameCatalog.empowerGemCost(item)
                            if (!isItemMaxLevel) {
                                val deltaAtk = (upgradedTarget.atkBonus - item.atkBonus).coerceAtLeast(0.0)
                                val deltaDps = (upgradedTarget.dpsMultiplierPct - item.dpsMultiplierPct).coerceAtLeast(0.0)
                                Text(
                                    text = stringResource(
                                        R.string.forge_upgrade_preview_fmt,
                                        item.upgradeLevel,
                                        rarity.maxUpgradeLevel,
                                        upgradedTarget.upgradeLevel,
                                        RpgGameCatalog.formatCompactNumber(deltaAtk),
                                        RpgGameCatalog.formatCompactNumber(deltaDps),
                                        RpgGameCatalog.formatCompactNumber(upgradePreview.netPowerDelta)
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldReady
                                )
                            }

                            if (!item.equipped && statDiffs.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (currentlyEquippedInSlot == null) {
                                            stringResource(R.string.forge_free_slot)
                                        } else {
                                            stringResource(R.string.forge_vs_slot, slotLabel)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    statDiffs.forEach { diff ->
                                        val diffColor = if (diff.isPositive) EmeraldReady else CrimsonBoss
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = diffColor.copy(alpha = 0.15f),
                                            border = BorderStroke(0.8.dp, diffColor.copy(alpha = 0.6f))
                                        ) {
                                            Text(
                                                text = "${diff.deltaText} ${diff.label}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = diffColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val equipBtn: @Composable (Modifier) -> Unit = { m ->
                                    GothicButton(
                                        onClick = {
                                            if (currentlyEquippedInSlot != null) {
                                                pendingEquipCandidate = item
                                            } else {
                                                onEquipItem(item)
                                            }
                                        },
                                        containerColor = EmeraldReady,
                                        contentColor = ObsidianVoid,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = m.testTag("equip_item_${item.id}")
                                    ) {
                                        Text(stringResource(R.string.forge_equip_button), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }
                                val upgradeBtn: @Composable (Modifier) -> Unit = { m ->
                                    val canUpgradeNow = upgradeQuote.canAfford && !isItemMaxLevel
                                    OutlinedButton(
                                        onClick = {
                                            if (upgradeQuote.isExpensive) {
                                                pendingMaxConfirm = PendingMaxPurchase(
                                                    title = item.name,
                                                    quote = upgradeQuote,
                                                    previewBefore = "Lv.${item.upgradeLevel}/${rarity.maxUpgradeLevel}",
                                                    previewAfter = "Lv.${upgradedTarget.upgradeLevel}/${rarity.maxUpgradeLevel}",
                                                    powerDelta = upgradePreview.netPowerDelta,
                                                    onConfirm = { onUpgradeItem(item, buyQuantity, upgradeQuote, item.upgradeLevel) }
                                                )
                                            } else {
                                                onUpgradeItem(item, buyQuantity, upgradeQuote, item.upgradeLevel)
                                            }
                                        },
                                        enabled = canUpgradeNow,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = if (canUpgradeNow) 0.7f else 0.3f)),
                                        modifier = m
                                            .heightIn(min = 48.dp)
                                            .testTag("upgrade_item_${item.id}")
                                    ) {
                                        Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp), tint = BurnishedGold)
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text(
                                            text = bulkBuyButtonText(upgradeQuote, isItemMaxLevel, buyQuantity),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BurnishedGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                val salvageBtn: @Composable () -> Unit = {
                                    OutlinedButton(
                                        onClick = { onSalvageItem(item) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CrimsonBoss.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("salvage_item_${item.id}")
                                    ) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = stringResource(R.string.forge_salvage_cd, rarity.gemSalvage),
                                            tint = CrimsonBoss,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text(
                                            "+${rarity.gemSalvage}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ArcaneCyan
                                        )
                                    }
                                }

                                if (leftHandedMode) {
                                    if (!item.equipped) equipBtn(Modifier.weight(1f))
                                    upgradeBtn(Modifier.weight(1f))
                                    if (!item.equipped) salvageBtn()
                                } else {
                                    if (!item.equipped) salvageBtn()
                                    upgradeBtn(Modifier.weight(1f))
                                    if (!item.equipped) equipBtn(Modifier.weight(1f))
                                }
                            }

                            // Dynamic Gem Empower row (+1 Lv)
                            OutlinedButton(
                                onClick = { onEmpowerItem(item) },
                                enabled = profile.gems >= empowerCost && !isItemMaxLevel,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (profile.gems >= empowerCost && !isItemMaxLevel) ArcaneCyan else ObsidianBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("empower_item_${item.id}")
                            ) {
                                Icon(
                                    GothicIcons.AstralGem,
                                    contentDescription = null,
                                    tint = ArcaneCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = if (isItemMaxLevel) {
                                        stringResource(R.string.common_max)
                                    } else {
                                        stringResource(R.string.forge_empower_btn_fmt, empowerCost)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (profile.gems >= empowerCost && !isItemMaxLevel) ArcaneCyan else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tiered Forge Reveal Animation Overlay
        revealedItem?.let { forged ->
            ForgeRevealOverlay(
                item = forged,
                reduceEffects = reduceEffects,
                reduceFlashes = reduceFlashes,
                onDismiss = { revealedItem = null }
            )
        }
    }
}

@Composable
private fun formatItemStatsLine(item: EquipmentItem): String {
    val tapLabel = stringResource(R.string.stat_tap)
    val dpsLabel = stringResource(R.string.stat_dps)
    val critLabel = stringResource(R.string.stat_crit)
    val goldLabel = stringResource(R.string.stat_gold)
    return buildList {
        if (item.atkBonus > 0.0) add("+${RpgGameCatalog.formatCompactNumber(item.atkBonus)} $tapLabel")
        if (item.dpsMultiplierPct > 0.0) add("+${RpgGameCatalog.formatCompactNumber(item.dpsMultiplierPct)}% $dpsLabel")
        if (item.critBonusPct > 0L) add("+${item.critBonusPct}% $critLabel")
        if (item.goldBonusPct > 0L) add("+${item.goldBonusPct}% $goldLabel")
    }.joinToString("  •  ")
}

@Composable
private fun primaryBonusShort(item: EquipmentItem, slot: EquipSlot): String = when (slot) {
    EquipSlot.WEAPON, EquipSlot.RING -> "+${RpgGameCatalog.formatCompactNumber(item.atkBonus)} ${stringResource(R.string.stat_atk)}"
    EquipSlot.ARMOR, EquipSlot.AMULET -> "+${RpgGameCatalog.formatCompactNumber(item.dpsMultiplierPct)}% ${stringResource(R.string.stat_dps)}"
}

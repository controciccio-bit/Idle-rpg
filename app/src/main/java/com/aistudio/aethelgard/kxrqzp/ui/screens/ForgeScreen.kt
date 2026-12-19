package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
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

private enum class InventorySortMode(val label: String) {
    POWER("Potenza"),
    RARITY("Rarità")
}

private data class StatDiff(
    val label: String,
    val deltaText: String,
    val isPositive: Boolean
)

private fun computeStatDiffs(candidate: EquipmentItem, current: EquipmentItem?): List<StatDiff> {
    val diffs = mutableListOf<StatDiff>()
    val atkDelta = candidate.atkBonus - (current?.atkBonus ?: 0.0)
    if (abs(atkDelta) >= 0.5) {
        val sign = if (atkDelta > 0) "+" else "-"
        diffs.add(
            StatDiff(
                label = "Tocco",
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
                label = "DPS",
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
                label = "Crit",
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
                label = "Oro",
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
    onForgeNormal: () -> Unit,
    onForgeMythic: () -> Unit,
    onForgeWithAutoSalvage: (mythic: Boolean) -> Unit,
    onEquipItem: (EquipmentItem) -> Unit,
    onUpgradeItem: (EquipmentItem) -> Unit,
    onSalvageItem: (EquipmentItem) -> Unit,
    onSalvageAllCommon: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = data.profile
    val normalCost = RpgGameCatalog.forgeGoldCost(profile.maxStage)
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
    val sortedEquipment = remember(data.equipment, sortMode) {
        when (sortMode) {
            InventorySortMode.POWER -> data.equipment.sortedWith(
                compareByDescending<EquipmentItem> { it.equipped }
                    .thenByDescending { RpgGameCatalog.equipmentPowerScore(it) }
                    .thenByDescending { Rarity.fromRaw(it.rarity).ordinal }
                    .thenByDescending { it.upgradeLevel }
            )
            InventorySortMode.RARITY -> data.equipment.sortedWith(
                compareByDescending<EquipmentItem> { it.equipped }
                    .thenByDescending { Rarity.fromRaw(it.rarity).ordinal }
                    .thenByDescending { RpgGameCatalog.equipmentPowerScore(it) }
                    .thenByDescending { it.upgradeLevel }
            )
        }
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
                    Text("Inventario Pieno ($inventorySize/${RpgGameCatalog.MAX_INVENTORY_SIZE})", color = BrightGold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (weak != null) {
                        val weakRarity = Rarity.fromRaw(weak.rarity)
                        val weakSlot = EquipSlot.fromRaw(weak.slot)
                        Text(
                            "Per forgiare una nuova reliquia puoi riciclare automaticamente l'oggetto non equipaggiato più debole:",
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
                                    "${weak.name} (Lv.${weak.upgradeLevel})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GothicArtwork.rarityColor(weakRarity)
                                )
                                Text(
                                    "${weakRarity.displayName} • ${weakSlot.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    "Valore riciclo: +$weakGems Gemme",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ArcaneCyan
                                )
                            }
                        }
                    } else {
                        Text(
                            "Tutti gli oggetti presenti sono equipaggiati. Libera spazio manualmente.",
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
                        Text("Ricicla e Forgia", style = MaterialTheme.typography.labelLarge)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAutoSalvageMythic = null }) {
                    Text("Annulla", color = TextSecondary)
                }
            }
        )
    }

    // Bulk salvage common items confirmation dialog
    if (showBulkCommonConfirm) {
        AlertDialog(
            onDismissRequest = { showBulkCommonConfirm = false },
            containerColor = ObsidianCard,
            title = { Text("Ricicla Comuni Non Equipaggiati", color = BrightGold) },
            text = {
                Text(
                    "Vuoi riciclare ${commonUnequipped.size} reliquie comuni non equipaggiate? Otterrai +$commonSalvageGems Gemme Astrali. Gli oggetti equipaggiati e quelli di rarità superiore resteranno al sicuro.",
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
                    Text("Conferma Riciclo", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkCommonConfirm = false }) {
                    Text("Annulla", color = TextSecondary)
                }
            }
        )
    }

    // Bulk salvage result summary dialog
    bulkSalvageSummary?.let { (count, gems) ->
        AlertDialog(
            onDismissRequest = { bulkSalvageSummary = null },
            containerColor = ObsidianCard,
            title = { Text("Riciclo Completato", color = EmeraldReady) },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(GothicIcons.AstralGem, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(22.dp))
                    Text(
                        "Riciclati $count oggetti comuni. Hai ottenuto +$gems Gemme Astrali!",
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
                    Text("Ottimo", style = MaterialTheme.typography.labelLarge)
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
            title = { Text("Confronto ${slot.displayName}", color = BrightGold) },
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
                                Text("Attuale: ${currentlyEquipped.name} (Lv.${currentlyEquipped.upgradeLevel})", style = MaterialTheme.typography.labelMedium, color = GothicArtwork.rarityColor(oldRarity))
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
                            Text("Nuovo: ${candidate.name} (Lv.${candidate.upgradeLevel})", style = MaterialTheme.typography.labelMedium, color = GothicArtwork.rarityColor(candRarity))
                            Text(formatItemStatsLine(candidate), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                    if (diffs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Variazione Bonus:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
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
                        Text("Bonus identici all'oggetto attuale.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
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
                    Text("Equipaggia", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingEquipCandidate = null }) {
                    Text("Annulla", color = TextSecondary)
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
                                    contentDescription = "Reliquia forgiata",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Incudine delle Reliquie",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BurnishedGold
                                )
                                Text(
                                    text = "Forgia equipaggiamento scalato sul tuo Stage massimo (${profile.maxStage}). Le reliquie mitiche garantiscono almeno Raro!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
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
                                            "Inventario pieno ($inventorySize/${RpgGameCatalog.MAX_INVENTORY_SIZE}). Forgiando potrai riciclare automaticamente la reliquia più debole."
                                        } else {
                                            "Inventario pieno ($inventorySize/${RpgGameCatalog.MAX_INVENTORY_SIZE}). Libera spazio per forgiare."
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
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("forge_standard_button")
                            ) {
                                Icon(GothicIcons.RunicAnvil, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Column {
                                    Text("Forgia", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${RpgGameCatalog.formatCompactNumber(normalCost)} Oro",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }

                            val weakestGems = weakestUnequipped?.let { Rarity.fromRaw(it.rarity).gemSalvage } ?: 0L
                            val canAffordMythic = profile.gems + (if (isInventoryFull) weakestGems else 0L) >= mythicGemCost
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
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("forge_mythic_button")
                            ) {
                                Icon(GothicIcons.AstralGem, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Column {
                                    Text("Forgia Mitica", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text("$mythicGemCost Gemme", style = MaterialTheme.typography.labelSmall)
                                }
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
                    Text(
                        text = "Equipaggiamento Attivo (1 per slot)",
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
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ObsidianVoid,
                                        border = BorderStroke(1.dp, rarityAccent.copy(alpha = 0.7f)),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = GothicArtwork.equipSlotDrawable(slot)),
                                            contentDescription = slot.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .alpha(if (item != null) 1f else 0.35f)
                                        )
                                    }
                                    Text(
                                        text = slot.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = item?.name ?: "Vuoto",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (item != null) rarityAccent else TextSecondary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (item != null) {
                                        Text(
                                            text = "Lv.${item.upgradeLevel}",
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
                            text = "Inventario",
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
                                text = "$inventorySize / ${RpgGameCatalog.MAX_INVENTORY_SIZE}" + if (isInventoryFull) " PIENO" else "",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isInventoryFull) CrimsonBoss else BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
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
                                label = { Text("Ordina: ${mode.label}", style = MaterialTheme.typography.labelMedium) },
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
                                    .height(48.dp)
                                    .testTag("sort_inventory_${mode.name.lowercase()}")
                            )
                        }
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
                            .height(48.dp)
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
                                "Ricicla tutti i comuni non equipaggiati (${commonUnequipped.size} • +$commonSalvageGems Gemme)"
                            } else {
                                "Nessun comune non equipaggiato"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (commonUnequipped.isNotEmpty()) TextPrimary else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
                                text = "Nessuna reliquia nell'inventario. Usa la Forgia qui sopra!",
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
                    val accent = GothicArtwork.rarityColor(rarity)
                    val upgradeCost = RpgGameCatalog.equipmentUpgradeCost(item)
                    val currentlyEquippedInSlot = equippedBySlot[slot]
                    val statDiffs = if (!item.equipped) {
                        computeStatDiffs(item, currentlyEquippedInSlot)
                    } else emptyList()

                    GothicPanel(
                        accentColor = accent,
                        backgroundColor = ObsidianCard,
                        cornerRadius = 16.dp,
                        borderWidth = if (rarity == Rarity.LEGENDARY || item.equipped) 1.6.dp else 1.1.dp,
                        showFiligree = rarity == Rarity.LEGENDARY || rarity == Rarity.EPIC,
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxWidth()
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
                                        contentDescription = "${item.name} (${slot.displayName})",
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
                                                text = "${rarity.displayName} • ${slot.displayName}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (item.equipped) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Equipaggiato",
                                                tint = EmeraldReady,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${item.name} (Lv.${item.upgradeLevel})",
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

                            if (!item.equipped && statDiffs.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (currentlyEquippedInSlot == null) "Slot libero:" else "vs ${slot.displayName}:",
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
                                if (!item.equipped) {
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
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("equip_item_${item.id}")
                                    ) {
                                        Text("Equipaggia", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }

                                OutlinedButton(
                                    onClick = { onUpgradeItem(item) },
                                    enabled = profile.gold >= upgradeCost && item.upgradeLevel < 999L,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = if (profile.gold >= upgradeCost) 0.7f else 0.3f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("upgrade_item_${item.id}")
                                ) {
                                    Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp), tint = BurnishedGold)
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        text = "${RpgGameCatalog.formatCompactNumber(upgradeCost)} Oro",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BurnishedGold
                                    )
                                }

                                if (!item.equipped) {
                                    OutlinedButton(
                                        onClick = { onSalvageItem(item) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CrimsonBoss.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("salvage_item_${item.id}")
                                    ) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Ricicla in ${rarity.gemSalvage} Gemme",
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
                onDismiss = { revealedItem = null }
            )
        }
    }
}

private fun formatItemStatsLine(item: EquipmentItem): String = buildList {
    if (item.atkBonus > 0.0) add("+${RpgGameCatalog.formatCompactNumber(item.atkBonus)} Tocco")
    if (item.dpsMultiplierPct > 0.0) add("+${RpgGameCatalog.formatCompactNumber(item.dpsMultiplierPct)}% DPS")
    if (item.critBonusPct > 0L) add("+${item.critBonusPct}% Crit")
    if (item.goldBonusPct > 0L) add("+${item.goldBonusPct}% Oro")
}.joinToString("  •  ")

private fun primaryBonusShort(item: EquipmentItem, slot: EquipSlot): String = when (slot) {
    EquipSlot.WEAPON, EquipSlot.RING -> "+${RpgGameCatalog.formatCompactNumber(item.atkBonus)} Atk"
    EquipSlot.ARMOR, EquipSlot.AMULET -> "+${RpgGameCatalog.formatCompactNumber(item.dpsMultiplierPct)}% DPS"
}

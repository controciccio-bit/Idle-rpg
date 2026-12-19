package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.RarityCommon
import com.aistudio.aethelgard.kxrqzp.ui.theme.RarityEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.RarityLegendary
import com.aistudio.aethelgard.kxrqzp.ui.theme.RarityRare
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData

@Composable
fun ForgeScreen(
    data: RpgDashboardData,
    onForgeNormal: () -> Unit,
    onForgeMythic: () -> Unit,
    onEquipItem: (EquipmentItem) -> Unit,
    onUpgradeItem: (EquipmentItem) -> Unit,
    onSalvageItem: (EquipmentItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = data.profile
    val normalCost = RpgGameCatalog.forgeGoldCost(profile.maxStage)
    val mythicGemCost = 30L
    val equippedBySlot = data.equipment.filter { it.equipped }.associateBy { EquipSlot.fromRaw(it.slot) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Forge Summon Altar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(20.dp),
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
                            border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.7f)),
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onForgeNormal,
                            enabled = profile.gold >= normalCost,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurnishedGold,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = ObsidianElevated,
                                disabledContentColor = TextSecondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("forge_standard_button")
                        ) {
                            Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Column {
                                Text("Forgia", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "${RpgGameCatalog.formatCompactNumber(normalCost)} Oro",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        Button(
                            onClick = onForgeMythic,
                            enabled = profile.gems >= mythicGemCost,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmethystEpic,
                                contentColor = TextPrimary,
                                disabledContainerColor = ObsidianElevated,
                                disabledContentColor = TextSecondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("forge_mythic_button")
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Column {
                                Text("Forgia Mitica", style = MaterialTheme.typography.labelLarge)
                                Text("$mythicGemCost Gemme", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Equipped Summary Slots
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Equipaggiamento Attivo",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EquipSlot.entries.forEach { slot ->
                        val item = equippedBySlot[slot]
                        val rarityColor = if (item != null) rarityColor(Rarity.fromRaw(item.rarity)) else ObsidianBorder
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianCard,
                            border = BorderStroke(
                                width = if (item != null) 1.5.dp else 1.dp,
                                color = rarityColor.copy(alpha = if (item != null) 0.85f else 0.55f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ObsidianVoid,
                                    border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.6f)),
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
                                    color = if (item != null) rarityColor else TextSecondary,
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
                                }
                            }
                        }
                    }
                }
            }
        }

        // Inventory Header
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Inventario (${data.equipment.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = ArcaneCyan
                )
            }
        }

        if (data.equipment.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, ObsidianBorder),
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
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = BurnishedGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Nessuna reliquia nell'inventario. Usa la Forgia qui sopra!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(data.equipment, key = { it.id.ifBlank { it.name + it.atkBonus } }) { item ->
                val rarity = Rarity.fromRaw(item.rarity)
                val slot = EquipSlot.fromRaw(item.slot)
                val accent = rarityColor(rarity)
                val upgradeCost = RpgGameCatalog.equipmentUpgradeCost(item)

                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(if (item.equipped) 1.5.dp else 1.dp, accent.copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(16.dp),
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
                                border = BorderStroke(1.5.dp, accent),
                                shadowElevation = 6.dp,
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
                                    color = TextPrimary
                                )
                            }
                        }

                        Text(
                            text = buildList {
                                if (item.atkBonus > 0.0) add("+${RpgGameCatalog.formatCompactNumber(item.atkBonus)} Tocco")
                                if (item.dpsMultiplierPct > 0.0) add("+${RpgGameCatalog.formatCompactNumber(item.dpsMultiplierPct)}% DPS")
                                if (item.critBonusPct > 0L) add("+${item.critBonusPct}% Crit")
                                if (item.goldBonusPct > 0L) add("+${item.goldBonusPct}% Oro")
                            }.joinToString("  •  "),
                            style = MaterialTheme.typography.labelMedium,
                            color = BurnishedGold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!item.equipped) {
                                Button(
                                    onClick = { onEquipItem(item) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldReady,
                                        contentColor = ObsidianVoid
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("equip_item_${item.id}")
                                ) {
                                    Text("Equipaggia", style = MaterialTheme.typography.labelLarge)
                                }
                            }

                            OutlinedButton(
                                onClick = { onUpgradeItem(item) },
                                enabled = profile.gold >= upgradeCost && item.upgradeLevel < 999L,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.6f)),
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
                                    border = BorderStroke(1.dp, CrimsonBoss.copy(alpha = 0.5f)),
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
}

private fun rarityColor(rarity: Rarity): Color = when (rarity) {
    Rarity.COMMON -> RarityCommon
    Rarity.RARE -> RarityRare
    Rarity.EPIC -> RarityEpic
    Rarity.LEGENDARY -> RarityLegendary
}

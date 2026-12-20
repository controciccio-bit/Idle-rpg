package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.*
import com.aistudio.aethelgard.kxrqzp.ui.theme.*

@Composable
fun LoginCalendarDialog(
    profile: PlayerProfile,
    onClaimReward: () -> Unit,
    onDismiss: () -> Unit
) {
    val todayKey = LoginCalendarCatalog.todayDateKey()
    val alreadyClaimed = profile.lastLoginDateKey == todayKey
    val currentDay = ((profile.loginStreakCount - 1L) % 7L).toInt().coerceIn(0, 6) + 1

    Dialog(onDismissRequest = onDismiss) {
        GothicPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.login_calendar_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFD4A037),
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.login_streak_fmt, profile.loginStreakCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 320.dp)
                ) {
                    items(LoginCalendarCatalog.rewards) { reward ->
                        val isToday = reward.dayIndex == currentDay
                        val isClaimed = reward.dayIndex < currentDay || (isToday && alreadyClaimed)
                        val bgCol = if (isToday) Color(0xFF2C2215) else Color(0xFF1E1E24)
                        val borderCol = if (isToday) Color(0xFFD4A037) else Color(0xFF33333D)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgCol, RoundedCornerShape(8.dp))
                                .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.login_day_header_fmt, reward.dayIndex),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isToday) Color(0xFFFFD700) else Color.LightGray,
                                    fontWeight = FontWeight.Bold
                                )
                                val desc = buildString {
                                    if (reward.gems > 0) append("+${reward.gems} Gems ")
                                    if (reward.astralShards > 0) append("+${reward.astralShards.toLong()} Shards ")
                                    if (reward.gold > 0) append("+${RpgGameCatalog.formatCompactNumber(reward.gold)} Gold ")
                                    if (reward.rewardRarity != null) append("(${reward.rewardRarity.displayName})")
                                }
                                Text(text = desc, style = MaterialTheme.typography.bodySmall, color = Color.White)
                            }
                            if (isClaimed) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Claimed", tint = Color(0xFF10B981))
                            } else if (isToday) {
                                GothicButton(
                                    onClick = onClaimReward,
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text(text = stringResource(R.string.login_claim_btn), fontSize = 12.sp)
                                }
                            } else {
                                Text(text = "Locked", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ForgeFusionDialog(
    equipment: List<EquipmentItem>,
    onFuse: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    val eligibleItems = equipment.filter { !it.equipped && it.rarity != Rarity.LEGENDARY.name }

    Dialog(onDismissRequest = onDismiss) {
        GothicPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.forge_fusion_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.forge_fusion_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.heightIn(max = 260.dp)
                ) {
                    items(eligibleItems) { item ->
                        val isSelected = item.id in selectedIds
                        val bgCol = if (isSelected) Color(0xFF1B365D) else Color(0xFF1E1E24)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgCol, RoundedCornerShape(6.dp))
                                .border(1.dp, if (isSelected) Color(0xFF38BDF8) else Color(0xFF33333D), RoundedCornerShape(6.dp))
                                .clickable {
                                    selectedIds = if (isSelected) {
                                        selectedIds - item.id
                                    } else if (selectedIds.size < 3) {
                                        selectedIds + item.id
                                    } else {
                                        selectedIds
                                    }
                                }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = item.name, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "${item.slot} • ${item.rarity} (Lv.${item.upgradeLevel})", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                            }
                            Checkbox(checked = isSelected, onCheckedChange = { checked ->
                                selectedIds = if (checked && selectedIds.size < 3) selectedIds + item.id else selectedIds - item.id
                            })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                GothicButton(
                    onClick = {
                        if (selectedIds.size == 3) {
                            onFuse(selectedIds.toList())
                            onDismiss()
                        }
                    },
                    enabled = selectedIds.size == 3,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(text = stringResource(R.string.forge_fusion_action))
                }
            }
        }
    }
}

@Composable
fun EndlessTowerDialog(
    profile: PlayerProfile,
    onChallengeFloor: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val nextFloor = (profile.endlessTowerFloor + 1L).coerceAtMost(EndlessTowerCatalog.MAX_FLOOR)
    val bossHp = EndlessTowerCatalog.floorBossHp(nextFloor)
    val goldReward = EndlessTowerCatalog.floorGoldReward(nextFloor)
    val gems = EndlessTowerCatalog.floorGemReward(nextFloor)
    val shards = EndlessTowerCatalog.floorShardReward(nextFloor)

    Dialog(onDismissRequest = onDismiss) {
        GothicPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.tower_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFC084FC),
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.tower_highest_fmt, profile.endlessTowerFloor),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF241B2F)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.tower_floor_header_fmt, nextFloor),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFD700),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Boss HP: ${RpgGameCatalog.formatCompactNumber(bossHp)}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(text = "Reward: +$gems Gems, +${shards.toLong()} Shards, +${RpgGameCatalog.formatCompactNumber(goldReward)} Gold", style = MaterialTheme.typography.bodySmall, color = Color(0xFF10B981))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                GothicButton(
                    onClick = {
                        onChallengeFloor(nextFloor)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(text = stringResource(R.string.tower_challenge_btn))
                }
            }
        }
    }
}

@Composable
fun LoreCodexDialog(
    profile: PlayerProfile,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        GothicPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.lore_codex_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFD4A037),
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 340.dp)
                ) {
                    items(LoreCatalog.entries) { lore ->
                        val unlocked = lore.id in profile.unlockedLoreIds
                        val bgCol = if (unlocked) Color(0xFF221F1B) else Color(0xFF161618)
                        val borderCol = if (unlocked) Color(0xFFD4A037) else Color(0xFF2B2B33)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgCol, RoundedCornerShape(8.dp))
                                .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (unlocked) stringResource(lore.titleRes) else "???",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (unlocked) Color(0xFFFFD700) else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!unlocked) {
                                    Text(
                                        text = stringResource(R.string.lore_unlock_req_fmt, lore.unlockStage),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }
                            }
                            if (unlocked) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(lore.bodyRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

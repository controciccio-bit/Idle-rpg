package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettings
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.MissionEngine
import com.aistudio.aethelgard.kxrqzp.data.model.PvpLeague
import com.aistudio.aethelgard.kxrqzp.data.model.PvpOpponent
import com.aistudio.aethelgard.kxrqzp.data.model.PvpRules
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.ui.i18n.LocaleHelper
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.DamageCompanion
import com.aistudio.aethelgard.kxrqzp.ui.theme.DamageCrit
import com.aistudio.aethelgard.kxrqzp.ui.theme.DamageNormal
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicPanel
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicProgressBar
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.ActiveSkill
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.PvpBattleOutcome
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.PvpBattleState
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun PvpArenaScreen(
    data: RpgDashboardData,
    battle: PvpBattleState,
    settings: GameSettings,
    onRefreshOpponents: () -> Unit,
    onStartBattle: (PvpOpponent) -> Unit,
    onTapAttack: () -> Unit,
    onSwipeSlash: (Float) -> Unit,
    onTriggerSkill: (ActiveSkill) -> Unit,
    onForfeit: () -> Unit,
    onDismissOutcome: () -> Unit,
    onClaimSeasonReward: () -> Unit,
    onRequestLinkGoogle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    when {
        battle.isActive && battle.opponent != null -> {
            BackHandler { onForfeit() }
            ActivePvpDuelView(
                data = data,
                battle = battle,
                reduceEffects = settings.reduceEffects,
                reduceFlashes = settings.reduceFlashes,
                onTapAttack = onTapAttack,
                onSwipeSlash = onSwipeSlash,
                onTriggerSkill = onTriggerSkill,
                onForfeit = onForfeit,
                modifier = modifier
            )
        }
        battle.lastOutcome != null -> {
            BackHandler { onDismissOutcome() }
            PvpOutcomeView(
                outcome = battle.lastOutcome,
                onDismiss = onDismissOutcome,
                modifier = modifier
            )
        }
        else -> {
            PvpLobbyView(
                data = data,
                leftHandedMode = settings.leftHandedMode,
                onRefreshOpponents = onRefreshOpponents,
                onStartBattle = onStartBattle,
                onClaimSeasonReward = onClaimSeasonReward,
                onRequestLinkGoogle = onRequestLinkGoogle,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun PvpLobbyView(
    data: RpgDashboardData,
    leftHandedMode: Boolean,
    onRefreshOpponents: () -> Unit,
    onStartBattle: (PvpOpponent) -> Unit,
    onClaimSeasonReward: () -> Unit,
    onRequestLinkGoogle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pvp = data.profile.pvpState
    val league = pvp.league
    val leagueName = stringResource(league.nameRes)
    val leagueColor = Color(league.colorHex)
    val nextLeague = PvpLeague.nextLeague(league)
    val progressToNext = if (nextLeague != null) {
        ((pvp.arenaPoints - league.minPoints).toFloat() / (nextLeague.minPoints - league.minPoints).toFloat()).coerceIn(0f, 1f)
    } else 1f
    val seasonLabel = if (pvp.seasonKey > 0) "${pvp.seasonKey / 100}/${String.format("%02d", pvp.seasonKey % 100)}" else stringResource(R.string.pvp_season_active)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Season Reward Banner if ready
        if (data.pvpSeasonRewardReady) {
            item {
                val (sGold, sGems, sShards) = PvpRules.seasonRewardForPoints(
                    pvp.pendingSeasonRewardPoints,
                    data.profile.maxStage,
                    data.profile.prestigeCount
                )
                val prevLeague = PvpLeague.fromPoints(pvp.pendingSeasonRewardPoints)
                val prevLeagueName = stringResource(prevLeague.nameRes)
                GothicPanel(
                    accentColor = BrightGold,
                    borderWidth = 1.6.dp,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val claimBtn: @Composable () -> Unit = {
                            GothicButton(
                                onClick = onClaimSeasonReward,
                                containerColor = BurnishedGold,
                                contentColor = ObsidianVoid,
                                modifier = Modifier.testTag("claim_pvp_season_button")
                            ) {
                                Text(stringResource(R.string.common_claim), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        if (leftHandedMode) claimBtn() else Icon(GothicIcons.CrownHall, contentDescription = null, tint = BrightGold, modifier = Modifier.size(30.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.pvp_season_reward_title, prevLeagueName),
                                style = MaterialTheme.typography.titleMedium,
                                color = BrightGold
                            )
                            val goldLabel = stringResource(R.string.currency_gold)
                            val gemsLabel = stringResource(R.string.currency_gems)
                            val shardsShort = stringResource(R.string.currency_shards_short)
                            Text(
                                text = "+${RpgGameCatalog.formatCompactNumber(sGold)} $goldLabel • +$sGems $gemsLabel" +
                                    if (sShards > 0.0) " • +${RpgGameCatalog.formatCompactNumber(sShards)} $shardsShort" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (leftHandedMode) Icon(GothicIcons.CrownHall, contentDescription = null, tint = BrightGold, modifier = Modifier.size(30.dp)) else claimBtn()
                    }
                }
            }
        }

        // Guest PvP info banner
        if (data.isGuest) {
            item {
                GothicPanel(
                    accentColor = ArcaneCyan,
                    borderWidth = 1.4.dp,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val linkBtn: @Composable () -> Unit = {
                            GothicButton(
                                onClick = onRequestLinkGoogle,
                                containerColor = ArcaneCyan,
                                contentColor = ObsidianVoid,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pvp_link_google_button")
                            ) {
                                Text(stringResource(R.string.pvp_link_short), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        if (leftHandedMode) linkBtn()
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.pvp_guest_banner_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = ArcaneCyan
                            )
                            Text(
                                text = stringResource(R.string.pvp_guest_banner_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!leftHandedMode) linkBtn()
                    }
                }
            }
        }

        // Player League & Arena Summary Card
        item {
            GothicPanel(
                accentColor = leagueColor,
                cornerRadius = 18.dp,
                borderWidth = 1.5.dp,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = leagueColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.5.dp, leagueColor),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = GothicIcons.CrownHall,
                                    contentDescription = leagueName,
                                    tint = leagueColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.pvp_arena_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = stringResource(R.string.pvp_arena_subtitle, leagueName, pvp.arenaPoints, seasonLabel),
                                style = MaterialTheme.typography.bodyMedium,
                                color = leagueColor
                            )
                            Text(
                                text = stringResource(
                                    R.string.pvp_arena_record,
                                    pvp.wins,
                                    pvp.losses,
                                    RpgGameCatalog.formatCompactNumber(data.stats.totalPower)
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (nextLeague != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            GothicProgressBar(progress = progressToNext, color = leagueColor, height = 8.dp)
                            Text(
                                text = stringResource(R.string.pvp_next_league, stringResource(nextLeague.nameRes), nextLeague.minPoints),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.pvp_top_league),
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold
                        )
                    }

                    // Daily free battle charges
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = GothicIcons.CrossedBlades,
                                    contentDescription = null,
                                    tint = if (data.pvpChargesAvailable > 0) EmeraldReady else CrimsonBoss,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.pvp_free_charges, data.pvpChargesAvailable, PvpRules.MAX_CHARGES),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = if (data.pvpChargesAvailable >= PvpRules.MAX_CHARGES) {
                                    stringResource(R.string.pvp_charges_full)
                                } else {
                                    stringResource(R.string.pvp_next_charge_in, LocaleHelper.formatCountdown(context, data.pvpNextChargeInMs))
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcaneCyan
                            )
                        }
                    }

                    val shieldSec = MasteryCatalog.pvpStartingShieldSec(data.profile.talents)
                    val hpBonusPct = ((MasteryCatalog.pvpMaxHpBonusScale(data.profile.talents) - 1.0) * 100.0).toInt()
                    if (shieldSec > 0f || hpBonusPct > 0) {
                        Text(
                            text = stringResource(
                                R.string.pvp_mastery_ward_fmt,
                                String.format(java.util.Locale.US, "%.1f", shieldSec),
                                hpBonusPct
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldReady
                        )
                    }
                }
            }
        }

        // Matchmaking header
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val refreshBtn: @Composable () -> Unit = {
                    IconButton(
                        onClick = onRefreshOpponents,
                        modifier = Modifier.testTag("pvp_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.pvp_refresh_cd),
                            tint = BurnishedGold
                        )
                    }
                }
                if (leftHandedMode) refreshBtn()
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.pvp_choose_opponent),
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold
                    )
                    Text(
                        text = stringResource(R.string.pvp_async_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!leftHandedMode) refreshBtn()
            }
        }

        // 3 Matched opponents
        items(data.pvpOpponents, key = { it.id }) { opponent ->
            PvpOpponentCard(
                opponent = opponent,
                playerMaxStage = data.profile.maxStage,
                playerPrestige = data.profile.prestigeCount,
                canBattle = data.pvpChargesAvailable > 0,
                leftHandedMode = leftHandedMode,
                onChallenge = { onStartBattle(opponent) }
            )
        }
    }
}

@Composable
private fun PvpOpponentCard(
    opponent: PvpOpponent,
    playerMaxStage: Long,
    playerPrestige: Long,
    canBattle: Boolean,
    leftHandedMode: Boolean,
    onChallenge: () -> Unit
) {
    val tierColor = Color(opponent.tier.accentHex)
    val baseGold = RpgGameCatalog.enemyForStage(playerMaxStage.coerceAtLeast(1L), playerPrestige).goldReward
    val goldReward = baseGold * 8.5 * opponent.tier.rewardMultiplier

    GothicPanel(
        accentColor = tierColor,
        cornerRadius = 16.dp,
        borderWidth = 1.3.dp,
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 16.dp, topEnd = 16.dp, bottomStart = 10.dp, bottomEnd = 10.dp
                    ),
                    color = ObsidianVoid,
                    border = BorderStroke(1.5.dp, tierColor),
                    modifier = Modifier.size(56.dp)
                ) {
                    Image(
                        painter = painterResource(id = GothicArtwork.heroDrawable(opponent.heroClass)),
                        contentDescription = opponent.heroName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = opponent.heroName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = tierColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, tierColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = stringResource(opponent.tier.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = tierColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    val oppClassName = stringResource(opponent.heroClass.nameRes)
                    val oppLeagueName = stringResource(opponent.league.nameRes)
                    val oppSource = stringResource(if (opponent.isSynthetic) R.string.pvp_ai_champion else R.string.pvp_real_player)
                    Text(
                        text = "$oppClassName Lv.${opponent.level} • $oppLeagueName (${opponent.arenaPoints} pt) • $oppSource",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            R.string.pvp_power_stage,
                            RpgGameCatalog.formatCompactNumber(opponent.totalPower),
                            opponent.maxStage
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrightGold
                    )
                }
            }

            // Ghost equipment & companions preview
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ObsidianVoid.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pvp_relics_line, opponent.equippedSummary),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.pvp_squad_line, opponent.companionSummary),
                        style = MaterialTheme.typography.labelSmall,
                        color = DamageCompanion,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val challengeBtn: @Composable () -> Unit = {
                    GothicButton(
                        onClick = onChallenge,
                        enabled = canBattle,
                        containerColor = tierColor,
                        contentColor = ObsidianVoid,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pvp_challenge_${opponent.tier.name.lowercase()}")
                    ) {
                        Icon(GothicIcons.CrossedBlades, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.pvp_challenge_button), style = MaterialTheme.typography.labelLarge)
                    }
                }
                val rewardsRow: @Composable () -> Unit = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RewardChip(icon = GothicIcons.CrownHall, text = "+${opponent.tier.winPoints} pt", tint = tierColor)
                        RewardChip(icon = GothicIcons.GoldCoin, text = "+${RpgGameCatalog.formatCompactNumber(goldReward)}", tint = BurnishedGold)
                        RewardChip(icon = GothicIcons.AstralGem, text = "+${opponent.tier.gemReward}", tint = ArcaneCyan)
                    }
                }
                if (leftHandedMode) {
                    challengeBtn()
                    rewardsRow()
                } else {
                    rewardsRow()
                    challengeBtn()
                }
            }
        }
    }
}

@Composable
private fun ActivePvpDuelView(
    data: RpgDashboardData,
    battle: PvpBattleState,
    reduceEffects: Boolean,
    reduceFlashes: Boolean = false,
    onTapAttack: () -> Unit,
    onSwipeSlash: (Float) -> Unit,
    onTriggerSkill: (ActiveSkill) -> Unit,
    onForfeit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val opponent = battle.opponent ?: return
    val playerClass = HeroClass.fromRaw(data.profile.heroClass)
    val playerHpPct = (battle.playerHp / battle.playerMaxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    val oppHpPct = (battle.opponentHp / battle.opponentMaxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    val shake = remember { Animatable(0f) }

    LaunchedEffect(battle.hitPulseToken) {
        if (!reduceEffects && !reduceFlashes && battle.hitPulseToken > 0L) {
            shake.snapTo(1f)
            shake.animateTo(0f, tween(140))
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Gothic Astral Duel Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_arena_astral_abyss),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianVoid.copy(alpha = 0.72f),
                            ObsidianVoid.copy(alpha = 0.42f),
                            ObsidianVoid.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Dual HP HUD + 60s Timer
            GothicPanel(
                accentColor = AntiqueBrass,
                cornerRadius = 16.dp,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = data.profile.heroName,
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldReady,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            GothicProgressBar(progress = playerHpPct, color = EmeraldReady, height = 10.dp)
                            Text(
                                text = "${(playerHpPct * 100).roundToInt()}% HP",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${ceil(battle.timeRemainingSec).toInt()}s",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (battle.timeRemainingSec <= 10f) CrimsonBoss else BrightGold
                            )
                            Text(
                                text = stringResource(R.string.pvp_duel_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = opponent.heroName,
                                style = MaterialTheme.typography.labelLarge,
                                color = CrimsonBoss,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            GothicProgressBar(progress = oppHpPct, color = CrimsonBoss, height = 10.dp)
                            Text(
                                text = "${(oppHpPct * 100).roundToInt()}% HP",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (battle.ghostTelegraphActive) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CrimsonBoss.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, CrimsonBoss),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.pvp_telegraph_warning),
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)
                            )
                        }
                    }
                    if (battle.playerShieldRemainingSec > 0f) {
                        Text(
                            text = stringResource(R.string.pvp_shield_active, String.format("%.1f", battle.playerShieldRemainingSec)),
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcaneCyan,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Interactive Duel Combat Zone
            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures { onTapAttack() }
                    }
                    .pointerInput(Unit) {
                        var startX = 0f
                        var startY = 0f
                        var curX = 0f
                        var curY = 0f
                        detectDragGestures(
                            onDragStart = { start ->
                                startX = start.x
                                startY = start.y
                                curX = start.x
                                curY = start.y
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                curX = change.position.x
                                curY = change.position.y
                            },
                            onDragEnd = {
                                val dx = curX - startX
                                val dy = curY - startY
                                val distSq = dx * dx + dy * dy
                                if (distSq > 900f) {
                                    val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    onSwipeSlash(angle)
                                }
                            }
                        )
                    }
                    .testTag("pvp_arena_tap_zone"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Player Champion
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 24.dp, topEnd = 24.dp, bottomStart = 12.dp, bottomEnd = 12.dp
                            ),
                            color = ObsidianVoid,
                            border = BorderStroke(
                                2.dp,
                                if (battle.playerShieldRemainingSec > 0f) ArcaneCyan else GothicArtwork.heroAccentColor(playerClass)
                            ),
                            modifier = Modifier.size(116.dp)
                        ) {
                            Image(
                                painter = painterResource(id = GothicArtwork.heroDrawable(playerClass)),
                                contentDescription = data.profile.heroName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(stringResource(playerClass.nameRes), style = MaterialTheme.typography.labelSmall, color = BrightGold)
                    }

                    // VS Emblem
                    Icon(
                        imageVector = GothicIcons.CrossedBlades,
                        contentDescription = null,
                        tint = BrightGold.copy(alpha = 0.85f),
                        modifier = Modifier.size(34.dp)
                    )

                    // Opponent Ghost
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .offset { IntOffset((shake.value * 14f).roundToInt(), 0) }
                            .scale(1f + shake.value * 0.05f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 24.dp, topEnd = 24.dp, bottomStart = 12.dp, bottomEnd = 12.dp
                            ),
                            color = ObsidianVoid,
                            border = BorderStroke(
                                2.dp,
                                if (battle.ghostTelegraphActive) CrimsonBoss else Color(opponent.tier.accentHex)
                            ),
                            modifier = Modifier.size(116.dp)
                        ) {
                            Image(
                                painter = painterResource(id = GothicArtwork.heroDrawable(opponent.heroClass)),
                                contentDescription = opponent.heroName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(opponent.heroClass.nameRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonBoss
                        )
                    }
                }

                // Floating Damage numbers
                battle.floatingDamages.forEach { dmg ->
                    Text(
                        text = dmg.customLabel ?: "-${RpgGameCatalog.formatCompactNumber(dmg.amount)}",
                        color = if (dmg.isCrit) DamageCrit else DamageNormal,
                        fontWeight = if (dmg.isCrit) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = if (dmg.isCrit) 19.sp else 15.sp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset {
                                IntOffset(
                                    (dmg.offsetXFraction * 720f).roundToInt(),
                                    (dmg.offsetYFraction * 520f).roundToInt()
                                )
                            }
                    )
                }

                Text(
                    text = stringResource(R.string.pvp_tap_or_swipe),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            }

            // Bottom Skills + Forfeit
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val pvpSkills = remember(data.profile.equippedSkills, data.profile.maxStage, data.profile.prestigeCount) {
                        com.aistudio.aethelgard.kxrqzp.data.model.SkillLoadoutRules.normalize(
                            data.profile.equippedSkills,
                            data.profile.maxStage,
                            data.profile.prestigeCount
                        ).map { ActiveSkill.fromRaw(it) }
                    }
                    pvpSkills.forEach { skill ->
                        val cd = battle.skillCooldownSec[skill] ?: 0f
                        val label = stringResource(
                            if (skill == ActiveSkill.GOLD_RAIN) R.string.skill_pvp_astral_shield else skill.titleRes
                        )
                        val icon = skillIconFor(skill)
                        val color = skillColorFor(skill)
                        GothicButton(
                            onClick = { onTriggerSkill(skill) },
                            enabled = cd <= 0f,
                            containerColor = color,
                            contentColor = ObsidianVoid,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("pvp_skill_button_${skill.name.lowercase()}")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, contentDescription = label, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (cd > 0f) "${ceil(cd).toInt()}s" else label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                TextButton(
                    onClick = onForfeit,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(stringResource(R.string.pvp_forfeit), color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun PvpOutcomeView(
    outcome: PvpBattleOutcome,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (outcome.victory) BrightGold else CrimsonBoss
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.94f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GothicPanel(
            accentColor = accent,
            cornerRadius = 22.dp,
            borderWidth = 2.dp,
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (outcome.victory) GothicIcons.CrownHall else GothicIcons.BossSkull,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = stringResource(if (outcome.victory) R.string.pvp_victory else R.string.pvp_defeat),
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent
                )
                Text(
                    text = stringResource(R.string.pvp_reason_vs, outcome.reason, outcome.opponent.heroName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val ptPrefix = if (outcome.deltaPoints >= 0) "+" else ""
                        val deltaText = "$ptPrefix${outcome.deltaPoints}"
                        Text(
                            text = stringResource(R.string.pvp_points_summary, deltaText, outcome.newArenaPoints),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (outcome.deltaPoints >= 0) EmeraldReady else CrimsonBoss
                        )
                        val goldLabel = stringResource(R.string.currency_gold)
                        val gemsLabel = stringResource(R.string.currency_gems)
                        Text(
                            text = "+${RpgGameCatalog.formatCompactNumber(outcome.goldEarned)} $goldLabel" +
                                if (outcome.gemsEarned > 0) " • +${outcome.gemsEarned} $gemsLabel" else "",
                            style = MaterialTheme.typography.bodyLarge,
                            color = BurnishedGold
                        )
                        Text(
                            text = stringResource(
                                R.string.pvp_hp_summary,
                                (outcome.playerHpPct * 100).roundToInt(),
                                (outcome.opponentHpPct * 100).roundToInt()
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                GothicButton(
                    onClick = onDismiss,
                    containerColor = accent,
                    contentColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("pvp_outcome_continue_button")
                ) {
                    Text(stringResource(R.string.pvp_back_to_arena), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun RewardChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

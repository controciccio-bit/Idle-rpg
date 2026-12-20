package com.aistudio.aethelgard.kxrqzp

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.aistudio.aethelgard.kxrqzp.data.local.BuyQuantity
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.MissionEngine
import com.aistudio.aethelgard.kxrqzp.data.model.MissionPeriod
import com.aistudio.aethelgard.kxrqzp.data.model.MissionState
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgViewModel
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EconomyRebalanceTest {

    private fun awaitSuccess(vm: RpgViewModel): UiState.Success<com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData> =
        runBlocking {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            withTimeout(5000L) {
                vm.uiState.first { it is UiState.Success } as UiState.Success
            }
        }

    @Test
    fun `rarity caps are 10 15 20 25 and growth is strictly additive while cost outpaces bonus`() {
        assertEquals(10L, Rarity.COMMON.maxUpgradeLevel)
        assertEquals(15L, Rarity.RARE.maxUpgradeLevel)
        assertEquals(20L, Rarity.EPIC.maxUpgradeLevel)
        assertEquals(25L, Rarity.LEGENDARY.maxUpgradeLevel)

        Rarity.entries.forEach { rarity ->
            val itemLv1 = EquipmentItem(
                id = "test_${rarity.name}",
                slot = EquipSlot.WEAPON.name,
                rarity = rarity.name,
                upgradeLevel = 1L,
                atkBonus = 100.0 * rarity.statScale,
                dpsMultiplierPct = 20.0 * rarity.statScale
            )
            val m1 = RpgGameCatalog.additiveLevelMultiplier(rarity, 1L)
            val m2 = RpgGameCatalog.additiveLevelMultiplier(rarity, 2L)
            val m3 = RpgGameCatalog.additiveLevelMultiplier(rarity, 3L)
            assertEquals("Additive step must be constant", m2 - m1, m3 - m2, 1e-6)

            var current = itemLv1
            while (current.upgradeLevel < rarity.maxUpgradeLevel) {
                val costCur = RpgGameCatalog.equipmentUpgradeCost(current)
                val next = RpgGameCatalog.nextUpgradedEquipment(current)
                val costNext = RpgGameCatalog.equipmentUpgradeCost(next)
                val bonusRatio = next.atkBonus / current.atkBonus
                val costRatio = costNext / costCur
                assertTrue(
                    "Cost ratio ($costRatio) must exceed bonus ratio ($bonusRatio) for $rarity lv ${current.upgradeLevel}",
                    costRatio > bonusRatio
                )
                current = next
            }
            // Verify cap prevents further growth
            val afterCap = RpgGameCatalog.nextUpgradedEquipment(current)
            assertEquals(rarity.maxUpgradeLevel, afterCap.upgradeLevel)
            assertEquals(current.atkBonus, afterCap.atkBonus, 1e-6)
        }
    }

    @Test
    fun `legacy Lv 999 equipment migrates cleanly with gems shards compensation and is idempotent`() {
        val bloated = listOf(
            EquipmentItem(
                id = "leg_999",
                userId = "legacy_user",
                name = "Spada Eterna",
                slot = EquipSlot.WEAPON.name,
                rarity = Rarity.LEGENDARY.name,
                upgradeLevel = 999L,
                atkBonus = 1e40,
                dpsMultiplierPct = 1e20,
                critBonusPct = 95L,
                equipped = true
            ),
            EquipmentItem(
                id = "com_250",
                userId = "legacy_user",
                name = "Cotta Vecchia",
                slot = EquipSlot.ARMOR.name,
                rarity = Rarity.COMMON.name,
                upgradeLevel = 250L,
                atkBonus = 1e15,
                dpsMultiplierPct = 1e12,
                equipped = true
            )
        )
        val first = RpgGameCatalog.migrateEquipmentEconomy(bloated, maxStage = 120L, forceLegacyCheck = true)
        assertEquals(2, first.itemsAdjusted)
        assertTrue(first.gemsGranted > 0L)
        assertTrue(first.shardsGranted > 0.0)
        assertEquals(25L, first.migratedItems.first { it.id == "leg_999" }.upgradeLevel)
        assertEquals(10L, first.migratedItems.first { it.id == "com_250" }.upgradeLevel)

        val profile = PlayerProfile(userId = "legacy_user", stage = 120L, maxStage = 120L)
        val newPower = RpgGameCatalog.computeStats(profile, first.migratedItems).totalPower
        assertTrue("Recalculated power must be finite & sane", newPower.isFinite() && newPower > 0.0 && newPower < 1e15)

        // Second pass must be idempotent
        val second = RpgGameCatalog.migrateEquipmentEconomy(first.migratedItems, maxStage = 120L, forceLegacyCheck = false)
        assertEquals(0, second.itemsAdjusted)
        assertEquals(0L, second.gemsGranted)
        assertEquals(0.0, second.shardsGranted, 1e-6)
    }

    @Test
    fun `boss modifier mechanics values match rebalanced difficulty`() {
        assertTrue(BossModifier.ARMORED.hpMultiplier >= 1.40)
        assertEquals(26.0, BossModifier.FRENZIED.timerSeconds.toDouble(), 0.01)
        assertTrue(BossModifier.REGENERATING.hpMultiplier > 1.0)
        assertTrue(BossModifier.SHIELDED.timerSeconds > 0)
        // Stage 5 first run stays vanilla boss (no modifier) so first boss <= 5m
        assertEquals(BossModifier.NONE, RpgGameCatalog.bossModifierForStage(5L, prestigeCount = 0L))
        // Higher bosses receive rotating modifiers
        val mod10 = RpgGameCatalog.bossModifierForStage(10L, prestigeCount = 0L)
        assertTrue(mod10 != BossModifier.NONE)
    }

    @Test
    fun `exact max cost calculation across all 5 upgrade curves respects caps`() {
        // 1. Tap
        var expectedTap = 0.0
        for (lv in 1L..5L) expectedTap += RpgGameCatalog.tapUpgradeCost(lv)
        val tapQuote = RpgGameCatalog.quoteHeroTapPurchase(1L, expectedTap, requestedLevels = null)
        assertEquals(5, tapQuote.levelsToBuy)
        assertEquals(expectedTap, tapQuote.totalCost, 1e-4)

        // 2. Crit (near cap)
        val critCap = RpgGameCatalog.MAX_CRIT_LEVEL
        val critQuote = RpgGameCatalog.quoteHeroCritPurchase(critCap - 2L, 1e60, requestedLevels = 10)
        assertEquals(2, critQuote.levelsToBuy)
        assertEquals(critCap, critQuote.targetLevel)

        // 3. Gold
        var expectedGold = 0.0
        for (lv in 0L..3L) expectedGold += RpgGameCatalog.goldUpgradeCost(lv)
        val goldQuote = RpgGameCatalog.quoteHeroGoldPurchase(0L, expectedGold, requestedLevels = null)
        assertEquals(4, goldQuote.levelsToBuy)
        assertEquals(expectedGold, goldQuote.totalCost, 1e-4)

        // 4. Companion
        val comp = RpgGameCatalog.companions.first()
        var expectedComp = 0.0
        for (lv in 0L..4L) expectedComp += RpgGameCatalog.companionUpgradeCost(comp, lv)
        val compQuote = RpgGameCatalog.quoteCompanionPurchase(comp, 0L, expectedComp, requestedLevels = null)
        assertEquals(5, compQuote.levelsToBuy)
        assertEquals(expectedComp, compQuote.totalCost, 1e-4)

        // 5. Equipment (respects rarity cap)
        val commonItem = EquipmentItem(
            id = "c1",
            slot = EquipSlot.WEAPON.name,
            rarity = Rarity.COMMON.name,
            upgradeLevel = 8L,
            atkBonus = 12.0 * RpgGameCatalog.additiveLevelMultiplier(Rarity.COMMON, 8L),
            dpsMultiplierPct = 4.0 * RpgGameCatalog.additiveLevelMultiplier(Rarity.COMMON, 8L)
        )
        var sim = commonItem
        var expectedEq = 0.0
        repeat(2) {
            expectedEq += RpgGameCatalog.equipmentUpgradeCost(sim)
            sim = RpgGameCatalog.nextUpgradedEquipment(sim)
        }
        val eqQuote = RpgGameCatalog.quoteEquipmentUpgrade(commonItem, 1e60, requestedLevels = null)
        assertEquals(2, eqQuote.levelsToBuy)
        assertEquals(Rarity.COMMON.maxUpgradeLevel, eqQuote.targetLevel)
        assertEquals(expectedEq, eqQuote.totalCost, 1e-4)
    }

    @Test
    fun `bulk purchase atomicity rejects stale gold or level with zero partial mutation`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = LocalSaveStore(app)
        val settings = GameSettingsStore(app)
        val uid = LocalSaveStore.GUEST_USER_ID
        store.clear(uid)
        val initialProfile = PlayerProfile(
            userId = uid,
            heroName = "TestHero",
            heroClass = HeroClass.VANGUARD.name,
            gold = 5000.0,
            tapDamageLevel = 1L
        )
        store.save(
            LocalSaveSnapshot(
                profile = initialProfile,
                equipment = emptyList(),
                economyVersion = RpgGameCatalog.CURRENT_ECONOMY_VERSION
            )
        )
        val vm = RpgViewModel(
            repository = null,
            localSaveStore = store,
            currentUserId = uid,
            defaultDisplayName = "TestHero",
            appContext = app,
            settingsStore = settings
        )
        awaitSuccess(vm)
        val quote = RpgGameCatalog.quoteHeroTapPurchase(1L, 5000.0, BuyQuantity.MAX.fixedLevels)
        assertTrue(quote.levelsToBuy >= 2)

        // Stale expected current level -> rejected atomically
        vm.upgradeTapMastery(BuyQuantity.MAX, quote.levelsToBuy, quote.totalCost, expectedCurrentLevel = 99L)
        var profileNow = awaitSuccess(vm).data.profile
        assertEquals(1L, profileNow.tapDamageLevel)
        assertEquals(5000.0, profileNow.gold, 1e-4)

        // Stale expected cost -> rejected atomically
        vm.upgradeTapMastery(BuyQuantity.MAX, quote.levelsToBuy, quote.totalCost + 999.0, expectedCurrentLevel = 1L)
        profileNow = awaitSuccess(vm).data.profile
        assertEquals(1L, profileNow.tapDamageLevel)
        assertEquals(5000.0, profileNow.gold, 1e-4)

        // Matching snapshot -> succeeds atomically
        vm.upgradeTapMastery(BuyQuantity.MAX, quote.levelsToBuy, quote.totalCost, expectedCurrentLevel = 1L)
        profileNow = awaitSuccess(vm).data.profile
        assertEquals(quote.targetLevel, profileNow.tapDamageLevel)
        assertEquals(5000.0 - quote.totalCost, profileNow.gold, 1e-2)
    }

    @Test
    fun `equip best enforces strictly one strongest item per slot across all 4 slots`() {
        val items = listOf(
            EquipmentItem(id = "w_old", slot = EquipSlot.WEAPON.name, rarity = Rarity.COMMON.name, atkBonus = 10.0, equipped = true),
            EquipmentItem(id = "w_dup", slot = EquipSlot.WEAPON.name, rarity = Rarity.RARE.name, atkBonus = 40.0, equipped = true),
            EquipmentItem(id = "w_best", slot = EquipSlot.WEAPON.name, rarity = Rarity.LEGENDARY.name, atkBonus = 200.0, equipped = false),
            EquipmentItem(id = "a_best", slot = EquipSlot.ARMOR.name, rarity = Rarity.EPIC.name, dpsMultiplierPct = 90.0, equipped = false),
            EquipmentItem(id = "am_best", slot = EquipSlot.AMULET.name, rarity = Rarity.RARE.name, dpsMultiplierPct = 40.0, equipped = false),
            EquipmentItem(id = "r_old", slot = EquipSlot.RING.name, rarity = Rarity.COMMON.name, atkBonus = 8.0, equipped = true),
            EquipmentItem(id = "r_best", slot = EquipSlot.RING.name, rarity = Rarity.EPIC.name, atkBonus = 85.0, equipped = false)
        )
        val plan = RpgGameCatalog.computeEquipBestPlan(items)
        val result = plan.normalizedEquipment

        EquipSlot.entries.forEach { slot ->
            val equippedInSlot = result.filter { EquipSlot.fromRaw(it.slot) == slot && it.equipped }
            assertEquals("Exactly 1 equipped item in $slot", 1, equippedInSlot.size)
        }
        assertTrue(result.first { it.id == "w_best" }.equipped)
        assertTrue(result.first { it.id == "a_best" }.equipped)
        assertTrue(result.first { it.id == "am_best" }.equipped)
        assertTrue(result.first { it.id == "r_best" }.equipped)
        assertFalse(result.first { it.id == "w_old" }.equipped)
        assertFalse(result.first { it.id == "w_dup" }.equipped)
        assertFalse(result.first { it.id == "r_old" }.equipped)
    }

    @Test
    fun `claim all missions and achievements is strictly idempotent with zero double claims`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = LocalSaveStore(app)
        val settings = GameSettingsStore(app)
        val uid = LocalSaveStore.GUEST_USER_ID
        store.clear(uid)
        val nowMs = System.currentTimeMillis()
        val dailyKey = MissionEngine.localDailyKey(nowMs)
        val weeklyKey = MissionEngine.localWeeklyKey(nowMs)
        val dailies = MissionEngine.generatePeriodMissions(MissionPeriod.DAILY, dailyKey, anchorStage = 30L, anchorPrestige = 0L)
        val weeklies = MissionEngine.generatePeriodMissions(MissionPeriod.WEEKLY, weeklyKey, anchorStage = 30L, anchorPrestige = 0L)
        val dailyProg = dailies.associate { it.templateId to it.target }
        val weeklyProg = weeklies.associate { it.templateId to it.target }

        val profile = PlayerProfile(
            userId = uid,
            heroName = "Claimer",
            heroClass = HeroClass.VANGUARD.name,
            stage = 30L,
            maxStage = 30L,
            totalTaps = 5000L,
            monstersSlain = 2500L,
            bossesSlain = 25L,
            itemsForged = 10L,
            missionState = MissionState(
                dailyKey = dailyKey,
                weeklyKey = weeklyKey,
                dailyAnchorStage = 30L,
                weeklyAnchorStage = 30L,
                dailyProgress = dailyProg,
                weeklyProgress = weeklyProg
            )
        )
        store.save(
            LocalSaveSnapshot(
                profile = profile,
                equipment = emptyList(),
                economyVersion = RpgGameCatalog.CURRENT_ECONOMY_VERSION
            )
        )
        val vm = RpgViewModel(
            repository = null,
            localSaveStore = store,
            currentUserId = uid,
            defaultDisplayName = "Claimer",
            appContext = app,
            settingsStore = settings
        )
        awaitSuccess(vm)

        val m1 = vm.claimAllMissions()
        assertTrue("First claimAllMissions should claim >= 6 missions (got ${m1.missionsClaimed})", m1.missionsClaimed >= 6)
        assertTrue(m1.gemsGained > 0L)
        val gemsAfterM1 = awaitSuccess(vm).data.profile.gems

        val m2 = vm.claimAllMissions()
        assertEquals("Repeat claimAllMissions must claim 0", 0, m2.missionsClaimed)
        assertEquals(0L, m2.gemsGained)
        assertEquals(gemsAfterM1, awaitSuccess(vm).data.profile.gems)

        val a1 = vm.claimAllAchievements()
        assertTrue("First claimAllAchievements should claim >= 1", a1.achievementsClaimed >= 1)
        assertTrue(a1.gemsGained > 0L)
        val gemsAfterA1 = awaitSuccess(vm).data.profile.gems

        val a2 = vm.claimAllAchievements()
        assertEquals("Repeat claimAllAchievements must claim 0", 0, a2.achievementsClaimed)
        assertEquals(0L, a2.gemsGained)
        assertEquals(gemsAfterA1, awaitSuccess(vm).data.profile.gems)
    }
}

package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.repository.RpgRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EquipmentIntegrityTest {

    private fun weapon(id: String, atk: Double, rarity: Rarity = Rarity.COMMON, equipped: Boolean = false) =
        EquipmentItem(
            id = id,
            userId = "u1",
            name = "Arma $id",
            slot = EquipSlot.WEAPON.name,
            rarity = rarity.name,
            upgradeLevel = 1L,
            atkBonus = atk,
            dpsMultiplierPct = 5.0,
            critBonusPct = 1L,
            goldBonusPct = 0L,
            equipped = equipped
        )

    private fun armor(id: String, dpsPct: Double, rarity: Rarity = Rarity.RARE, equipped: Boolean = false) =
        EquipmentItem(
            id = id,
            userId = "u1",
            name = "Armatura $id",
            slot = EquipSlot.ARMOR.name,
            rarity = rarity.name,
            upgradeLevel = 1L,
            atkBonus = 3.0,
            dpsMultiplierPct = dpsPct,
            critBonusPct = 0L,
            goldBonusPct = 6L,
            equipped = equipped
        )

    @Test
    fun sequentialEquipLeavesOnlyOneItemPerSlotLocallyAndInRepository() {
        var localInventory = listOf(
            weapon("w1", atk = 15.0, equipped = true),
            weapon("w2", atk = 40.0, rarity = Rarity.RARE, equipped = false),
            weapon("w3", atk = 95.0, rarity = Rarity.EPIC, equipped = false),
            armor("a1", dpsPct = 20.0, equipped = true),
            armor("a2", dpsPct = 55.0, rarity = Rarity.LEGENDARY, equipped = false)
        )
        // Simulated Firestore state mirroring documents per user
        val repoDocs = localInventory.associateBy { it.id }.toMutableMap()

        fun performEquip(target: EquipmentItem) {
            val previous = localInventory
            localInventory = RpgGameCatalog.applyEquipLocally(previous, target)

            val slot = EquipSlot.fromRaw(target.slot).name
            val remoteSlotItems = repoDocs.values.filter { EquipSlot.fromRaw(it.slot).name == slot }
            val idsToUnequip = RpgRepository.collectUnequipIdsForSlot(
                remoteSlotItems = remoteSlotItems,
                previousItems = previous,
                targetSlot = slot,
                targetItemId = target.id
            )
            idsToUnequip.forEach { oldId ->
                repoDocs[oldId] = repoDocs.getValue(oldId).copy(equipped = false)
            }
            repoDocs[target.id] = repoDocs.getValue(target.id).copy(equipped = true)
        }

        // Sequentially equip w2, then w3, then a2
        performEquip(localInventory.first { it.id == "w2" })
        assertEquals(listOf("w2"), localInventory.filter { it.slot == EquipSlot.WEAPON.name && it.equipped }.map { it.id })
        assertEquals(listOf("w2"), repoDocs.values.filter { it.slot == EquipSlot.WEAPON.name && it.equipped }.map { it.id })

        performEquip(localInventory.first { it.id == "w3" })
        assertEquals(listOf("w3"), localInventory.filter { it.slot == EquipSlot.WEAPON.name && it.equipped }.map { it.id })
        assertEquals(listOf("w3"), repoDocs.values.filter { it.slot == EquipSlot.WEAPON.name && it.equipped }.map { it.id })

        performEquip(localInventory.first { it.id == "a2" })
        assertEquals(listOf("a2"), localInventory.filter { it.slot == EquipSlot.ARMOR.name && it.equipped }.map { it.id })
        assertEquals(listOf("a2"), repoDocs.values.filter { it.slot == EquipSlot.ARMOR.name && it.equipped }.map { it.id })

        // Verify global invariant: strictly 1 equipped item per slot in both local and repo
        EquipSlot.entries.forEach { slot ->
            assertTrue(localInventory.count { EquipSlot.fromRaw(it.slot) == slot && it.equipped } <= 1)
            assertTrue(repoDocs.values.count { EquipSlot.fromRaw(it.slot) == slot && it.equipped } <= 1)
        }
    }

    @Test
    fun collectUnequipIdsCatchesRemoteDuplicatesEvenWhenCallerStateIsStale() {
        val remoteSlotDocs = listOf(
            weapon("w1", atk = 10.0, equipped = true),
            weapon("w2", atk = 25.0, equipped = true), // legacy duplicate on Firestore
            weapon("w3", atk = 60.0, equipped = false)
        )
        // Simulate old buggy caller passing already-mutated list where w1/w2 appear unequipped
        val staleMutatedList = listOf(
            weapon("w1", atk = 10.0, equipped = false),
            weapon("w2", atk = 25.0, equipped = false),
            weapon("w3", atk = 60.0, equipped = true)
        )

        val toUnequip = RpgRepository.collectUnequipIdsForSlot(
            remoteSlotItems = remoteSlotDocs,
            previousItems = staleMutatedList,
            targetSlot = EquipSlot.WEAPON.name,
            targetItemId = "w3"
        )
        assertEquals(setOf("w1", "w2"), toUnequip.toSet())
    }

    @Test
    fun loadWithDuplicateEquippedItemsNormalizesToStrongestAndFlagsDuplicates() {
        val corruptedSave = listOf(
            weapon("w_weak", atk = 12.0, rarity = Rarity.COMMON, equipped = true),
            weapon("w_strong", atk = 180.0, rarity = Rarity.LEGENDARY, equipped = true),
            weapon("w_mid", atk = 55.0, rarity = Rarity.RARE, equipped = true),
            armor("a_mid", dpsPct = 18.0, rarity = Rarity.COMMON, equipped = true),
            armor("a_strong", dpsPct = 75.0, rarity = Rarity.EPIC, equipped = true)
        )

        val (normalized, unequippedDuplicates) = RpgGameCatalog.normalizeEquippedPerSlot(corruptedSave)

        // Only the single strongest weapon and armor remain equipped
        val equippedIds = normalized.filter { it.equipped }.map { it.id }.toSet()
        assertEquals(setOf("w_strong", "a_strong"), equippedIds)

        // All weaker duplicates are returned so Firestore can unequip them
        assertEquals(setOf("w_weak", "w_mid", "a_mid"), unequippedDuplicates.map { it.id }.toSet())
        assertTrue(unequippedDuplicates.none { it.equipped })
    }

    @Test
    fun computeStatsCountsOnlyStrongestEquippedItemPerSlot() {
        val profile = PlayerProfile(
            userId = "u1",
            heroClass = HeroClass.VANGUARD.name,
            tapDamageLevel = 10L,
            companions = mapOf("kaelen" to 10L),
            maxStage = 10L
        )
        val bestWeapon = weapon("w_best", atk = 120.0, rarity = Rarity.LEGENDARY, equipped = true)
        val corruptedInventory = listOf(
            weapon("w_dup1", atk = 90.0, rarity = Rarity.EPIC, equipped = true),
            weapon("w_dup2", atk = 50.0, rarity = Rarity.RARE, equipped = true),
            bestWeapon
        )

        val statsFromCorrupted = RpgGameCatalog.computeStats(profile, corruptedInventory)
        val statsFromSingleBest = RpgGameCatalog.computeStats(profile, listOf(bestWeapon))

        assertEquals(statsFromSingleBest.tapDamage, statsFromCorrupted.tapDamage, 0.0001)
        assertEquals(statsFromSingleBest.partyDps, statsFromCorrupted.partyDps, 0.0001)
        assertEquals(statsFromSingleBest.critChancePct, statsFromCorrupted.critChancePct, 0.0001)
        assertEquals(statsFromSingleBest.totalPower, statsFromCorrupted.totalPower, 0.0001)
    }

    @Test
    fun inventoryLimitOf60IsEnforcedAndWeakestUnequippedCanBeRecycled() {
        assertEquals(60, RpgGameCatalog.MAX_INVENTORY_SIZE)
        assertTrue(RpgGameCatalog.canForgeIntoInventory(0))
        assertTrue(RpgGameCatalog.canForgeIntoInventory(59))
        assertFalse(RpgGameCatalog.canForgeIntoInventory(60))
        assertFalse(RpgGameCatalog.canForgeIntoInventory(61))

        val fullInventory = (1..60).map { idx ->
            weapon(
                id = "item_$idx",
                atk = if (idx == 1) 500.0 else (10.0 + idx),
                rarity = if (idx == 1) Rarity.LEGENDARY else Rarity.COMMON,
                equipped = (idx == 1)
            )
        }
        val weakest = RpgGameCatalog.weakestUnequippedItem(fullInventory)
        assertNotNull(weakest)
        assertEquals("item_2", weakest!!.id)
        assertFalse(weakest.equipped)

        // Removing weakest frees exactly one slot for forging
        val afterSalvage = fullInventory.filterNot { it.id == weakest.id }
        assertEquals(59, afterSalvage.size)
        assertTrue(RpgGameCatalog.canForgeIntoInventory(afterSalvage.size))

        // If every item is equipped, weakestUnequippedItem returns null
        assertNull(RpgGameCatalog.weakestUnequippedItem(listOf(fullInventory.first())))
    }

    @Test
    fun bulkCommonSalvageSkipsEquippedAndHigherRaritiesAndSumsGems() {
        val inventory = listOf(
            weapon("c_eq", atk = 10.0, rarity = Rarity.COMMON, equipped = true),
            weapon("c1", atk = 12.0, rarity = Rarity.COMMON, equipped = false),
            weapon("c2", atk = 14.0, rarity = Rarity.COMMON, equipped = false),
            armor("c3", dpsPct = 8.0, rarity = Rarity.COMMON, equipped = false),
            weapon("r1", atk = 30.0, rarity = Rarity.RARE, equipped = false),
            armor("e1", dpsPct = 40.0, rarity = Rarity.EPIC, equipped = false)
        )

        val targets = RpgGameCatalog.commonUnequippedItems(inventory)
        assertEquals(setOf("c1", "c2", "c3"), targets.map { it.id }.toSet())
        assertEquals(3 * Rarity.COMMON.gemSalvage, RpgGameCatalog.totalSalvageGems(targets))
    }
}

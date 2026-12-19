package com.aistudio.aethelgard.kxrqzp.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity

object GothicArtwork {

    @DrawableRes
    fun biomeBackdropDrawable(biomeId: String): Int = when (biomeId) {
        "whisper_forest" -> R.drawable.img_arena_whisper_forest
        "obsidian_ruins" -> R.drawable.img_arena_dungeon
        "fire_citadel" -> R.drawable.img_arena_fire_citadel
        "frost_crypt" -> R.drawable.img_arena_frost_crypt
        "astral_abyss" -> R.drawable.img_arena_astral_abyss
        else -> R.drawable.img_arena_dungeon
    }

    @DrawableRes
    fun heroDrawable(heroClass: HeroClass): Int = when (heroClass) {
        HeroClass.VANGUARD -> R.drawable.img_hero_vanguard_1797453508822
        HeroClass.ARCANIST -> R.drawable.img_hero_arcanist_1797453510043
        HeroClass.BERSERKER -> R.drawable.img_hero_berserker_1797453633948
        HeroClass.SHADOW -> R.drawable.img_hero_shadow_1797453634472
        HeroClass.PALADIN -> R.drawable.img_hero_paladin_1797453634657
    }

    fun heroAccentColor(heroClass: HeroClass): Color = when (heroClass) {
        HeroClass.VANGUARD -> BurnishedGold
        HeroClass.ARCANIST -> ArcaneCyan
        HeroClass.BERSERKER -> CrimsonBoss
        HeroClass.SHADOW -> AmethystEpic
        HeroClass.PALADIN -> BrightGold
    }

    @DrawableRes
    fun companionDrawable(companionId: String): Int = when (companionId) {
        "kaelen" -> R.drawable.img_hero_knight
        "lyra" -> R.drawable.img_comp_lyra_1797716941583
        "vorn" -> R.drawable.img_comp_vorn_1797716940932
        "sera" -> R.drawable.img_comp_sera_1797716941131
        "aurelius" -> R.drawable.img_comp_aurelius_1797716940973
        else -> R.drawable.img_hero_knight
    }

    fun companionAccentColor(companionId: String): Color = when (companionId) {
        "kaelen" -> BurnishedGold
        "lyra" -> ArcaneCyan
        "vorn" -> RarityRare
        "sera" -> AmethystEpic
        "aurelius" -> BrightGold
        else -> ArcaneCyan
    }

    @DrawableRes
    fun enemyDrawable(stage: Long, isBoss: Boolean): Int {
        if (isBoss) return R.drawable.img_boss_dragon
        return when ((stage % 3L).toInt()) {
            0 -> R.drawable.img_enemy_gothic_golem_1797716955509
            1 -> R.drawable.img_enemy_gothic_beast_1797716941357
            else -> R.drawable.img_enemy_gothic_wraith_1797716955466
        }
    }

    @DrawableRes
    fun equipSlotDrawable(slot: EquipSlot): Int = when (slot) {
        EquipSlot.WEAPON -> R.drawable.img_relic_sword_1797453508210
        EquipSlot.ARMOR -> R.drawable.img_relic_armor_1797716955149
        EquipSlot.AMULET -> R.drawable.img_relic_amulet_1797716956467
        EquipSlot.RING -> R.drawable.img_relic_ring_1797716955949
    }

    fun rarityColor(rarity: Rarity): Color = when (rarity) {
        Rarity.COMMON -> RarityCommon
        Rarity.RARE -> RarityRare
        Rarity.EPIC -> RarityEpic
        Rarity.LEGENDARY -> RarityLegendary
    }
}

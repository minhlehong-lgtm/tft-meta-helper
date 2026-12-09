package com.tfthelper.app.model

import kotlinx.serialization.Serializable

object AuthorInfo {
    const val AUTHOR_NAME = "LêMinhTFT"
    const val RIOT_ID = "Ayminh #yasuo"
    const val APP_VERSION = "v1.1.0 • Patch 19.1c"
    const val INTRO_TEXT = "Công cụ hỗ trợ người chơi Đấu Trường Chân Lý: cập nhật xu hướng Meta, giả lập bàn cờ lục giác, phân tích lõi công nghệ và tra cứu trang bị nhanh trong trận."
    const val DISCLAIMER = "Sản phẩm nhằm mục đích giải trí, không có giá trị thương mại !"
    const val FACEBOOK_URL = "https://www.facebook.com/minh99812002/"
    const val FEEDBACK_EMAIL = "minhdz9981@gmail.com"
}

@Serializable
data class TftDatabase(
    val patch: String = "",
    val lastUpdated: String = "",
    val baseComponents: List<String> = emptyList(),
    val traits: List<Trait> = emptyList(),
    val items: List<TftItem> = emptyList(),
    val champions: List<Champion> = emptyList(),
    val augments: List<Augment> = emptyList(),
    val metaComps: List<MetaComp> = emptyList()
)

@Serializable
data class Trait(
    val id: String,
    val name: String,
    val breakpoints: List<Int>,
    val iconUrl: String = ""
)

@Serializable
data class TftItem(
    val id: String,
    val name: String,
    val components: List<String> = emptyList(),
    val statSummary: String = "",
    val effect: String = "",
    val bestForTags: List<String> = emptyList(),
    val isEmblem: Boolean = false,
    val emblemTrait: String = "",
    val iconUrl: String = "",
    val category: String = "CORE"
)

@Serializable
data class Champion(
    val id: String,
    val name: String,
    val cost: Int,
    val traits: List<String>,
    val role: String = "",
    val iconUrl: String = "",
    val splashUrl: String = "",
    val skillName: String = "",
    val mana: String = "",
    val skillDesc: String = "",
    val unlockCondition: String = ""
)

@Serializable
enum class AugmentTier(val label: String) {
    SILVER("Bạc"),
    GOLD("Vàng"),
    PRISMATIC("Kim Cương")
}

@Serializable
data class Augment(
    val id: String,
    val name: String,
    val tier: AugmentTier,
    val category: String = "",
    val roundHint: String = "2-1 / 3-2 / 4-2",
    val avgPlace: Double = 4.30,
    val description: String = "",
    val whenToPick: String = "",
    val whenToReroll: String = "",
    val recommendedTags: List<String> = emptyList(),
    val iconUrl: String = ""
)

@Serializable
data class BoardPosition(
    val championId: String,
    val row: Int,
    val col: Int
)

@Serializable
data class CompVariant(
    val name: String,
    val playRate: Double,
    val avgPlace: Double,
    val gamesCount: Int = 0,
    val championIds: List<String> = emptyList()
)

@Serializable
data class FlexChampion(
    val championId: String,
    val rate: Double
)

@Serializable
data class ComponentNeed(
    val name: String,
    val count: Int
)

@Serializable
data class MetaComp(
    val id: String,
    val name: String,
    val tier: String,
    val playstyle: String,
    val difficulty: String,
    val avgPlace: Double = 4.25,
    val pickRate: Double = 0.25,
    val top4Rate: Double = 54.0,
    val winRate: Double = 13.0,
    val gamesCount: Int = 5000,
    val description: String = "",
    val levelingGuide: List<String> = emptyList(),
    val earlyHolders: List<String> = emptyList(),
    val championIds: List<String> = emptyList(),
    val star3ChampionIds: List<String> = emptyList(),
    val priorityChampionIds: List<String> = emptyList(),
    val carryChampionId: String = "",
    val carryItems: List<String> = emptyList(),
    val carryItemAlternatives: Map<String, List<String>> = emptyMap(),
    val tankChampionId: String = "",
    val tankItems: List<String> = emptyList(),
    val championItems: Map<String, List<String>> = emptyMap(),
    val variants: List<CompVariant> = emptyList(),
    val flexChampions: List<FlexChampion> = emptyList(),
    val keyComponents: List<ComponentNeed> = emptyList(),
    val flexTips: String = "",
    val counters: String = "",
    val recommendedAugmentIds: List<String> = emptyList(),
    val boardPositions: List<BoardPosition> = emptyList()
)

@Serializable
data class BoardCell(
    val row: Int,
    val col: Int
)

@Serializable
data class PlacedUnit(
    val cell: BoardCell,
    val champion: Champion,
    val itemIds: List<String> = emptyList(),
    val starLevel: Int = 2
)

data class ActiveTrait(
    val trait: Trait,
    val count: Int,
    val activeBreakpoint: Int?,
    val nextBreakpoint: Int?
)

data class ChampionSuggestion(
    val champion: Champion,
    val unlockedTraits: List<String>
)

data class AugmentComparisonResult(
    val augment: Augment,
    val score: Double,
    val verdict: String,
    val matchedTraits: List<String>
)

@Serializable
data class SavedCustomComp(
    val id: String,
    val name: String,
    val units: List<PlacedUnit>
)

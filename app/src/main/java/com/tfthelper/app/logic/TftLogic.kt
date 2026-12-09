package com.tfthelper.app.logic

import com.tfthelper.app.model.ActiveTrait
import com.tfthelper.app.model.Augment
import com.tfthelper.app.model.AugmentComparisonResult
import com.tfthelper.app.model.BoardCell
import com.tfthelper.app.model.ChampionSuggestion
import com.tfthelper.app.model.PlacedUnit
import com.tfthelper.app.model.TftDatabase

object TftLogic {

    fun computeActiveTraits(units: List<PlacedUnit>, db: TftDatabase): List<ActiveTrait> {
        val itemMap = db.items.associateBy { it.id }
        val uniqueByChamp = units.groupBy { it.champion.id }
        val traitCounts = mutableMapOf<String, Int>()

        uniqueByChamp.values.forEach { copies ->
            val champ = copies.first().champion
            val champTraits = champ.traits.toMutableSet()
            // Cộng thêm Tộc/Hệ từ Ấn trang bị nếu tướng đang mang Ấn
            copies.flatMap { it.itemIds }
                .mapNotNull { itemMap[it] }
                .filter { it.isEmblem && it.emblemTrait.isNotBlank() }
                .forEach { champTraits.add(it.emblemTrait) }

            champTraits.forEach { traitName ->
                traitCounts[traitName] = (traitCounts[traitName] ?: 0) + 1
            }
        }

        return traitCounts.entries.mapNotNull { (traitName, count) ->
            val trait = db.traits.find { it.name == traitName } ?: return@mapNotNull null
            val activeBreakpoint = trait.breakpoints.lastOrNull { count >= it }
            val nextBreakpoint = trait.breakpoints.firstOrNull { count < it }
            ActiveTrait(
                trait = trait,
                count = count,
                activeBreakpoint = activeBreakpoint,
                nextBreakpoint = nextBreakpoint
            )
        }.sortedWith(
            compareByDescending<ActiveTrait> { it.activeBreakpoint != null }
                .thenByDescending { it.count }
        )
    }

    fun suggestChampionsForTraits(
        units: List<PlacedUnit>,
        db: TftDatabase,
        limit: Int = 5
    ): List<ChampionSuggestion> {
        if (units.isEmpty()) return emptyList()
        val existingIds = units.map { it.champion.id }.toSet()
        val activeTraits = computeActiveTraits(units, db)

        val almostActive = activeTraits
            .filter { it.nextBreakpoint != null && (it.nextBreakpoint - it.count) == 1 }
            .map { it.trait.name }
            .toSet()

        val targetTraits = if (almostActive.isNotEmpty()) {
            almostActive
        } else {
            activeTraits.take(3).map { it.trait.name }.toSet()
        }

        return db.champions
            .filter { it.id !in existingIds }
            .mapNotNull { champ ->
                val matched = champ.traits.filter { it in targetTraits }
                if (matched.isEmpty()) null else ChampionSuggestion(champ, matched)
            }
            .sortedWith(
                compareByDescending<ChampionSuggestion> { it.unlockedTraits.size }
                    .thenByDescending { it.champion.cost }
            )
            .take(limit)
    }

    fun estimatePowerScore(units: List<PlacedUnit>, activeTraits: List<ActiveTrait>): Int {
        if (units.isEmpty()) return 0
        val unitPower = units.sumOf { unit ->
            val starMultiplier = when (unit.starLevel) {
                3 -> 3.2
                2 -> 1.8
                else -> 1.0
            }
            (unit.champion.cost * 8 * starMultiplier).toInt() + (unit.itemIds.size * 6)
        }
        val traitPower = activeTraits.count { it.activeBreakpoint != null } * 15
        return (unitPower + traitPower).coerceAtMost(100)
    }

    fun rankAugmentsForComparison(
        selectedAugments: List<Augment>,
        activeTraits: List<ActiveTrait>,
        selectedRound: String
    ): List<AugmentComparisonResult> {
        val boardTraitNames = activeTraits.map { it.trait.name }.toSet()
        return selectedAugments.map { aug ->
            val matched = aug.recommendedTags.filter { it in boardTraitNames }
            val roundBonus = if (aug.roundHint.contains(selectedRound)) 1.5 else 0.0
            val avgBonus = (5.0 - aug.avgPlace).coerceIn(0.0, 2.0) * 2.0
            val traitBonus = matched.size * 2.5
            val totalScore = avgBonus + traitBonus + roundBonus

            val verdict = when {
                matched.isNotEmpty() && aug.avgPlace <= 4.15 -> "Rất nên lấy — Hợp bài & chỉ số cao"
                aug.avgPlace <= 4.05 -> "Nên lấy — Lõi mạnh đa dụng"
                matched.isNotEmpty() -> "Lấy ổn — Kích thêm sức mạnh tộc/hệ"
                else -> "Cân nhắc Reroll nếu không hợp khung bài"
            }

            AugmentComparisonResult(
                augment = aug,
                score = totalScore,
                verdict = verdict,
                matchedTraits = matched
            )
        }.sortedByDescending { it.score }
    }

    fun encodeTeamCode(units: List<PlacedUnit>): String {
        if (units.isEmpty()) return ""
        return units.joinToString(";") { u ->
            val itemsPart = u.itemIds.joinToString(",")
            "${u.champion.id}@${u.cell.row},${u.cell.col}@${u.starLevel}@$itemsPart"
        }
    }

    fun decodeTeamCode(code: String, db: TftDatabase): List<PlacedUnit> {
        if (code.isBlank()) return emptyList()
        val champMap = db.champions.associateBy { it.id }
        val itemIdsSet = db.items.map { it.id }.toSet()

        return code.trim().split(";").mapNotNull { entry ->
            val parts = entry.split("@")
            if (parts.size < 3) return@mapNotNull null
            val champ = champMap[parts[0]] ?: return@mapNotNull null
            val coords = parts[1].split(",")
            if (coords.size != 2) return@mapNotNull null
            val row = coords[0].toIntOrNull()?.coerceIn(0, 3) ?: return@mapNotNull null
            val col = coords[1].toIntOrNull()?.coerceIn(0, 6) ?: return@mapNotNull null
            val star = parts[2].toIntOrNull()?.coerceIn(1, 3) ?: 2
            val items = if (parts.size >= 4 && parts[3].isNotBlank()) {
                parts[3].split(",").filter { it in itemIdsSet }.take(3)
            } else {
                emptyList()
            }
            PlacedUnit(
                cell = BoardCell(row, col),
                champion = champ,
                itemIds = items,
                starLevel = star
            )
        }
    }
}

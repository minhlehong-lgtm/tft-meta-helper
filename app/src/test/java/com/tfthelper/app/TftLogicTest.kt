package com.tfthelper.app

import com.tfthelper.app.logic.TftLogic
import com.tfthelper.app.model.Augment
import com.tfthelper.app.model.AugmentTier
import com.tfthelper.app.model.BoardCell
import com.tfthelper.app.model.Champion
import com.tfthelper.app.model.PlacedUnit
import com.tfthelper.app.model.TftDatabase
import com.tfthelper.app.model.TftItem
import com.tfthelper.app.model.Trait
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlinx.serialization.json.Json

class TftLogicTest {

    private val sampleDb = TftDatabase(
        traits = listOf(
            Trait("rebel", "Nổi Loạn", listOf(3, 5, 7)),
            Trait("sorcerer", "Pháp Sư", listOf(2, 4, 6)),
            Trait("sentinel", "Vệ Binh", listOf(2, 4))
        ),
        items = listOf(
            TftItem(
                id = "emblem_rebel",
                name = "Ấn Nổi Loạn",
                isEmblem = true,
                emblemTrait = "Nổi Loạn"
            ),
            TftItem(id = "shojin", name = "Ngọn Giáo Shojin")
        ),
        champions = listOf(
            Champion("irelia", "Irelia", 1, listOf("Nổi Loạn", "Vệ Binh")),
            Champion("akali", "Akali", 2, listOf("Nổi Loạn")),
            Champion("zoe", "Zoe", 4, listOf("Nổi Loạn", "Pháp Sư")),
            Champion("lux", "Lux", 1, listOf("Pháp Sư")),
            Champion("leona", "Leona", 2, listOf("Vệ Binh"))
        ),
        augments = listOf(
            Augment(
                id = "aug_rebel",
                name = "Vương Miện Nổi Loạn",
                tier = AugmentTier.PRISMATIC,
                roundHint = "2-1 / 3-2",
                avgPlace = 3.85,
                recommendedTags = listOf("Nổi Loạn")
            ),
            Augment(
                id = "aug_random",
                name = "Lõi Bình Thường",
                tier = AugmentTier.SILVER,
                roundHint = "4-2",
                avgPlace = 4.65,
                recommendedTags = listOf("Xạ Thủ")
            )
        )
    )

    @Test
    fun `computeActiveTraits counts unique champions and emblem bonuses`() {
        val lux = sampleDb.champions.first { it.id == "lux" }
        val irelia = sampleDb.champions.first { it.id == "irelia" }
        val zoe = sampleDb.champions.first { it.id == "zoe" }

        val units = listOf(
            PlacedUnit(BoardCell(0, 0), irelia),
            PlacedUnit(BoardCell(3, 5), zoe),
            // Lux cầm Ấn Nổi Loạn để kích đủ 3 Nổi Loạn
            PlacedUnit(BoardCell(3, 0), lux, itemIds = listOf("emblem_rebel"))
        )

        val active = TftLogic.computeActiveTraits(units, sampleDb)
        val rebel = active.firstOrNull { it.trait.name == "Nổi Loạn" }
        val sorcerer = active.firstOrNull { it.trait.name == "Pháp Sư" }

        assertNotNull(rebel)
        assertEquals(3, rebel?.count)
        assertEquals(3, rebel?.activeBreakpoint)
        assertEquals(2, sorcerer?.count)
        assertEquals(2, sorcerer?.activeBreakpoint)
    }

    @Test
    fun `suggestChampionsForTraits recommends missing champion to hit breakpoint`() {
        val irelia = sampleDb.champions.first { it.id == "irelia" }
        val units = listOf(PlacedUnit(BoardCell(0, 0), irelia))

        val suggestions = TftLogic.suggestChampionsForTraits(units, sampleDb)
        assertTrue(suggestions.any { it.champion.id == "leona" || it.champion.id == "zoe" })
    }

    @Test
    fun `encode and decode team code preserves units, stars, and items`() {
        val zoe = sampleDb.champions.first { it.id == "zoe" }
        val original = listOf(
            PlacedUnit(BoardCell(3, 5), zoe, itemIds = listOf("shojin"), starLevel = 3)
        )

        val code = TftLogic.encodeTeamCode(original)
        val decoded = TftLogic.decodeTeamCode(code, sampleDb)

        assertEquals(1, decoded.size)
        assertEquals("zoe", decoded.first().champion.id)
        assertEquals(BoardCell(3, 5), decoded.first().cell)
        assertEquals(3, decoded.first().starLevel)
        assertEquals(listOf("shojin"), decoded.first().itemIds)
    }

    @Test
    fun `rankAugmentsForComparison prioritizes matching trait and lower avgPlace`() {
        val irelia = sampleDb.champions.first { it.id == "irelia" }
        val akali = sampleDb.champions.first { it.id == "akali" }
        val zoe = sampleDb.champions.first { it.id == "zoe" }
        val traits = TftLogic.computeActiveTraits(
            listOf(
                PlacedUnit(BoardCell(0, 0), irelia),
                PlacedUnit(BoardCell(0, 1), akali),
                PlacedUnit(BoardCell(3, 5), zoe)
            ),
            sampleDb
        )

        val ranked = TftLogic.rankAugmentsForComparison(sampleDb.augments, traits, "2-1")
        assertEquals("aug_rebel", ranked.first().augment.id)
    }

    @Test
    fun `bundled tft_data json deserializes cleanly`() {
        val candidates = listOf(
            File("src/main/assets/tft_data.json"),
            File("app/src/main/assets/tft_data.json")
        )
        val jsonFile = candidates.firstOrNull { it.exists() }
        assertNotNull("tft_data.json should exist", jsonFile)

        val parser = Json { ignoreUnknownKeys = true; isLenient = true }
        val db = parser.decodeFromString<TftDatabase>(jsonFile!!.readText())
        assertTrue(db.champions.size >= 90)
        assertTrue(db.traits.size >= 45)
        assertTrue(db.metaComps.isNotEmpty())
    }
}

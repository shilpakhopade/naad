package com.example.ui.student

import com.example.data.local.CurriculumItemEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class BhatkhandeNotationTest {
    @Test
    fun explicitVerifiedBandishesReplaceUnverifiedSeedCatalogEntries() {
        val raag = curriculumItem(
            id = "raag_bhimpalasi_l3",
            subType = "RAAG_COMPLETE",
            sourceId = "ABGMV-L1-R03",
            sharingTier = "TO_BE_VERIFIED"
        )
        val verifiedBandish = curriculumItem(
            id = "raag_bhimpalasi_sargam_verified",
            subType = "BANDISH",
            sourceId = "${raag.id}:sargam-geet-verified",
            sharingTier = "PUBLIC_APPROVED"
        ).copy(
            bandishTitle = "Sargam Geet: Bhimpalasi",
            bandishTaal = "12-beat cycle"
        )

        val compositions = buildBandishesForRaag(raag, listOf(verifiedBandish), emptyList())

        assertEquals(listOf(verifiedBandish.id), compositions.map { it.id })
    }

    private fun curriculumItem(
        id: String,
        subType: String,
        sourceId: String,
        sharingTier: String
    ) = CurriculumItemEntity(
        id = id,
        levelOrder = 1,
        pillar = "RAAG",
        subType = subType,
        raagOrTopic = "Raag Bhimpalasi",
        thaatOrGroup = "Kafi Thaat",
        sourceId = sourceId,
        sourceCitation = "",
        titleEn = id,
        titleHi = id,
        titleMr = id,
        bodyEn = "",
        bodyHi = "",
        bodyMr = "",
        sharingTier = sharingTier
    )
}

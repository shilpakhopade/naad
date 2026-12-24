package com.example.ui

import com.example.data.local.CurriculumItemEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class NaadAppStateTest {
    @Test
    fun verifiedStandaloneBandishMakesItsRaagAvailableToStudents() {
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
        )
        val pendingBandish = curriculumItem(
            id = "raag_bhimpalasi_bandish_pending",
            subType = "BANDISH",
            sourceId = "${raag.id}:pending-bandish",
            sharingTier = "TO_BE_VERIFIED"
        )

        val visibleIds = NaadAppState(
            allCurriculum = listOf(raag, verifiedBandish, pendingBandish)
        ).studentApprovedCurriculum.map { it.id }.toSet()

        assertEquals(setOf(raag.id, verifiedBandish.id), visibleIds)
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

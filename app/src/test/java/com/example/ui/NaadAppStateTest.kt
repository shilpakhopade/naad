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

    @Test
    fun teacherLibraryCatalogIncludesAllLevelsWhenActiveStudentIsLevel1() {
        val l1 = curriculumItem(id = "raag_l1", subType = "RAAG_COMPLETE", sourceId = "L1", sharingTier = "OFFICIAL", levelOrder = 1)
        val l3 = curriculumItem(id = "raag_l3", subType = "RAAG_COMPLETE", sourceId = "L3", sharingTier = "OFFICIAL", levelOrder = 3)
        val l7 = curriculumItem(id = "raag_l7", subType = "RAAG_COMPLETE", sourceId = "L7", sharingTier = "PUBLIC_APPROVED", levelOrder = 7)
        val pending = curriculumItem(id = "raag_pending", subType = "RAAG_COMPLETE", sourceId = "L2", sharingTier = "TO_BE_VERIFIED", levelOrder = 2)

        val state = NaadAppState(
            allCurriculum = listOf(l1, l3, l7, pending)
        )

        assertEquals(setOf("raag_l1"), state.studentApprovedCurriculum.map { it.id }.toSet())
        assertEquals(setOf("raag_l1", "raag_l3", "raag_l7"), state.teacherLibraryCatalog.map { it.id }.toSet())
        assertEquals(1, state.teacherLibraryCatalog.count { it.levelOrder <= 1 })
        assertEquals(2, state.teacherLibraryCatalog.count { it.levelOrder <= 3 })
        assertEquals(3, state.teacherLibraryCatalog.count { it.levelOrder <= 7 })
    }

    private fun curriculumItem(
        id: String,
        subType: String,
        sourceId: String,
        sharingTier: String,
        levelOrder: Int = 1
    ) = CurriculumItemEntity(
        id = id,
        levelOrder = levelOrder,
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

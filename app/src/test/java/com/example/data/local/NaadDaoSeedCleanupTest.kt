package com.example.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NaadDaoSeedCleanupTest {
    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        NaadDatabase::class.java
    ).allowMainThreadQueries().build()

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun deleteSeedCurriculumItemsPreservesCustomizedItems() = runBlocking {
        val dao = database.naadDao()
        dao.upsertCurriculumItem(curriculumItem("raag_charukeshi_l5", "SEED"))
        dao.upsertCurriculumItem(curriculumItem("raag_ahir_bhairav_l6", "LOCAL_ADMIN"))

        dao.deleteSeedCurriculumItems(listOf("raag_charukeshi_l5", "raag_ahir_bhairav_l6"))

        assertNull(dao.getCurriculumById("raag_charukeshi_l5"))
        assertEquals("LOCAL_ADMIN", dao.getCurriculumById("raag_ahir_bhairav_l6")?.contentSource)
    }

    private fun curriculumItem(id: String, source: String) = CurriculumItemEntity(
        id = id,
        levelOrder = 5,
        pillar = "RAAG",
        subType = "RAAG_COMPLETE",
        raagOrTopic = id,
        thaatOrGroup = "",
        sourceId = "",
        sourceCitation = "",
        titleEn = id,
        titleHi = id,
        titleMr = id,
        bodyEn = "",
        bodyHi = "",
        bodyMr = "",
        contentSource = source
    )
}

package com.example.ui.student

import com.example.data.local.NaadSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaalQuizGeneratorTest {

    private val taals = NaadSeedData.curriculumItems.filter { it.pillar == "TAALS" }
    private val levels = NaadSeedData.levels

    @Test
    fun generatesTwoValidTenQuestionQuizzesPerActiveLevelInEnglishAndMarathi() {
        val enQuizzes = TaalQuizGenerator.buildQuizzes(taals, levels, isMr = false)
        val mrQuizzes = TaalQuizGenerator.buildQuizzes(taals, levels, isMr = true)

        assertEquals(14, enQuizzes.size)
        assertEquals(14, mrQuizzes.size)
        assertEquals(enQuizzes.map { it.id }, mrQuizzes.map { it.id })

        (enQuizzes + mrQuizzes).forEach { quiz ->
            assertEquals("Expected 10 questions in ${quiz.id}", 10, quiz.questions.size)
            assertEquals(PreloadedQuizCategory.TAAL, quiz.category)
            assertEquals(quiz.levelOrder == 1, quiz.isGuestFree)

            quiz.questions.forEach { q ->
                assertEquals("Expected 4 options in ${q.id}", 4, q.options.size)
                assertEquals("Options must be distinct in ${q.id}: ${q.options}", 4, q.options.map { it.lowercase() }.distinct().size)
                assertTrue("Invalid correctIndex in ${q.id}", q.correctIndex in 0..3)
                assertTrue("Prompt must not be blank in ${q.id}", q.prompt.isNotBlank())
                assertTrue("Explanation must not be blank in ${q.id}", q.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun respectsCumulativeLevelCurriculumAndRecentCorrections() {
        val enQuizzes = TaalQuizGenerator.buildQuizzes(taals, levels, isMr = false)

        // Level 1 must distinguish Keherwa Druta (4 matras) from Keherwa Madhya (8 matras)
        val keherwa4 = taals.first { it.id == "taal_keherwa_madhya_4_l1" }
        val keherwa8 = taals.first { it.id == "taal_keherwa_madhya_8_l1" }
        assertTrue(keherwa4.titleEn.contains("Keherwa Druta"))
        assertEquals(4, keherwa4.taalBeatsPerCycle)
        assertTrue(keherwa8.titleEn.contains("Keherwa Madhya"))
        assertEquals(8, keherwa8.taalBeatsPerCycle)

        // Level 1 must NOT mention higher-level taals (Ektal, Rupak, Jhaptaal, Chautaal, Dhamar, Matta)
        val l1Prompts = enQuizzes
            .filter { it.levelOrder == 1 }
            .flatMap { it.questions }
            .joinToString("\n") { it.prompt }
        listOf("Ektal", "Rupak", "Jhaptaal", "Chautaal", "Dhamaar", "Matta").forEach { higher ->
            assertFalse("Level 1 quiz should not ask about $higher", l1Prompts.contains(higher))
        }

        // Level 2 must include Ektal (moved to Praveshika Pratham) and NOT Rupak (moved to Praveshika Poorna)
        val l2Prompts = enQuizzes
            .filter { it.levelOrder == 2 }
            .flatMap { it.questions }
            .joinToString("\n") { it.prompt }
        assertTrue("Level 2 should include Ektal", l2Prompts.contains("Ektal"))
        assertFalse("Level 2 should NOT include Rupak", l2Prompts.contains("Rupak"))

        // Level 3 must include Rupak
        val l3Prompts = enQuizzes
            .filter { it.levelOrder == 3 }
            .flatMap { it.questions }
            .joinToString("\n") { it.prompt }
        assertTrue("Level 3 should include Rupak", l3Prompts.contains("Rupak"))

        // Level 7 Matta vibhag structure question (if present) must use 4+2+3
        val mattaVibhagQ = enQuizzes
            .filter { it.levelOrder == 7 }
            .flatMap { it.questions }
            .firstOrNull { it.prompt.contains("vibhag", ignoreCase = true) && it.prompt.contains("Matta") }
        if (mattaVibhagQ != null) {
            assertEquals("4+2+3", mattaVibhagQ.options[mattaVibhagQ.correctIndex])
        }

        // Tevra Khaali question (if present) must report No Khaali
        val tevraKhaaliQ = enQuizzes
            .filter { it.levelOrder == 7 }
            .flatMap { it.questions }
            .firstOrNull { it.prompt.contains("Khaali", ignoreCase = true) && it.prompt.contains("Tevra") }
        if (tevraKhaaliQ != null) {
            assertEquals("No Khaali", tevraKhaaliQ.options[tevraKhaaliQ.correctIndex])
        }
    }

    @Test
    fun generationIsDeterministicAcrossCalls() {
        val run1 = TaalQuizGenerator.buildQuizzes(taals, levels, isMr = false)
        val run2 = TaalQuizGenerator.buildQuizzes(taals, levels, isMr = false)
        assertEquals(run1, run2)
    }
}

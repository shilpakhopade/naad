package com.example.ui.student

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrarambhikRaagQuizzesTest {

    @Test
    fun buildsFiveValidLevelOneQuizSetsInEnglishAndMarathi() {
        listOf(false, true).forEach { isMr ->
            val quizzes = PrarambhikRaagQuizzes.buildQuizzes(isMr)
            assertEquals(5, quizzes.size)
            assertEquals(quizzes.size, quizzes.map { it.id }.distinct().size)

            val allIds = mutableSetOf<String>()
            quizzes.forEach { quiz ->
                assertEquals(PreloadedQuizCategory.PRARAMBHIK_RAAG, quiz.category)
                assertEquals(1, quiz.levelOrder)
                assertTrue(quiz.isGuestFree)
                assertTrue("Quiz ${quiz.id} should have at least 7 questions", quiz.questions.size >= 7)
                quiz.questions.forEach { q ->
                    assertTrue("Duplicate question id ${q.id}", allIds.add(q.id))
                    assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
                    assertEquals(
                        "Question ${q.id} must have 4 distinct options",
                        4,
                        q.options.map { it.trim().lowercase() }.distinct().size
                    )
                    assertTrue(
                        "Question ${q.id} correctIndex out of range: ${q.correctIndex}",
                        q.correctIndex in 0..3
                    )
                    assertTrue(q.prompt.isNotBlank())
                    assertTrue(q.explanation.isNotBlank())
                }
            }
        }
    }

    @Test
    fun buildsFourValidLevelTwoPraveshikaPrathamQuizSetsInEnglishAndMarathi() {
        listOf(false, true).forEach { isMr ->
            val l1Quizzes = PrarambhikRaagQuizzes.buildQuizzes(isMr)
            val l2Quizzes = PraveshikaPrathamRaagQuizzes.buildQuizzes(isMr)
            assertEquals(4, l2Quizzes.size)
            assertEquals(
                (l1Quizzes + l2Quizzes).size,
                (l1Quizzes + l2Quizzes).map { it.id }.distinct().size
            )

            val allIds = l1Quizzes.flatMap { it.questions }.map { it.id }.toMutableSet()
            l2Quizzes.forEach { quiz ->
                assertEquals(PreloadedQuizCategory.PRARAMBHIK_RAAG, quiz.category)
                assertEquals(2, quiz.levelOrder)
                assertFalse(quiz.isGuestFree)
                assertEquals(8, quiz.questions.size)
                quiz.questions.forEach { q ->
                    assertTrue("Duplicate question id ${q.id}", allIds.add(q.id))
                    assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
                    assertEquals(
                        "Question ${q.id} must have 4 distinct options",
                        4,
                        q.options.map { it.trim().lowercase() }.distinct().size
                    )
                    assertTrue(
                        "Question ${q.id} correctIndex out of range: ${q.correctIndex}",
                        q.correctIndex in 0..3
                    )
                    assertTrue(q.prompt.isNotBlank())
                    assertTrue(q.explanation.isNotBlank())
                }
            }
        }
    }

    @Test
    fun buildsSevenValidLevelThreePraveshikaPoornaQuizSetsInEnglishAndMarathi() {
        listOf(false, true).forEach { isMr ->
            val l1Quizzes = PrarambhikRaagQuizzes.buildQuizzes(isMr)
            val l2Quizzes = PraveshikaPrathamRaagQuizzes.buildQuizzes(isMr)
            val l3Quizzes = PraveshikaPoornaQuizzes.buildQuizzes(isMr)
            assertEquals(7, l3Quizzes.size)
            assertEquals(
                (l1Quizzes + l2Quizzes + l3Quizzes).size,
                (l1Quizzes + l2Quizzes + l3Quizzes).map { it.id }.distinct().size
            )

            val allIds = (l1Quizzes + l2Quizzes).flatMap { it.questions }.map { it.id }.toMutableSet()
            l3Quizzes.forEach { quiz ->
                assertEquals(3, quiz.levelOrder)
                assertEquals(PreloadedQuizDifficulty.INTERMEDIATE, quiz.difficulty)
                assertFalse(quiz.isGuestFree)
                assertTrue("Quiz ${quiz.id} should have at least 6 questions", quiz.questions.size >= 6)
                quiz.questions.forEach { q ->
                    assertTrue("Duplicate question id ${q.id}", allIds.add(q.id))
                    assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
                    assertEquals(
                        "Question ${q.id} must have 4 distinct options",
                        4,
                        q.options.map { it.trim().lowercase() }.distinct().size
                    )
                    assertTrue(
                        "Question ${q.id} correctIndex out of range: ${q.correctIndex}",
                        q.correctIndex in 0..3
                    )
                    assertTrue(q.prompt.isNotBlank())
                    assertTrue(q.explanation.isNotBlank())
                }
            }
        }
    }
}

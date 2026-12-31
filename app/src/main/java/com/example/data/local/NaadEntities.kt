package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "abgmv_levels")
data class AbgmvLevelEntity(
    @PrimaryKey val levelOrder: Int,
    val code: String,
    val nameEn: String,
    val nameHi: String,
    val nameMr: String,
    val summaryEn: String,
    val summaryHi: String,
    val summaryMr: String
)

@Entity(tableName = "curriculum_items")
data class CurriculumItemEntity(
    @PrimaryKey val id: String,
    val levelOrder: Int,
    val pillar: String, // RAAG, THEORY, TAALS, CHARTS, QUIZZES
    val subType: String, // RAAG_COMPLETE, PALTE, BANDISH, RAAG_INFO, TAAL_INFO, DEFINITION, HISTORY, CONCEPT, TAAL_BOL, MEMORY_AID, QUIZ_SOURCE
    val raagOrTopic: String,
    val thaatOrGroup: String,
    val sourceId: String,
    val sourceCitation: String,
    val titleEn: String,
    val titleHi: String,
    val titleMr: String,
    val bodyEn: String,
    val bodyHi: String,
    val bodyMr: String,
    val arohTokens: String = "",
    val avrohTokens: String = "",
    val pakadTokens: String = "",
    val palteTokens: String = "",
    val bandishTitle: String = "",
    val bandishTaal: String = "",
    val bandishLyricsDevanagari: String = "",
    val bandishLyricsRoman: String = "",
    val taalBolGrid: String = "",
    val taalBeatsPerCycle: Int = 0,
    val sharingTier: String = "OFFICIAL", // OFFICIAL, TO_BE_VERIFIED, ONLY_ME, GROUP, PUBLIC_PENDING, PUBLIC_APPROVED
    val createdByRole: String = "ADMIN",
    val studentNote: String = "",
    val contentSource: String = "SEED", // SEED, CLOUD, LOCAL_ADMIN
    val contentVersion: Int = 1,
    val contentStatus: String = "ACTIVE", // ACTIVE, HIDDEN, DELETED
    val updatedAtMs: Long = 0L,
    val compositionsJson: String = "",
    val translationsJson: String = "",
    val photoUri: String = ""
)

@Entity(tableName = "student_profiles")
data class StudentProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val groupName: String,
    val approvedLevelOrder: Int,
    val requestedLevelOrder: Int?,
    val levelRequestStatus: String, // NONE, PENDING, APPROVED, DECLINED
    val parentName: String,
    val avatarInitials: String,
    val teacherNote: String,
    val email: String = "",
    val teacherEmail: String = "naadaguru@gmail.com",
    val driveFolderId: String = "",
    val driveFolderName: String = ""
)

@Entity(tableName = "riyaaz_routines")
data class RiyaazRoutineEntity(
    @PrimaryKey val id: String,
    val scope: String, // STUDENT, GROUP, DEFAULT
    val targetId: String, // studentId, groupName, or "default"
    val dayOfWeek: Int, // 1 (Mon) .. 7 (Sun)
    val title: String,
    val focusSummary: String,
    val targetMinutes: Int,
    val isTemporaryOverride: Boolean,
    val isDraft: Boolean,
    val teacherNote: String,
    val guideAudioPath: String? = null,
    val guideAudioTitle: String? = null
)

@Entity(tableName = "riyaaz_logs")
data class RiyaazLogEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val dateIso: String,
    val dayOfWeek: Int,
    val routineTitle: String,
    val loggedSeconds: Int,
    val targetMinutes: Int,
    val recordingId: String?,
    val notes: String,
    val flaggedForAttention: Boolean,
    val teacherFeedback: String,
    val createdAtMs: Long
)

@Entity(tableName = "homework_items")
data class HomeworkEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val title: String,
    val instructions: String,
    val dueDateIso: String,
    val status: String, // ASSIGNED, SUBMITTED, REVIEWED (Strictly 3 statuses)
    val draftRecordingPath: String?,
    val draftRecordingTitle: String?,
    val submittedRecordingPath: String?,
    val submittedRecordingTitle: String?,
    val studentNote: String,
    val teacherFeedback: String,
    val sharingTier: String,
    val createdAtMs: Long
)

@Entity(tableName = "assessments")
data class AssessmentEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val title: String,
    val origin: String, // TEACHER_ASSESSMENT, PRACTICE_QUIZ, OFFICIAL_ABGMV_RECORD
    val score: Int,
    val maxScore: Int,
    val levelOrder: Int,
    val remarks: String,
    val dateIso: String
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val category: String,
    val difficulty: String,
    val questionCount: Int,
    val score: Int,
    val questionsJson: String,
    val isTeacherApproved: Boolean,
    val assignedByTeacher: Boolean,
    val createdAtMs: Long
)

@Entity(tableName = "audio_recordings")
data class AudioRecordingEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val title: String,
    val category: String, // RIYAAZ, HOMEWORK, LESSON, COMPOSITION
    val raagTag: String,
    val filePath: String,
    val durationMs: Long,
    val createdAtMs: Long,
    val compositionType: String = "", // Bada Khayal, Chhota Khayal, Tarana, Dhrupad, etc.
    val visibility: String = "PRIVATE", // PUBLIC, RESTRICTED, PRIVATE
    val ownerRole: String = "STUDENT", // TEACHER, STUDENT, PARENT, ADMIN
    val ownerId: String = "",
    val photoUri: String = ""
)

@Entity(tableName = "role_drafts")
data class RoleDraftEntity(
    @PrimaryKey val roleKey: String, // e.g., "TEACHER:riyaaz", "STUDENT:hw_1", "ADMIN:content"
    val roleName: String,
    val draftTitle: String,
    val draftBody: String,
    val draftTargetId: String,
    val updatedAtMs: Long
)

@Entity(tableName = "public_submissions")
data class PublicSubmissionEntity(
    @PrimaryKey val id: String,
    val teacherName: String,
    val title: String,
    val pillar: String,
    val levelOrder: Int,
    val contentSummary: String,
    val sourceCitation: String,
    val status: String, // PENDING, APPROVED, RETURNED
    val reviewerNote: String,
    val createdAtMs: Long
)

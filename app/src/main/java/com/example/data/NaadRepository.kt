package com.example.data

import com.example.data.ai.GroundedQuizQuestion
import com.example.data.ai.NaadQuizAiService
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.AssessmentEntity
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.NaadDao
import com.example.data.local.NaadPreferencesStore
import com.example.data.local.NaadSeedData
import com.example.data.local.NaadUserPreferences
import com.example.data.local.PublicSubmissionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RiyaazLogEntity
import com.example.data.local.RiyaazRoutineEntity
import com.example.data.local.RoleDraftEntity
import com.example.data.local.ServerAppConfig
import com.example.data.local.StudentProfileEntity
import com.example.data.remote.NaadAppConfigRepository
import com.example.data.remote.NaadCloudBackupRepository
import com.example.data.remote.NaadSharedCurriculumRepository
import com.example.data.remote.NaadRelationshipRepository
import com.example.data.remote.RelationshipRole
import com.example.data.remote.RestoredBackupData
import com.example.data.remote.UserRelationship
import com.example.data.remote.UserCloudProfile
import com.example.model.NaadLanguage
import com.example.model.NaadThemePalette
import com.example.model.NotationSystem
import com.example.model.QuizCategory
import com.example.model.QuizDifficulty
import com.example.model.SaTonic
import com.example.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class NaadRepository(
    private val dao: NaadDao,
    private val prefsStore: NaadPreferencesStore,
    private val quizAiService: NaadQuizAiService,
    private val cloudBackupRepo: NaadCloudBackupRepository,
    private val sharedCurriculumRepo: NaadSharedCurriculumRepository,
    private val appConfigRepo: NaadAppConfigRepository,
    private val relationshipRepo: NaadRelationshipRepository
) {
    val preferences: Flow<NaadUserPreferences> = prefsStore.preferences
    val levels: Flow<List<AbgmvLevelEntity>> = dao.observeLevels()
    val allCurriculum: Flow<List<CurriculumItemEntity>> = dao.observeAllCurriculum()
    val students: Flow<List<StudentProfileEntity>> = dao.observeStudents()
    val routines: Flow<List<RiyaazRoutineEntity>> = dao.observeAllRoutines()
    val riyaazLogs: Flow<List<RiyaazLogEntity>> = dao.observeAllRiyaazLogs()
    val homework: Flow<List<HomeworkEntity>> = dao.observeAllHomework()
    val assessments: Flow<List<AssessmentEntity>> = dao.observeAllAssessments()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeAllQuizAttempts()
    val recordings: Flow<List<AudioRecordingEntity>> = dao.observeAllRecordings()
    val publicSubmissions: Flow<List<PublicSubmissionEntity>> = dao.observePublicSubmissions()

    fun draftsForRole(role: UserRole): Flow<List<RoleDraftEntity>> =
        dao.observeDraftsForRole(role.name)

    suspend fun ensureSeeded() {
        if (dao.countLevels() == 0) {
            val now = System.currentTimeMillis()
            dao.insertLevels(NaadSeedData.levels)
            dao.insertCurriculumItems(NaadSeedData.curriculumItems)
            dao.insertStudents(NaadSeedData.students)
            dao.insertRoutines(NaadSeedData.routines)
            dao.insertRiyaazLogs(NaadSeedData.buildSeedLogs(now))
            dao.insertHomework(NaadSeedData.buildSeedHomework(now))
            dao.insertAssessments(NaadSeedData.assessments)
            dao.insertPublicSubmissions(NaadSeedData.buildSeedPublicSubmissions(now))
            prefsStore.markMigratedAnanyaToVisharadPoorna()
        } else {
            // 3-layer rule: NEVER overwrite items customized by the server (CLOUD) or local admin (LOCAL_ADMIN).
            // Only insert brand-new bundled items or upgrade untouched SEED rows with a newer bundled version.
            NaadSeedData.curriculumItems.forEach { official ->
                val existing = dao.getCurriculumById(official.id)
                when {
                    existing == null -> {
                        dao.upsertCurriculumItem(official.copy(contentSource = "SEED"))
                    }
                    existing.contentSource == "SEED" &&
                        existing.contentStatus == "ACTIVE" &&
                        official.contentVersion > existing.contentVersion -> {
                        dao.upsertCurriculumItem(
                            official.copy(
                                studentNote = existing.studentNote,
                                contentSource = "SEED"
                            )
                        )
                    }
                }
            }
            dao.deleteSeedCurriculumItems(
                listOf(
                    "raag_charukeshi_l5",
                    "raag_ahir_bhairav_l6",
                    "raag_bhupal_todi_l6",
                    "raag_pilu_l6",
                    "raag_madhuvanti_l7",
                    "raag_rageshri_l7",
                    "raag_chandrakauns_l7"
                )
            )
            if (!prefsStore.hasMigratedAnanyaToVisharadPoorna()) {
                val ananya = dao.getStudentById("stu_ananya")
                if (ananya != null) {
                    dao.upsertStudent(
                        ananya.copy(
                            groupName = "Visharad Poorna Batch",
                            approvedLevelOrder = 7,
                            requestedLevelOrder = null,
                            levelRequestStatus = "NONE",
                            teacherNote = "Preparing Visharad Poorna concert repertoire and full ABGMV syllabus revision."
                        )
                    )
                }
                prefsStore.markMigratedAnanyaToVisharadPoorna()
            }
            // Privacy cleanup: never retain official ABGMV exam records locally
            dao.deleteOfficialAbgmvAssessments()
        }
    }

    suspend fun setActiveRole(role: UserRole) = prefsStore.setActiveRole(role)

    suspend fun createRelationshipInvitation(
        studentUid: String,
        relatedUid: String,
        relatedRole: RelationshipRole,
        initiatedByUid: String
    ): Result<UserRelationship> = relationshipRepo.createInvitation(
        studentUid,
        relatedUid,
        relatedRole,
        initiatedByUid
    )

    suspend fun acceptRelationshipInvitation(relationshipId: String): Result<UserRelationship> =
        relationshipRepo.acceptInvitation(relationshipId)

    suspend fun removeRelationship(relationshipId: String): Result<UserRelationship> =
        relationshipRepo.removeRelationship(relationshipId)

    suspend fun getRelationships(uid: String): Result<List<UserRelationship>> =
        relationshipRepo.getRelationships(uid)
    suspend fun setRegisteredRole(role: UserRole) = prefsStore.setRegisteredRole(role)
    suspend fun setThemePalette(palette: NaadThemePalette) = prefsStore.setThemePalette(palette)
    suspend fun setLanguage(language: NaadLanguage) = prefsStore.setLanguage(language)
    suspend fun setShowRoman(show: Boolean) = prefsStore.setShowRoman(show)
    suspend fun setSaTonic(tonic: SaTonic) = prefsStore.setSaTonic(tonic)
    suspend fun setNotationSystem(system: NotationSystem) = prefsStore.setNotationSystem(system)
    suspend fun setActiveStudentId(id: String) = prefsStore.setActiveStudentId(id)
    suspend fun setActiveParentChildId(id: String) = prefsStore.setActiveParentChildId(id)
    suspend fun setSelectedLevelFilter(levelOrder: Int?) = prefsStore.setSelectedLevelFilter(levelOrder)

    suspend fun fetchCloudUserProfile(userId: String): Result<UserCloudProfile?> =
        cloudBackupRepo.fetchUserProfile(userId)

    suspend fun createOrUpdateCloudUserProfile(
        displayName: String,
        role: UserRole,
        approvedLevelOrder: Int,
        prefs: NaadUserPreferences
    ): Result<UserCloudProfile> =
        cloudBackupRepo.createOrUpdateOnboardedProfile(
            displayName = displayName,
            role = role,
            approvedLevelOrder = approvedLevelOrder,
            prefs = prefs
        )

    suspend fun applyCloudProfileToLocal(
        profile: UserCloudProfile,
        forceFullAccess: Boolean = false
    ) {
        val studentEntityId = "user_${profile.userId}"
        val existing = dao.getStudentById(studentEntityId)
        val effectiveLevelOrder = profile.approvedLevelOrder.coerceIn(1, 7)
        val initials = computeInitials(profile.displayName)
        val updatedStudent = existing?.copy(
            name = profile.displayName,
            approvedLevelOrder = effectiveLevelOrder,
            avatarInitials = initials
        ) ?: StudentProfileEntity(
            id = studentEntityId,
            name = profile.displayName,
            groupName = batchLabelForLevel(effectiveLevelOrder),
            approvedLevelOrder = effectiveLevelOrder,
            requestedLevelOrder = null,
            levelRequestStatus = "NONE",
            parentName = "Naad Family Account",
            avatarInitials = initials,
            teacherNote = "Registered Naad learner profile."
        )
        dao.upsertStudent(updatedStudent)
        prefsStore.setActiveStudentId(studentEntityId)
        prefsStore.setDisplayName(profile.displayName)
        prefsStore.setRegisteredRole(profile.activeRole)
        prefsStore.setActiveRole(profile.activeRole)
        prefsStore.setThemePalette(profile.theme)
        prefsStore.setLanguage(profile.language)
        prefsStore.setShowRoman(profile.showRoman)
        prefsStore.setSaTonic(profile.saTonic)
    }

    suspend fun updateLocalDisplayName(displayName: String, userId: String?) {
        val cleanName = displayName.trim().take(80).ifBlank { return }
        prefsStore.setDisplayName(cleanName)
        val activeId = prefsStore.preferences.first().activeStudentId
        val candidateIds = listOfNotNull(
            activeId.takeIf { it.isNotBlank() },
            userId?.takeIf { it.isNotBlank() }?.let { "user_$it" },
            "stu_ananya"
        ).distinct()
        val updated = candidateIds.mapNotNull { id -> dao.getStudentById(id) }
        val initials = computeInitials(cleanName)
        updated.forEach { existing ->
            dao.upsertStudent(
                existing.copy(
                    name = cleanName,
                    avatarInitials = initials
                )
            )
        }
    }

    suspend fun updateLocalApprovedLevel(levelOrder: Int, userId: String?) {
        val cleanLevel = levelOrder.coerceIn(1, 7)
        val targetId = if (!userId.isNullOrBlank()) "user_$userId" else null
        val existing = (targetId?.let { dao.getStudentById(it) })
            ?: dao.getStudentById("stu_ananya")
        if (existing != null) {
            dao.upsertStudent(
                existing.copy(
                    approvedLevelOrder = cleanLevel,
                    groupName = batchLabelForLevel(cleanLevel)
                )
            )
        }
    }

    private fun computeInitials(displayName: String): String =
        displayName
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "NS" }

    private fun batchLabelForLevel(levelOrder: Int): String = when (levelOrder) {
        1, 2 -> "Prarambhik & Praveshika Batch"
        3, 4 -> "Madhyama Batch"
        else -> "Visharad Batch"
    }

    suspend fun updateStudentNote(itemId: String, note: String) {
        dao.updateStudentNote(itemId, note)
    }

    suspend fun saveRecording(recording: AudioRecordingEntity) {
        dao.upsertRecording(recording)
    }

    suspend fun deleteRecording(recording: AudioRecordingEntity) {
        dao.deleteRecordingById(recording.id)
        if (!recording.filePath.startsWith("content://")) {
            runCatching { File(recording.filePath).delete() }
        }
    }

    suspend fun saveRiyaazLog(log: RiyaazLogEntity) {
        dao.upsertRiyaazLog(log)
    }

    suspend fun saveRiyaazFeedback(log: RiyaazLogEntity, feedback: String) {
        dao.upsertRiyaazLog(log.copy(teacherFeedback = feedback, flaggedForAttention = false))
    }

    suspend fun attachHomeworkDraft(hw: HomeworkEntity, filePath: String, fileTitle: String) {
        if (hw.status == "REVIEWED") return
        dao.upsertHomework(hw.copy(draftRecordingPath = filePath, draftRecordingTitle = fileTitle))
    }

    suspend fun submitHomeworkFinal(hw: HomeworkEntity, studentNote: String) {
        if (hw.status == "REVIEWED") return
        dao.upsertHomework(
            hw.copy(
                status = "SUBMITTED",
                submittedRecordingPath = hw.draftRecordingPath ?: hw.submittedRecordingPath,
                submittedRecordingTitle = hw.draftRecordingTitle ?: hw.submittedRecordingTitle ?: "Vocal_Draft.m4a",
                studentNote = studentNote
            )
        )
    }

    suspend fun markHomeworkReviewed(hw: HomeworkEntity, feedback: String) {
        if (hw.status != "SUBMITTED") return
        dao.upsertHomework(hw.copy(status = "REVIEWED", teacherFeedback = feedback))
    }

    suspend fun createHomework(hw: HomeworkEntity) {
        dao.upsertHomework(hw)
    }

    suspend fun saveRiyaazRoutine(routine: RiyaazRoutineEntity) {
        dao.upsertRoutine(routine)
    }

    suspend fun deleteRiyaazRoutine(id: String) {
        dao.deleteRoutineById(id)
    }

    suspend fun saveRoleDraft(draft: RoleDraftEntity) {
        dao.upsertRoleDraft(draft)
    }

    suspend fun resolveLevelRequest(student: StudentProfileEntity, approve: Boolean) {
        val targetLevel = student.requestedLevelOrder ?: student.approvedLevelOrder
        val updated = if (approve) {
            student.copy(
                approvedLevelOrder = targetLevel.coerceIn(1, 7),
                requestedLevelOrder = null,
                levelRequestStatus = "APPROVED"
            )
        } else {
            student.copy(
                requestedLevelOrder = null,
                levelRequestStatus = "DECLINED"
            )
        }
        dao.upsertStudent(updated)
    }

    suspend fun updateStudentTeacherNote(student: StudentProfileEntity, note: String) {
        dao.upsertStudent(student.copy(teacherNote = note))
    }

    suspend fun addAssessment(assessment: AssessmentEntity) {
        dao.upsertAssessment(assessment)
    }

    suspend fun savePreloadedQuizAttempt(
        studentId: String,
        quizId: String,
        score: Int,
        questionCount: Int,
        answersJson: String = ""
    ) {
        dao.upsertQuizAttempt(
            QuizAttemptEntity(
                id = "pq_${quizId}_${System.currentTimeMillis()}",
                studentId = studentId,
                category = quizId,
                difficulty = "PRELOADED",
                questionCount = questionCount,
                score = score,
                questionsJson = answersJson,
                isTeacherApproved = false,
                assignedByTeacher = false,
                createdAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun upsertCurriculumItem(item: CurriculumItemEntity) {
        dao.upsertCurriculumItem(item)
    }

    fun observeSharedCurriculum(): Flow<List<CurriculumItemEntity>> =
        sharedCurriculumRepo.observeSharedCurriculum()

    suspend fun mergeSharedCurriculumItems(items: List<CurriculumItemEntity>) {
        items.forEach { cloudItem ->
            val existing = dao.getCurriculumById(cloudItem.id)
            val shouldApply = existing == null ||
                existing.contentSource == "SEED" ||
                cloudItem.contentVersion > existing.contentVersion ||
                (cloudItem.contentVersion == existing.contentVersion && cloudItem.updatedAtMs >= existing.updatedAtMs)
            if (shouldApply) {
                dao.upsertCurriculumItem(
                    cloudItem.copy(
                        studentNote = existing?.studentNote.orEmpty(),
                        contentSource = "CLOUD"
                    )
                )
            }
        }
        prefsStore.setLastCurriculumSyncMs(System.currentTimeMillis())
    }

    suspend fun publishSharedCurriculumItem(item: CurriculumItemEntity): Result<Unit> =
        sharedCurriculumRepo.publishItem(item)

    suspend fun deleteSharedCurriculumItem(itemId: String): Result<Unit> =
        sharedCurriculumRepo.deleteItem(itemId)

    fun observeServerAppConfig(): Flow<ServerAppConfig?> =
        appConfigRepo.observeAppConfig()

    suspend fun cacheServerAppConfig(config: ServerAppConfig) =
        prefsStore.cacheServerConfig(config)

    suspend fun saveServerAppConfig(config: ServerAppConfig): Result<ServerAppConfig> =
        appConfigRepo.saveAppConfig(config)

    suspend fun submitToPublicReview(submission: PublicSubmissionEntity) {
        dao.upsertPublicSubmission(submission)
    }

    suspend fun reviewPublicSubmission(submission: PublicSubmissionEntity, approve: Boolean, note: String) {
        dao.upsertPublicSubmission(
            submission.copy(
                status = if (approve) "APPROVED" else "RETURNED",
                reviewerNote = note
            )
        )
    }

    suspend fun generateGroundedQuiz(
        category: QuizCategory,
        difficulty: QuizDifficulty,
        questionCount: Int,
        approvedLevelOrder: Int,
        language: NaadLanguage,
        authorizedSources: List<CurriculumItemEntity>
    ): Result<List<GroundedQuizQuestion>> {
        return quizAiService.generateGroundedQuiz(
            category = category,
            difficulty = difficulty,
            questionCount = questionCount,
            approvedLevelOrder = approvedLevelOrder,
            language = language,
            authorizedSources = authorizedSources
        )
    }

    suspend fun saveQuizAttempt(
        studentId: String,
        category: QuizCategory,
        difficulty: QuizDifficulty,
        questions: List<GroundedQuizQuestion>,
        score: Int,
        assignedByTeacher: Boolean,
        isTeacherApproved: Boolean
    ) {
        val arr = JSONArray()
        for (q in questions) {
            arr.put(
                JSONObject().apply {
                    put("id", q.id)
                    put("question", q.question)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("explanation", q.explanation)
                    put("sourceId", q.sourceId)
                    put("sourceCitation", q.sourceCitation)
                    put("playableSwaraTokens", q.playableSwaraTokens)
                }
            )
        }
        val attempt = QuizAttemptEntity(
            id = "quiz_${System.currentTimeMillis()}",
            studentId = studentId,
            category = category.name,
            difficulty = difficulty.name,
            questionCount = questions.size,
            score = score,
            questionsJson = arr.toString(),
            isTeacherApproved = isTeacherApproved,
            assignedByTeacher = assignedByTeacher,
            createdAtMs = System.currentTimeMillis()
        )
        dao.upsertQuizAttempt(attempt)
    }

    suspend fun backupToCloud(
        prefs: NaadUserPreferences,
        approvedLevelOrder: Int,
        riyaazLogs: List<RiyaazLogEntity>,
        homeworkList: List<HomeworkEntity>,
        quizAttempts: List<QuizAttemptEntity>
    ): Result<Int> {
        val res = cloudBackupRepo.backupWorkspaceToCloud(
            prefs = prefs,
            approvedLevelOrder = approvedLevelOrder,
            riyaazLogs = riyaazLogs,
            homeworkList = homeworkList,
            quizAttempts = quizAttempts
        )
        if (res.isSuccess) {
            prefsStore.setLastBackupEpochMs(System.currentTimeMillis())
        }
        return res
    }

    suspend fun restoreFromCloud(): Result<RestoredBackupData> {
        val res = cloudBackupRepo.restoreFromCloud()
        res.onSuccess { restored ->
            restored.themeName?.let { name ->
                NaadThemePalette.entries.firstOrNull { it.name == name }?.let {
                    prefsStore.setThemePalette(it)
                }
            }
            restored.languageCode?.let { code ->
                prefsStore.setLanguage(NaadLanguage.fromName(code))
            }
            restored.showRoman?.let { prefsStore.setShowRoman(it) }
            restored.saTonicName?.let { prefsStore.setSaTonic(SaTonic.fromName(it)) }
        }
        return res
    }
}

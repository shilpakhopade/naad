package com.example.data

import com.example.auth.SHILPA_EMAIL
import com.example.auth.isGuruAdminEmail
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
            dao.insertPublicSubmissions(NaadSeedData.buildSeedPublicSubmissions(now))
            prefsStore.markMigratedKhopadeRosterV1()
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
            if (!prefsStore.hasMigratedKhopadeRosterV1()) {
                dao.deleteStudentsByIds(listOf("stu_ananya", "stu_aarav", "stu_meera"))
                dao.deleteHomeworkByIds(listOf("hw_1", "hw_2", "hw_3", "hw_4"))
                dao.deleteRiyaazLogsByIds(listOf("log_1", "log_2", "log_3"))
                dao.deleteAssessmentsByIds(listOf("asmt_3"))
                dao.deleteRoutineById("rt_stu_5")
                dao.deleteRoutineById("rt_grp_2")
                NaadSeedData.students.forEach { stu ->
                    if (dao.getStudentById(stu.id) == null) {
                        dao.upsertStudent(stu)
                    }
                }
                val currentPrefs = prefsStore.preferences.first()
                if (currentPrefs.activeStudentId in setOf("stu_ananya", "stu_aarav", "stu_meera")) {
                    prefsStore.setActiveStudentId("stu_shilpa")
                }
                if (currentPrefs.activeParentChildId in setOf("stu_ananya", "stu_aarav", "stu_meera", "stu_shilpa")) {
                    prefsStore.setActiveParentChildId("stu_aarna")
                }
                prefsStore.markMigratedKhopadeRosterV1()
            }
            // Remove legacy dummy public submission records and studio placeholder parent name
            dao.deletePublicSubmissionsByIds(listOf("pub_1", "pub_2"))
            val shilpaRow = dao.getStudentById("stu_shilpa")
            if (shilpaRow != null && shilpaRow.parentName == "Naadaguru Studio") {
                dao.upsertStudent(shilpaRow.copy(parentName = ""))
            }
            val latestPrefs = prefsStore.preferences.first()
            if (latestPrefs.activeParentChildId == "stu_shilpa") {
                prefsStore.setActiveParentChildId("stu_aarna")
            }
            // Ensure preloaded practice plans exist for all 7 levels without overwriting teacher customizations
            val existingRoutineIds = dao.observeAllRoutines().first().map { it.id }.toSet()
            val missingPreloadedRoutines = NaadSeedData.routines.filter { it.id !in existingRoutineIds }
            if (missingPreloadedRoutines.isNotEmpty()) {
                dao.insertRoutines(missingPreloadedRoutines)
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
        forceFullAccess: Boolean = false,
        email: String = ""
    ) {
        val normalizedEmail = email.trim().lowercase()
        val userStudentId = "user_${profile.userId}"
        if (isGuruAdminEmail(normalizedEmail)) {
            // Naad Guru holds only TEACHER/ADMIN profiles — never add them as a student row.
            dao.deleteStudentsByIds(listOf(userStudentId))
        } else {
            val emailMatch = normalizedEmail.takeIf { it.isNotBlank() }?.let { dao.getStudentByEmail(it) }
            val existing = emailMatch ?: dao.getStudentById(userStudentId)
            val effectiveLevelOrder = if (emailMatch != null) {
                emailMatch.approvedLevelOrder.coerceIn(1, 7)
            } else {
                profile.approvedLevelOrder.coerceIn(1, 7)
            }
            val resolvedName = profile.displayName.ifBlank { existing?.name.orEmpty() }
            val initials = computeInitials(resolvedName)
            val updatedStudent = existing?.copy(
                name = resolvedName,
                approvedLevelOrder = effectiveLevelOrder,
                avatarInitials = initials,
                groupName = ""
            ) ?: StudentProfileEntity(
                id = userStudentId,
                name = resolvedName,
                groupName = "",
                approvedLevelOrder = effectiveLevelOrder,
                requestedLevelOrder = null,
                levelRequestStatus = "NONE",
                parentName = "",
                avatarInitials = initials,
                teacherNote = "Registered Naad learner profile.",
                email = normalizedEmail
            )
            dao.upsertStudent(updatedStudent)
            if (emailMatch != null && emailMatch.id != userStudentId) {
                dao.deleteStudentsByIds(listOf(userStudentId))
            }
            prefsStore.setActiveStudentId(updatedStudent.id)
            if (normalizedEmail == SHILPA_EMAIL) {
                val currentParentChild = prefsStore.preferences.first().activeParentChildId
                if (currentParentChild !in setOf("stu_aarna", "stu_saanvi")) {
                    prefsStore.setActiveParentChildId("stu_aarna")
                }
            }
        }
        prefsStore.setDisplayName(profile.displayName)
        prefsStore.setRegisteredRole(profile.activeRole)
        prefsStore.setActiveRole(profile.activeRole)
        prefsStore.setThemePalette(profile.theme)
        prefsStore.setLanguage(profile.language)
        prefsStore.setShowRoman(profile.showRoman)
        prefsStore.setSaTonic(profile.saTonic)
    }

    suspend fun updateLocalDisplayName(
        displayName: String,
        userId: String?,
        email: String = ""
    ) {
        val cleanName = displayName.trim().take(80).ifBlank { return }
        prefsStore.setDisplayName(cleanName)
        if (isGuruAdminEmail(email)) return
        val activeId = prefsStore.preferences.first().activeStudentId
        val emailMatch = email.trim().takeIf { it.isNotBlank() }?.let { dao.getStudentByEmail(it) }
        val candidateIds = listOfNotNull(
            emailMatch?.id,
            activeId.takeIf { it.isNotBlank() },
            userId?.takeIf { it.isNotBlank() }?.let { "user_$it" }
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
            ?: dao.getStudentById("stu_shilpa")
        if (existing != null) {
            dao.upsertStudent(
                existing.copy(
                    approvedLevelOrder = cleanLevel,
                    groupName = ""
                )
            )
        }
    }

    suspend fun linkStudentToTeacher(
        studentId: String?,
        studentName: String,
        studentEmail: String,
        teacherEmail: String,
        teacherName: String,
        suggestedLevelOrder: Int? = null
    ): StudentProfileEntity {
        val cleanTeacherEmail = teacherEmail.trim().lowercase()
        val cleanTeacherName = teacherName.trim()
        val cleanStudentEmail = studentEmail.trim()
        val cleanStudentName = studentName.trim().ifBlank {
            cleanStudentEmail.substringBefore("@").ifBlank { "Naad Student" }
        }
        val existing = studentId?.takeIf { it.isNotBlank() }?.let { dao.getStudentById(it) }
            ?: cleanStudentEmail.takeIf { it.isNotBlank() }?.let { dao.getStudentByEmail(it) }
        val resolvedLevel = suggestedLevelOrder?.coerceIn(1, 7)
            ?: existing?.approvedLevelOrder
            ?: 1
        val guruLabel = if (cleanTeacherName.isNotBlank() && !cleanTeacherName.equals(cleanTeacherEmail, ignoreCase = true)) {
            "$cleanTeacherName ($cleanTeacherEmail)"
        } else {
            cleanTeacherEmail
        }
        val updated = existing?.copy(
            name = cleanStudentName.ifBlank { existing.name },
            email = cleanStudentEmail.ifBlank { existing.email },
            teacherEmail = cleanTeacherEmail,
            groupName = "",
            approvedLevelOrder = resolvedLevel,
            avatarInitials = computeInitials(cleanStudentName.ifBlank { existing.name }),
            teacherNote = if (existing.teacherNote.isBlank() || existing.teacherNote.startsWith("Registered") || existing.teacherNote.startsWith("Joined")) {
                "Joined via QR invite ($guruLabel)."
            } else {
                existing.teacherNote
            }
        ) ?: StudentProfileEntity(
            id = studentId?.takeIf { it.isNotBlank() } ?: "stu_${System.currentTimeMillis()}",
            name = cleanStudentName,
            groupName = "",
            approvedLevelOrder = resolvedLevel,
            requestedLevelOrder = null,
            levelRequestStatus = "NONE",
            parentName = "Naad Student",
            avatarInitials = computeInitials(cleanStudentName),
            teacherNote = "Joined via QR invite ($guruLabel).",
            email = cleanStudentEmail,
            teacherEmail = cleanTeacherEmail
        )
        dao.upsertStudent(updated)
        prefsStore.setActiveStudentId(updated.id)
        return updated
    }

    private fun computeInitials(displayName: String): String =
        displayName
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "NS" }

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

    suspend fun markHomeworkSubmittedExternally(
        hw: HomeworkEntity,
        channel: String,
        note: String
    ) {
        if (hw.status == "REVIEWED") return
        val cleanChannel = channel.trim().ifBlank { "WhatsApp" }
        val cleanNote = note.trim().ifBlank { "Submitted via $cleanChannel (marked by Guru)" }
        dao.upsertHomework(
            hw.copy(
                status = "SUBMITTED",
                submittedRecordingTitle = hw.submittedRecordingTitle ?: "Submitted via $cleanChannel",
                studentNote = cleanNote
            )
        )
    }

    suspend fun attachDriveHomeworkSubmission(
        hw: HomeworkEntity,
        localFilePath: String?,
        fileTitle: String,
        note: String
    ) {
        if (hw.status == "REVIEWED") return
        val cleanTitle = fileTitle.trim().ifBlank { "Google Drive Submission" }
        val cleanNote = note.trim().ifBlank { "Synced from Google Drive: $cleanTitle" }
        dao.upsertHomework(
            hw.copy(
                status = "SUBMITTED",
                submittedRecordingPath = localFilePath?.takeIf { it.isNotBlank() } ?: hw.submittedRecordingPath,
                submittedRecordingTitle = cleanTitle,
                studentNote = cleanNote
            )
        )
    }

    suspend fun markHomeworkReviewed(hw: HomeworkEntity, feedback: String) {
        if (hw.status != "SUBMITTED" && hw.status != "REVIEWED") return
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

    suspend fun updateStudentDriveFolder(
        student: StudentProfileEntity,
        folderId: String,
        folderName: String
    ) {
        dao.upsertStudent(
            student.copy(
                driveFolderId = folderId.trim(),
                driveFolderName = folderName.trim()
            )
        )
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

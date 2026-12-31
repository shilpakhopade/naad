package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NaadDao {
    @Query("SELECT * FROM abgmv_levels ORDER BY levelOrder ASC")
    fun observeLevels(): Flow<List<AbgmvLevelEntity>>

    @Query("SELECT COUNT(*) FROM abgmv_levels")
    suspend fun countLevels(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLevels(levels: List<AbgmvLevelEntity>)

    @Query("SELECT * FROM curriculum_items ORDER BY levelOrder ASC, pillar ASC, titleEn ASC")
    fun observeAllCurriculum(): Flow<List<CurriculumItemEntity>>

    @Query("SELECT * FROM curriculum_items WHERE levelOrder <= :maxLevelOrder ORDER BY levelOrder ASC, pillar ASC")
    fun observeCurriculumUpToLevel(maxLevelOrder: Int): Flow<List<CurriculumItemEntity>>

    @Query("SELECT * FROM curriculum_items WHERE id = :id")
    suspend fun getCurriculumById(id: String): CurriculumItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurriculumItems(items: List<CurriculumItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCurriculumItem(item: CurriculumItemEntity)

    @Query("DELETE FROM curriculum_items WHERE id IN (:ids) AND contentSource = 'SEED'")
    suspend fun deleteSeedCurriculumItems(ids: List<String>)

    @Query("UPDATE curriculum_items SET studentNote = :note WHERE id = :id")
    suspend fun updateStudentNote(id: String, note: String)

    @Query("SELECT * FROM student_profiles ORDER BY approvedLevelOrder ASC, name ASC")
    fun observeStudents(): Flow<List<StudentProfileEntity>>

    @Query("SELECT * FROM student_profiles WHERE id = :id")
    fun observeStudentById(id: String): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profiles WHERE id = :id")
    suspend fun getStudentById(id: String): StudentProfileEntity?

    @Query("SELECT * FROM student_profiles WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getStudentByEmail(email: String): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<StudentProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(student: StudentProfileEntity)

    @Query("DELETE FROM student_profiles WHERE id IN (:ids)")
    suspend fun deleteStudentsByIds(ids: List<String>)

    @Query("SELECT * FROM riyaaz_routines ORDER BY dayOfWeek ASC")
    fun observeAllRoutines(): Flow<List<RiyaazRoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(routines: List<RiyaazRoutineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: RiyaazRoutineEntity)

    @Query("DELETE FROM riyaaz_routines WHERE id = :id")
    suspend fun deleteRoutineById(id: String)

    @Query("SELECT * FROM riyaaz_logs ORDER BY createdAtMs DESC")
    fun observeAllRiyaazLogs(): Flow<List<RiyaazLogEntity>>

    @Query("SELECT * FROM riyaaz_logs WHERE studentId = :studentId ORDER BY createdAtMs DESC")
    fun observeRiyaazLogsForStudent(studentId: String): Flow<List<RiyaazLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRiyaazLogs(logs: List<RiyaazLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRiyaazLog(log: RiyaazLogEntity)

    @Query("DELETE FROM riyaaz_logs WHERE id IN (:ids)")
    suspend fun deleteRiyaazLogsByIds(ids: List<String>)

    @Query("SELECT * FROM homework_items ORDER BY createdAtMs DESC")
    fun observeAllHomework(): Flow<List<HomeworkEntity>>

    @Query("SELECT * FROM homework_items WHERE studentId = :studentId ORDER BY createdAtMs DESC")
    fun observeHomeworkForStudent(studentId: String): Flow<List<HomeworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(items: List<HomeworkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHomework(item: HomeworkEntity)

    @Query("DELETE FROM homework_items WHERE id IN (:ids)")
    suspend fun deleteHomeworkByIds(ids: List<String>)

    @Query("SELECT * FROM assessments ORDER BY dateIso DESC")
    fun observeAllAssessments(): Flow<List<AssessmentEntity>>

    @Query("SELECT * FROM assessments WHERE studentId = :studentId ORDER BY dateIso DESC")
    fun observeAssessmentsForStudent(studentId: String): Flow<List<AssessmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessments(items: List<AssessmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssessment(item: AssessmentEntity)

    @Query("DELETE FROM assessments WHERE id IN (:ids)")
    suspend fun deleteAssessmentsByIds(ids: List<String>)

    @Query("DELETE FROM assessments WHERE origin = 'OFFICIAL_ABGMV_RECORD'")
    suspend fun deleteOfficialAbgmvAssessments()

    @Query("SELECT * FROM quiz_attempts ORDER BY createdAtMs DESC")
    fun observeAllQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Query("SELECT * FROM quiz_attempts WHERE studentId = :studentId ORDER BY createdAtMs DESC")
    fun observeQuizAttemptsForStudent(studentId: String): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempts(items: List<QuizAttemptEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuizAttempt(item: QuizAttemptEntity)

    @Query("SELECT * FROM audio_recordings ORDER BY createdAtMs DESC")
    fun observeAllRecordings(): Flow<List<AudioRecordingEntity>>

    @Query("SELECT * FROM audio_recordings WHERE studentId = :studentId ORDER BY createdAtMs DESC")
    fun observeRecordingsForStudent(studentId: String): Flow<List<AudioRecordingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecordings(items: List<AudioRecordingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecording(item: AudioRecordingEntity)

    @Query("DELETE FROM audio_recordings WHERE id = :id")
    suspend fun deleteRecordingById(id: String)

    @Query("SELECT * FROM role_drafts WHERE roleName = :roleName")
    fun observeDraftsForRole(roleName: String): Flow<List<RoleDraftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoleDraft(draft: RoleDraftEntity)

    @Query("DELETE FROM role_drafts WHERE roleKey = :roleKey")
    suspend fun deleteRoleDraft(roleKey: String)

    @Query("SELECT * FROM public_submissions ORDER BY createdAtMs DESC")
    fun observePublicSubmissions(): Flow<List<PublicSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPublicSubmissions(items: List<PublicSubmissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPublicSubmission(item: PublicSubmissionEntity)

    @Query("DELETE FROM public_submissions WHERE id IN (:ids)")
    suspend fun deletePublicSubmissionsByIds(ids: List<String>)
}

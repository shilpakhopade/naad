package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.R
import com.example.auth.isVerifiedNaadAdmin
import com.example.data.local.HomeworkEntity
import com.example.data.local.NaadUserPreferences
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RiyaazLogEntity
import com.example.model.NaadLanguage
import com.example.model.NaadThemePalette
import com.example.model.SaTonic
import com.example.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = FirebaseAuth.getInstance().currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

data class UserCloudProfile(
    val userId: String,
    val displayName: String,
    val activeRole: UserRole,
    val theme: NaadThemePalette,
    val language: NaadLanguage,
    val showRoman: Boolean,
    val saTonic: SaTonic,
    val approvedLevelOrder: Int
)

data class RestoredBackupData(
    val themeName: String?,
    val languageCode: String?,
    val showRoman: Boolean?,
    val saTonicName: String?,
    val syncedRecordCount: Int
)

class NaadCloudBackupRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google first.")
    }

    suspend fun fetchUserProfile(userId: String): Result<UserCloudProfile?> {
        val currentUser = auth.currentUser ?: return Result.failure(
            IllegalStateException("Please sign in with Google first.")
        )
        if (currentUser.uid != userId) {
            return Result.failure(IllegalStateException("Signed-in account mismatch."))
        }
        val userDocRef = db.collection("users").document(userId)
        return try {
            val snap = userDocRef.get().await()
            if (!snap.exists()) {
                return Result.success(null)
            }
            val rawRole = snap.getString("activeRole") ?: UserRole.STUDENT.name
            val parsedRole = UserRole.entries.firstOrNull { it.name == rawRole } ?: UserRole.STUDENT
            val safeRole = if (parsedRole == UserRole.ADMIN && !currentUser.isVerifiedNaadAdmin()) {
                UserRole.STUDENT
            } else {
                parsedRole
            }
            val theme = NaadThemePalette.entries.firstOrNull {
                it.name == snap.getString("theme")
            } ?: NaadThemePalette.ROYAL_PURPLE_GOLD
            val language = NaadLanguage.fromName(snap.getString("language"))
            val showRoman = snap.getBoolean("showRoman") ?: false
            val saTonic = SaTonic.fromName(snap.getString("saTonic") ?: SaTonic.G_SHARP.firestoreSymbol)
            val approvedLevel = (snap.getLong("approvedLevelOrder") ?: 1L).toInt().coerceIn(1, 7)
            val displayName = (snap.getString("displayName") ?: currentUser.displayName ?: "Naad Student")
                .trim()
                .take(80)
                .ifBlank { "Naad Student" }

            Result.success(
                UserCloudProfile(
                    userId = userId,
                    displayName = displayName,
                    activeRole = safeRole,
                    theme = theme,
                    language = language,
                    showRoman = showRoman,
                    saTonic = saTonic,
                    approvedLevelOrder = approvedLevel
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, userDocRef.path)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateOnboardedProfile(
        displayName: String,
        role: UserRole,
        approvedLevelOrder: Int,
        prefs: NaadUserPreferences
    ): Result<UserCloudProfile> {
        val currentUser = auth.currentUser ?: return Result.failure(
            IllegalStateException("Please sign in with Google first.")
        )
        val currentUid = currentUser.uid
        val userDocRef = db.collection("users").document(currentUid)
        val safeRole = if (role == UserRole.ADMIN && !currentUser.isVerifiedNaadAdmin()) {
            UserRole.STUDENT
        } else {
            role
        }
        val cleanName = displayName.trim().take(80)
            .ifBlank { currentUser.displayName?.trim()?.take(80).orEmpty() }
            .ifBlank { "Naad Student" }
        val cleanLevel = approvedLevelOrder.coerceIn(1, 7)

        return try {
            val existing = userDocRef.get().await()
            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to currentUid,
                    "displayName" to cleanName,
                    "activeRole" to safeRole.name,
                    "theme" to prefs.themePalette.name,
                    "language" to prefs.language.name,
                    "showRoman" to prefs.showRomanTransliteration,
                    "saTonic" to prefs.saTonic.firestoreSymbol,
                    "approvedLevelOrder" to cleanLevel,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to cleanName,
                    "activeRole" to safeRole.name,
                    "theme" to prefs.themePalette.name,
                    "language" to prefs.language.name,
                    "showRoman" to prefs.showRomanTransliteration,
                    "saTonic" to prefs.saTonic.firestoreSymbol,
                    "approvedLevelOrder" to cleanLevel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.update(updatePayload).await()
            }
            Result.success(
                UserCloudProfile(
                    userId = currentUid,
                    displayName = cleanName,
                    activeRole = safeRole,
                    theme = prefs.themePalette,
                    language = prefs.language,
                    showRoman = prefs.showRomanTransliteration,
                    saTonic = prefs.saTonic,
                    approvedLevelOrder = cleanLevel
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocRef.path)
            Result.failure(e)
        }
    }

    suspend fun backupWorkspaceToCloud(
        prefs: NaadUserPreferences,
        approvedLevelOrder: Int,
        riyaazLogs: List<RiyaazLogEntity>,
        homeworkList: List<HomeworkEntity>,
        quizAttempts: List<QuizAttemptEntity>
    ): Result<Int> {
        val currentUser = auth.currentUser ?: return Result.failure(
            IllegalStateException("Please sign in with Google first.")
        )
        val currentUid = currentUser.uid
        val userDocRef = db.collection("users").document(currentUid)
        return try {
            requireUserId()
            val safeRole = if (prefs.activeRole == UserRole.ADMIN && !currentUser.isVerifiedNaadAdmin()) {
                UserRole.STUDENT
            } else {
                prefs.activeRole
            }
            val displayName = currentUser.displayName?.trim()?.take(80)?.ifBlank { "Naad Student" }
                ?: "Naad Student"

            val existingProfile = userDocRef.get().await()
            val resolvedName = existingProfile.getString("displayName")
                ?.trim()?.take(80)?.ifBlank { displayName } ?: displayName
            if (!existingProfile.exists()) {
                val createPayload = mapOf(
                    "userId" to currentUid,
                    "displayName" to resolvedName,
                    "activeRole" to safeRole.name,
                    "theme" to prefs.themePalette.name,
                    "language" to prefs.language.name,
                    "showRoman" to prefs.showRomanTransliteration,
                    "saTonic" to prefs.saTonic.firestoreSymbol,
                    "approvedLevelOrder" to approvedLevelOrder.coerceIn(1, 7),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to resolvedName,
                    "activeRole" to safeRole.name,
                    "theme" to prefs.themePalette.name,
                    "language" to prefs.language.name,
                    "showRoman" to prefs.showRomanTransliteration,
                    "saTonic" to prefs.saTonic.firestoreSymbol,
                    "approvedLevelOrder" to approvedLevelOrder.coerceIn(1, 7),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.update(updatePayload).await()
            }

            var syncedCount = 0
            val recordsRef = userDocRef.collection("backupRecords")

            for (log in riyaazLogs.take(40)) {
                val docId = sanitizeDocId("riyaaz_${log.id}")
                val existingDoc = recordsRef.document(docId).get().await()
                if (!existingDoc.exists()) {
                    recordsRef.document(docId).set(
                        mapOf(
                            "userId" to currentUid,
                            "recordType" to "RIYAAZ_LOG",
                            "recordKey" to docId,
                            "roleScope" to "STUDENT",
                            "title" to log.routineTitle.take(200),
                            "summary" to log.notes.ifBlank { log.dateIso }.take(1000),
                            "status" to "LOGGED",
                            "numericValue" to log.loggedSeconds.coerceIn(0, 1_000_000),
                            "secondaryText" to log.teacherFeedback.take(2000),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        ).filterValues { it != null }
                    ).await()
                } else {
                    recordsRef.document(docId).update(
                        mapOf(
                            "recordType" to "RIYAAZ_LOG",
                            "title" to log.routineTitle.take(200),
                            "summary" to log.notes.ifBlank { log.dateIso }.take(1000),
                            "status" to "LOGGED",
                            "numericValue" to log.loggedSeconds.coerceIn(0, 1_000_000),
                            "secondaryText" to log.teacherFeedback.take(2000),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                syncedCount++
            }

            for (hw in homeworkList.take(30)) {
                val docId = sanitizeDocId("hw_${hw.id}")
                val existingDoc = recordsRef.document(docId).get().await()
                if (!existingDoc.exists()) {
                    recordsRef.document(docId).set(
                        mapOf(
                            "userId" to currentUid,
                            "recordType" to "HOMEWORK",
                            "recordKey" to docId,
                            "roleScope" to "STUDENT",
                            "title" to hw.title.take(200),
                            "summary" to hw.teacherFeedback.ifBlank { hw.instructions }.take(1000),
                            "status" to hw.status.take(40),
                            "numericValue" to 1,
                            "secondaryText" to hw.studentNote.take(2000),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    recordsRef.document(docId).update(
                        mapOf(
                            "recordType" to "HOMEWORK",
                            "title" to hw.title.take(200),
                            "summary" to hw.teacherFeedback.ifBlank { hw.instructions }.take(1000),
                            "status" to hw.status.take(40),
                            "numericValue" to 1,
                            "secondaryText" to hw.studentNote.take(2000),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                syncedCount++
            }

            for (quiz in quizAttempts.take(25)) {
                val docId = sanitizeDocId("quiz_${quiz.id}")
                val existingDoc = recordsRef.document(docId).get().await()
                if (!existingDoc.exists()) {
                    recordsRef.document(docId).set(
                        mapOf(
                            "userId" to currentUid,
                            "recordType" to "QUIZ_ATTEMPT",
                            "recordKey" to docId,
                            "roleScope" to "STUDENT",
                            "title" to "${quiz.category} (${quiz.difficulty})".take(200),
                            "summary" to "Score: ${quiz.score}/${quiz.questionCount}".take(1000),
                            "status" to if (quiz.assignedByTeacher) "ASSIGNED" else "PRACTICE",
                            "numericValue" to quiz.score.coerceIn(0, 1_000_000),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                syncedCount++
            }

            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocRef.path)
            Result.failure(e)
        }
    }

    suspend fun restoreFromCloud(): Result<RestoredBackupData> {
        val currentUid = auth.currentUser?.uid ?: return Result.failure(
            IllegalStateException("Please sign in with Google first.")
        )
        val userDocRef = db.collection("users").document(currentUid)
        return try {
            requireUserId()
            val profileSnap = userDocRef.get().await()
            val recordsSnap = userDocRef.collection("backupRecords").get().await()
            Result.success(
                RestoredBackupData(
                    themeName = profileSnap.getString("theme"),
                    languageCode = profileSnap.getString("language"),
                    showRoman = profileSnap.getBoolean("showRoman"),
                    saTonicName = profileSnap.getString("saTonic"),
                    syncedRecordCount = recordsSnap.size()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, userDocRef.path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "rec" }
}

package com.example.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.ServerAppConfig
import com.example.model.SaTonic
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class AppConfigDoc(
    @DocumentId val id: String = "",
    val updatedByUid: String = "",
    val curriculumVersion: Int = 1,
    val featuredRaagId: String = "",
    val announcement: String = "",
    val activeExamTerm: String = "",
    val defaultSaTonic: String = SaTonic.G_SHARP.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

class NaadAppConfigRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth
    private val docPath = "appConfig/global"

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google as admin to update server variables.")
        }
        return uid
    }

    fun observeAppConfig(): Flow<ServerAppConfig?> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            close()
            return@callbackFlow
        }

        val registration = db.collection("appConfig")
            .document("global")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.GET, docPath)
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot == null || !snapshot.exists()) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val data = snapshot.toObject(
                    AppConfigDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (data == null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val safeTonic = fromFirestoreSymbol(data.defaultSaTonic).name
                val updatedMs = data.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                trySend(
                    ServerAppConfig(
                        curriculumVersion = data.curriculumVersion.coerceAtLeast(1),
                        featuredRaagId = data.featuredRaagId,
                        announcement = data.announcement,
                        activeExamTerm = data.activeExamTerm,
                        defaultSaTonic = safeTonic,
                        lastSyncedMs = updatedMs
                    )
                )
            }

        awaitClose {
            registration.remove()
        }
    }

    suspend fun saveAppConfig(config: ServerAppConfig): Result<ServerAppConfig> {
        val docRef = db.collection("appConfig").document("global")
        return try {
            val uid = requireUserId()
            val safeVersion = config.curriculumVersion.coerceIn(1, 1_000_000)
            val safeFeatured = config.featuredRaagId.trim().take(120)
            val safeAnnouncement = config.announcement.trim().take(500)
            val safeExamTerm = config.activeExamTerm.trim().take(120)
            val safeTonicEnum = fromFirestoreSymbol(config.defaultSaTonic)
            val safeTonicSymbol = toFirestoreSymbol(safeTonicEnum)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createMap = mapOf(
                    "updatedByUid" to uid,
                    "curriculumVersion" to safeVersion,
                    "featuredRaagId" to safeFeatured,
                    "announcement" to safeAnnouncement,
                    "activeExamTerm" to safeExamTerm,
                    "defaultSaTonic" to safeTonicSymbol,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "updatedByUid" to uid,
                    "curriculumVersion" to safeVersion,
                    "featuredRaagId" to safeFeatured,
                    "announcement" to safeAnnouncement,
                    "activeExamTerm" to safeExamTerm,
                    "defaultSaTonic" to safeTonicSymbol,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            }
            Result.success(
                config.copy(
                    curriculumVersion = safeVersion,
                    featuredRaagId = safeFeatured,
                    announcement = safeAnnouncement,
                    activeExamTerm = safeExamTerm,
                    defaultSaTonic = safeTonicEnum.name,
                    lastSyncedMs = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun toFirestoreSymbol(tonic: SaTonic): String = when (tonic) {
        SaTonic.C -> "C"
        SaTonic.C_SHARP -> "C#"
        SaTonic.D -> "D"
        SaTonic.D_SHARP -> "D#"
        SaTonic.E -> "E"
        SaTonic.F -> "F"
        SaTonic.F_SHARP -> "F#"
        SaTonic.G -> "G"
        SaTonic.G_SHARP -> "G#"
        SaTonic.A -> "A"
        SaTonic.A_SHARP -> "A#"
        SaTonic.B -> "B"
    }

    private fun fromFirestoreSymbol(raw: String): SaTonic = when (raw.trim()) {
        "C#" -> SaTonic.C_SHARP
        "D#" -> SaTonic.D_SHARP
        "F#" -> SaTonic.F_SHARP
        "G#" -> SaTonic.G_SHARP
        "A#" -> SaTonic.A_SHARP
        else -> SaTonic.fromName(raw)
    }
}

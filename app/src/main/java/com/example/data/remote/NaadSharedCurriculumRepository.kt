package com.example.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.CurriculumTranslationsCodec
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
data class SharedCurriculumDoc(
    @DocumentId val id: String = "",
    val createdByUid: String = "",
    val levelOrder: Int = 1,
    val pillar: String = "RAAG",
    val subType: String = "CONCEPT",
    val raagOrTopic: String = "",
    val thaatOrGroup: String = "",
    val sourceId: String = "",
    val sourceCitation: String = "",
    val titleEn: String = "",
    val titleMr: String = "",
    val bodyEn: String = "",
    val bodyMr: String = "",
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
    val sharingTier: String = "OFFICIAL",
    val createdByRole: String = "ADMIN",
    val contentVersion: Int = 1,
    val contentStatus: String = "ACTIVE",
    val compositionsJson: String = "",
    val translationsJson: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

class NaadSharedCurriculumRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth
    private val collectionPath = "sharedCurriculum"

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to sync the shared library.")
        }
        return uid
    }

    fun observeSharedCurriculum(): Flow<List<CurriculumItemEntity>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            close()
            return@callbackFlow
        }

        val registration = db.collection(collectionPath)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, collectionPath)
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val data = doc.toObject(
                        SharedCurriculumDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: return@mapNotNull null
                    val id = data.id.ifBlank { doc.id }
                    val safeStatus = data.contentStatus.takeIf {
                        it in setOf("ACTIVE", "HIDDEN", "DELETED")
                    } ?: "ACTIVE"
                    CurriculumItemEntity(
                        id = id,
                        levelOrder = data.levelOrder.coerceIn(1, 7),
                        pillar = data.pillar,
                        subType = data.subType,
                        raagOrTopic = data.raagOrTopic.ifBlank { data.titleEn },
                        thaatOrGroup = data.thaatOrGroup,
                        sourceId = data.sourceId,
                        sourceCitation = data.sourceCitation,
                        titleEn = data.titleEn,
                        titleHi = data.titleMr.ifBlank { data.titleEn },
                        titleMr = data.titleMr.ifBlank { data.titleEn },
                        bodyEn = data.bodyEn,
                        bodyHi = data.bodyMr.ifBlank { data.bodyEn },
                        bodyMr = data.bodyMr.ifBlank { data.bodyEn },
                        arohTokens = data.arohTokens,
                        avrohTokens = data.avrohTokens,
                        pakadTokens = data.pakadTokens,
                        palteTokens = data.palteTokens,
                        bandishTitle = data.bandishTitle,
                        bandishTaal = data.bandishTaal,
                        bandishLyricsDevanagari = data.bandishLyricsDevanagari,
                        bandishLyricsRoman = data.bandishLyricsRoman,
                        taalBolGrid = data.taalBolGrid,
                        taalBeatsPerCycle = data.taalBeatsPerCycle.coerceIn(0, 64),
                        sharingTier = data.sharingTier,
                        createdByRole = data.createdByRole,
                        studentNote = "",
                        contentSource = "CLOUD",
                        contentVersion = data.contentVersion.coerceAtLeast(1),
                        contentStatus = safeStatus,
                        updatedAtMs = data.updatedAt?.toDate()?.time ?: 0L,
                        compositionsJson = data.compositionsJson,
                        translationsJson = data.translationsJson
                    )
                }
                trySend(items)
            }

        awaitClose {
            registration.remove()
        }
    }

    suspend fun publishItem(item: CurriculumItemEntity): Result<Unit> {
        val docId = sanitizeDocId(item.id)
        val docRef = db.collection(collectionPath).document(docId)
        return try {
            val uid = requireUserId()
            val titleEn = item.titleEn.trim().take(200)
            val bodyEn = item.bodyEn.trim().take(6000)
            require(titleEn.isNotBlank()) { "English title is required." }
            require(bodyEn.isNotBlank()) { "Description content is required." }

            val safePillar = item.pillar.takeIf {
                it in setOf("RAAG", "THEORY", "TAALS", "CHARTS", "QUIZZES")
            } ?: "THEORY"
            val safeTier = item.sharingTier.takeIf {
                it in setOf("OFFICIAL", "TO_BE_VERIFIED", "GROUP", "PUBLIC_APPROVED")
            } ?: "OFFICIAL"
            val safeRole = item.createdByRole.takeIf {
                it in setOf("ADMIN", "TEACHER")
            } ?: "ADMIN"

            val safeStatus = item.contentStatus.takeIf {
                it in setOf("ACTIVE", "HIDDEN", "DELETED")
            } ?: "ACTIVE"
            val safeVersion = item.contentVersion.coerceIn(1, 1_000_000)
            val translationsJson = item.translationsJson.ifBlank {
                CurriculumTranslationsCodec.encode(
                    titleEn, item.titleHi.ifBlank { titleEn }, item.titleMr.ifBlank { titleEn },
                    bodyEn, item.bodyHi.ifBlank { bodyEn }, item.bodyMr.ifBlank { bodyEn }
                )
            }.take(20_000)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createMap = mapOf(
                    "createdByUid" to uid,
                    "levelOrder" to item.levelOrder.coerceIn(1, 7),
                    "pillar" to safePillar,
                    "subType" to item.subType.ifBlank { "CONCEPT" }.take(40),
                    "raagOrTopic" to item.raagOrTopic.ifBlank { titleEn }.take(120),
                    "thaatOrGroup" to item.thaatOrGroup.take(120),
                    "sourceId" to item.sourceId.take(120),
                    "sourceCitation" to item.sourceCitation.take(300),
                    "titleEn" to titleEn,
                    "titleMr" to item.titleMr.ifBlank { titleEn }.take(200),
                    "bodyEn" to bodyEn,
                    "bodyMr" to item.bodyMr.ifBlank { bodyEn }.take(6000),
                    "arohTokens" to item.arohTokens.take(500),
                    "avrohTokens" to item.avrohTokens.take(500),
                    "pakadTokens" to item.pakadTokens.take(500),
                    "palteTokens" to item.palteTokens.take(1500),
                    "bandishTitle" to item.bandishTitle.take(200),
                    "bandishTaal" to item.bandishTaal.take(80),
                    "bandishLyricsDevanagari" to item.bandishLyricsDevanagari.take(3000),
                    "bandishLyricsRoman" to item.bandishLyricsRoman.take(3000),
                    "taalBolGrid" to item.taalBolGrid.take(1500),
                    "taalBeatsPerCycle" to item.taalBeatsPerCycle.coerceIn(0, 64),
                    "sharingTier" to safeTier,
                    "createdByRole" to safeRole,
                    "contentVersion" to safeVersion,
                    "contentStatus" to safeStatus,
                    "compositionsJson" to item.compositionsJson.take(50_000),
                    "translationsJson" to translationsJson,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "levelOrder" to item.levelOrder.coerceIn(1, 7),
                    "pillar" to safePillar,
                    "subType" to item.subType.ifBlank { "CONCEPT" }.take(40),
                    "raagOrTopic" to item.raagOrTopic.ifBlank { titleEn }.take(120),
                    "thaatOrGroup" to item.thaatOrGroup.take(120),
                    "sourceId" to item.sourceId.take(120),
                    "sourceCitation" to item.sourceCitation.take(300),
                    "titleEn" to titleEn,
                    "titleMr" to item.titleMr.ifBlank { titleEn }.take(200),
                    "bodyEn" to bodyEn,
                    "bodyMr" to item.bodyMr.ifBlank { bodyEn }.take(6000),
                    "arohTokens" to item.arohTokens.take(500),
                    "avrohTokens" to item.avrohTokens.take(500),
                    "pakadTokens" to item.pakadTokens.take(500),
                    "palteTokens" to item.palteTokens.take(1500),
                    "bandishTitle" to item.bandishTitle.take(200),
                    "bandishTaal" to item.bandishTaal.take(80),
                    "bandishLyricsDevanagari" to item.bandishLyricsDevanagari.take(3000),
                    "bandishLyricsRoman" to item.bandishLyricsRoman.take(3000),
                    "taalBolGrid" to item.taalBolGrid.take(1500),
                    "taalBeatsPerCycle" to item.taalBeatsPerCycle.coerceIn(0, 64),
                    "sharingTier" to safeTier,
                    "createdByRole" to safeRole,
                    "contentVersion" to safeVersion,
                    "contentStatus" to safeStatus,
                    "compositionsJson" to item.compositionsJson.take(50_000),
                    "translationsJson" to translationsJson,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteItem(itemId: String): Result<Unit> {
        val docId = sanitizeDocId(itemId)
        val docRef = db.collection(collectionPath).document(docId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item_${System.currentTimeMillis()}" }
}

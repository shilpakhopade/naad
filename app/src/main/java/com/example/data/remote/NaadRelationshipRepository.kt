package com.example.data.remote

import android.content.Context
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class NaadRelationshipRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    suspend fun createInvitation(
        studentUid: String,
        relatedUid: String,
        relatedRole: RelationshipRole,
        initiatedByUid: String
    ): Result<UserRelationship> {
        if (studentUid.isBlank() || relatedUid.isBlank() || studentUid == relatedUid) {
            return Result.failure(IllegalArgumentException("Invalid relationship participants."))
        }

        return try {
            val doc = db.collection("relationships").document()
            val payload = mapOf(
                "relationshipId" to doc.id,
                "studentUid" to studentUid,
                "relatedUid" to relatedUid,
                "relatedRole" to relatedRole.value,
                "status" to RelationshipStatus.PENDING.value,
                "initiatedByUid" to initiatedByUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(doc, payload)
            batch.set(
                db.collection("users").document(studentUid).collection("relationships").document(doc.id),
                payload
            )
            batch.set(
                db.collection("users").document(relatedUid).collection("relationships").document(doc.id),
                payload
            )
            batch.commit().await()
            val snap = doc.get().await()
            Result.success(mapRelationship(doc.id, snap.data ?: payload, snap.getTimestamp("createdAt") ))
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun acceptInvitation(relationshipId: String): Result<UserRelationship> {
        return updateStatus(relationshipId, RelationshipStatus.ACTIVE)
    }

    suspend fun removeRelationship(relationshipId: String): Result<UserRelationship> {
        return updateStatus(relationshipId, RelationshipStatus.REMOVED)
    }

    private suspend fun updateStatus(
        relationshipId: String,
        status: RelationshipStatus
    ): Result<UserRelationship> {
        return try {
            val doc = db.collection("relationships").document(relationshipId)
            val statusPayload = mapOf(
                "status" to status.value,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val snapBefore = doc.get().await()
            val data = snapBefore.data.orEmpty()
            val studentUid = data["studentUid"] as? String ?: ""
            val relatedUid = data["relatedUid"] as? String ?: ""
            if (studentUid.isBlank() || relatedUid.isBlank()) {
                return Result.failure(IllegalArgumentException("Relationship is missing participants."))
            }

            val batch = db.batch()
            batch.update(doc, statusPayload)
            batch.update(
                db.collection("users").document(studentUid).collection("relationships").document(relationshipId),
                statusPayload
            )
            batch.update(
                db.collection("users").document(relatedUid).collection("relationships").document(relationshipId),
                statusPayload
            )
            batch.commit().await()
            val snap = doc.get().await()
            Result.success(mapRelationship(relationshipId, snap.data.orEmpty(), snap.getTimestamp("createdAt")))
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun getRelationships(uid: String): Result<List<UserRelationship>> {
        return try {
            val collection = db.collection("users").document(uid).collection("relationships")
            val linkedRecords = collection.get().await()
            val links = linkedRecords.documents
                .distinctBy { it.id }
                .mapNotNull { snap ->
                    snap.data?.let { mapRelationship(snap.id, it, snap.getTimestamp("createdAt")) }
                }
                .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            Result.success(links)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    private fun mapRelationship(
        id: String,
        data: Map<String, Any>,
        createdAt: Timestamp?
    ): UserRelationship {
        val updatedAt = data["updatedAt"] as? Timestamp
        val relatedRole = RelationshipRole.entries.firstOrNull {
            it.value == data["relatedRole"] as? String
        } ?: RelationshipRole.PARENT
        val status = RelationshipStatus.entries.firstOrNull {
            it.value == data["status"] as? String
        } ?: RelationshipStatus.REMOVED

        return UserRelationship(
            id = id,
            studentUid = data["studentUid"] as? String ?: "",
            relatedUid = data["relatedUid"] as? String ?: "",
            relatedRole = relatedRole,
            status = status,
            initiatedByUid = data["initiatedByUid"] as? String ?: "",
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}

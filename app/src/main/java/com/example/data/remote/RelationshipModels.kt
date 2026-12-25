package com.example.data.remote

import com.google.firebase.Timestamp

enum class RelationshipRole(val value: String) {
    TEACHER("TEACHER"),
    PARENT("PARENT")
}

enum class RelationshipStatus(val value: String) {
    PENDING("PENDING"),
    ACTIVE("ACTIVE"),
    REMOVED("REMOVED")
}

data class UserRelationship(
    val id: String,
    val studentUid: String,
    val relatedUid: String,
    val relatedRole: RelationshipRole,
    val status: RelationshipStatus,
    val initiatedByUid: String,
    val createdAt: Timestamp?,
    val updatedAt: Timestamp?
)

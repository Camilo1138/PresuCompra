package com.example.presucompra.feature_family_sync.domain.model

data class FamilyList(
    val id: String,
    val name: String,
    val ownerId: String,
    val memberIds: List<String>,
    val createdAt: Long
)

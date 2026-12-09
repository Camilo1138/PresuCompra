package com.example.presucompra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Usuario",
    val email: String = "",
    val avatarColorHex: String = "#D2E5B8",
    val updatedAt: Long = System.currentTimeMillis()
)

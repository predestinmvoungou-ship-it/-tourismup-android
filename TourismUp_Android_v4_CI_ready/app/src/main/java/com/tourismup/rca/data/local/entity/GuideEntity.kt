package com.tourismup.rca.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "guides",
    indices = [Index(value = ["isVerified"]), Index(value = ["syncStatus"])]
)
@Serializable
data class GuideEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val bio: String,
    val phone: String,
    val whatsapp: String?,
    val email: String?,
    val languages: String, // JSON array: ["français", "sango", "lingala"]
    val specialties: String, // JSON array: ["nature", "culture", "aventure"]
    val licenseNumber: String?,
    val yearsExperience: Int = 0,
    val profileImageUrl: String?,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val isVerified: Boolean = false,
    val isAvailable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val isDeleted: Boolean = false
)

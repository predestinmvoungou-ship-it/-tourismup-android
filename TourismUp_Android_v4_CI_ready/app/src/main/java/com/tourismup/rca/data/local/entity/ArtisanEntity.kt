package com.tourismup.rca.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "artisans",
    indices = [Index(value = ["syncStatus"]), Index(value = ["category"])]
)
@Serializable
data class ArtisanEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val category: String, // bois, cuir, raphia, pierre, etc.
    val specialty: String,
    val phone: String,
    val whatsapp: String?,
    val email: String?,
    val latitude: Double?,
    val longitude: Double?,
    val locationName: String, // ex: "PK12, Bangui"
    val profileImageUrl: String?,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val isDeleted: Boolean = false
)

enum class SyncStatus {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE,
    SYNC_FAILED
}

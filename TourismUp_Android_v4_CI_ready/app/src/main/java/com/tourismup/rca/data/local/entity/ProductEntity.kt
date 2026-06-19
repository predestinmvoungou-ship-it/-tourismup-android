package com.tourismup.rca.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = ArtisanEntity::class,
            parentColumns = ["id"],
            childColumns = ["artisanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["artisanId"]), Index(value = ["category"]), Index(value = ["syncStatus"])]
)
@Serializable
data class ProductEntity(
    @PrimaryKey
    val id: String,
    val artisanId: String,
    val artisanName: String,
    val name: String,
    val description: String,
    val priceFcfa: Int,
    val stock: Int,
    val category: String, // masque, bijou, textile, sculpture, etc.
    val images: String, // JSON array d'URLs
    val isAvailable: Boolean = true,
    val isFeatured: Boolean = false,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val isDeleted: Boolean = false
)

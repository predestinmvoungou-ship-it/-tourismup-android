package com.tourismup.rca.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "circuits",
    indices = [Index(value = ["isSolidarity"]), Index(value = ["syncStatus"])]
)
@Serializable
data class CircuitEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val shortDescription: String,
    val category: String, // nature, culture, gastronomie, aventure
    val durationHours: Int,
    val maxParticipants: Int,
    val priceFcfa: Int,
    val guideId: String,
    val guideName: String,
    val difficulty: String, // facile, modéré, difficile
    val meetingPoint: String,
    val meetingPointLat: Double?,
    val meetingPointLng: Double?,
    val included: String, // JSON array: ["transport", "repas", "guide"]
    val notIncluded: String, // JSON array
    val images: String, // JSON array d'URLs
    val isSolidarity: Boolean = false,
    val solidarityDescription: String? = null, // ex: "70% reversés à la communauté"
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val isAvailable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val isDeleted: Boolean = false
)

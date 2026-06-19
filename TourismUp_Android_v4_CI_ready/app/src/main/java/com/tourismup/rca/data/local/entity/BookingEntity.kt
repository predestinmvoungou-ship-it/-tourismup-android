package com.tourismup.rca.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "bookings",
    indices = [Index(value = ["userId"]), Index(value = ["circuitId"]), Index(value = ["status"])]
)
@Serializable
data class BookingEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val circuitId: String,
    val circuitTitle: String,
    val guideId: String,
    val guideName: String,
    val bookingDate: Long, // Timestamp de la date choisie
    val participantCount: Int,
    val totalPriceFcfa: Int,
    val status: BookingStatus = BookingStatus.PENDING,
    val paymentMethod: String, // orange_money, cash, free
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val paymentReference: String? = null,
    val specialRequests: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING_CREATE
)

enum class BookingStatus {
    PENDING,      // En attente confirmation guide
    CONFIRMED,    // Confirmé par le guide
    CANCELLED,    // Annulé
    COMPLETED,    // Circuit effectué
    NO_SHOW       // Client non présent
}

enum class PaymentStatus {
    PENDING,
    PROCESSING,
    PAID,
    FAILED,
    REFUNDED
}

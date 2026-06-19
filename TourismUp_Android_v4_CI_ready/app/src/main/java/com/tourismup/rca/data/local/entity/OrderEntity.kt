package com.tourismup.rca.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "orders",
    indices = [Index(value = ["userId"]), Index(value = ["status"])]
)
@Serializable
data class OrderEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val userName: String,
    val userPhone: String,
    val userAddress: String?,
    val deliveryMethod: DeliveryMethod = DeliveryMethod.PICKUP,
    val deliveryAddress: String? = null,
    val items: String, // JSON array d'OrderItem
    val subtotalFcfa: Int,
    val deliveryFeeFcfa: Int = 0,
    val commissionFcfa: Int,
    val totalFcfa: Int,
    val status: OrderStatus = OrderStatus.PENDING,
    val paymentMethod: String,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val paymentReference: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING_CREATE
)

enum class DeliveryMethod {
    PICKUP,      // Retrait chez l'artisan
    DELIVERY,    // Livraison à domicile (Bangui uniquement)
    MEETUP       // Point de rencontre convenu
}

enum class OrderStatus {
    PENDING,      // En attente paiement
    PAID,         // Payé, en attente traitement
    PROCESSING,   // Artisan prépare la commande
    READY,        // Prête pour retrait/livraison
    SHIPPED,      // En cours de livraison
    DELIVERED,    // Livrée
    CANCELLED,    // Annulée
    REFUNDED      // Remboursée
}

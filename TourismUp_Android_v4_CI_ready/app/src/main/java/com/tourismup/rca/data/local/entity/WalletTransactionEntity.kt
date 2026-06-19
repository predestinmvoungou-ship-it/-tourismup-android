package com.tourismup.rca.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "wallet_transactions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"]), Index(value = ["status"])]
)
@Serializable
data class WalletTransactionEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val amountFcfa: Int,
    val type: TransactionType,
    val status: TransactionStatus = TransactionStatus.PENDING,
    val paymentMethod: String, // orange_money, mtn_mobile_money, cash, bank_transfer
    val paymentReference: String? = null,
    val description: String? = null,
    val processedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING_CREATE
)

enum class TransactionType {
    DEPOSIT,    // Recharge portefeuille
    WITHDRAWAL, // Retrait
    PAYMENT,    // Paiement achat
    REFUND,     // Remboursement
    COMMISSION  // Commission plateforme
}

enum class TransactionStatus {
    PENDING,     // En attente
    PROCESSING,  // En cours
    COMPLETED,   // Terminé
    FAILED,      // Échoué
    CANCELLED    // Annulé
}

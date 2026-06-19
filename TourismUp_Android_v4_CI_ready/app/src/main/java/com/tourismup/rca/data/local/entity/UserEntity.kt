package com.tourismup.rca.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "users",
    indices = [Index(value = ["phone"], unique = true), Index(value = ["email"], unique = true)]
)
@Serializable
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val passwordHash: String, // Hash bcrypt
    val role: UserRole = UserRole.CUSTOMER,
    val profileImageUrl: String? = null,
    val walletBalanceFcfa: Int = 0, // Portefeuille en FCFA
    val isActive: Boolean = true,
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long? = null,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

enum class UserRole {
    CUSTOMER,      // Client standard
    ARTISAN,       // Artisan vendeur
    GUIDE,         // Guide touristique
    ADMIN,         // Administrateur
    SUPERADMIN     // Super administrateur
}

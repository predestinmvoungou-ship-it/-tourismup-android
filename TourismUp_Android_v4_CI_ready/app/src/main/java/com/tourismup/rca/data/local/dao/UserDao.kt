package com.tourismup.rca.data.local.dao

import androidx.room.*
import com.tourismup.rca.data.local.entity.SyncStatus
import com.tourismup.rca.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone AND passwordHash = :passwordHash LIMIT 1")
    suspend fun authenticate(phone: String, passwordHash: String): UserEntity?

    @Query("SELECT walletBalanceFcfa FROM users WHERE id = :userId")
    fun getWalletBalance(userId: String): Flow<Int>

    @Query("UPDATE users SET walletBalanceFcfa = walletBalanceFcfa + :amount WHERE id = :userId")
    suspend fun creditWallet(userId: String, amount: Int): Int

    @Query("UPDATE users SET walletBalanceFcfa = walletBalanceFcfa - :amount WHERE id = :userId AND walletBalanceFcfa >= :amount")
    suspend fun debitWallet(userId: String, amount: Int): Int

    @Query("UPDATE users SET lastLoginAt = :timestamp WHERE id = :userId")
    suspend fun updateLastLogin(userId: String, timestamp: Long = System.currentTimeMillis())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Update
    suspend fun update(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun delete(id: String)
}

package com.tourismup.rca.data.local.dao

import androidx.room.*
import com.tourismup.rca.data.local.entity.TransactionStatus
import com.tourismup.rca.data.local.entity.TransactionType
import com.tourismup.rca.data.local.entity.WalletTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletTransactionDao {

    @Query("SELECT * FROM wallet_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun getUserTransactions(userId: String): Flow<List<WalletTransactionEntity>>

    // CORRECTION : requête absente du DAO original. WalletRepository.confirmDeposit()
    // avait besoin de retrouver une transaction par son ID mais ne disposait que de
    // getUserTransactions(userId), ce qui l'a poussé à "collecter" un Flow en boucle
    // (bug critique : un Flow Room observant la base ne se termine jamais, donc
    // .collect{} à l'intérieur d'une fonction suspend bloque indéfiniment).
    @Query("SELECT * FROM wallet_transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WalletTransactionEntity?

    @Query("SELECT * FROM wallet_transactions WHERE userId = :userId AND type = :type ORDER BY createdAt DESC")
    fun getTransactionsByType(userId: String, type: TransactionType): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE status = :status ORDER BY createdAt DESC")
    fun getPendingTransactions(status: TransactionStatus = TransactionStatus.PENDING): Flow<List<WalletTransactionEntity>>

    @Query("SELECT SUM(amountFcfa) FROM wallet_transactions WHERE userId = :userId AND type = 'DEPOSIT' AND status = 'COMPLETED'")
    fun getTotalDeposits(userId: String): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: WalletTransactionEntity)

    @Update
    suspend fun update(transaction: WalletTransactionEntity)

    @Query("UPDATE wallet_transactions SET status = :status, processedAt = :timestamp WHERE id = :id")
    suspend fun updateStatus(id: String, status: TransactionStatus, timestamp: Long = System.currentTimeMillis())
}

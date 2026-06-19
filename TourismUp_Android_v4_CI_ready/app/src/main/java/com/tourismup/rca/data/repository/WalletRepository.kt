package com.tourismup.rca.data.repository

import com.tourismup.rca.data.local.TourismUpDatabase
import com.tourismup.rca.data.local.entity.*
import com.tourismup.rca.payment.OrangeMoneyPaymentService
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletRepository @Inject constructor(
    private val database: TourismUpDatabase,
    private val paymentService: OrangeMoneyPaymentService
) {

    fun getWalletBalance(userId: String): Flow<Int> {
        return database.userDao().getWalletBalance(userId)
    }

    fun getTransactionHistory(userId: String): Flow<List<WalletTransactionEntity>> {
        return database.walletTransactionDao().getUserTransactions(userId)
    }

    // ========== RECHARGE ORANGE MONEY ==========
    suspend fun depositWithOrangeMoney(
        userId: String,
        amount: Int
    ): Result<WalletTransactionEntity> {
        return try {
            if (amount < 500) {
                return Result.failure(Exception("Montant minimum : 500 FCFA"))
            }

            val transaction = WalletTransactionEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                amountFcfa = amount,
                type = TransactionType.DEPOSIT,
                status = TransactionStatus.PENDING,
                paymentMethod = "orange_money",
                description = "Recharge portefeuille"
            )

            database.walletTransactionDao().insert(transaction)

            // Initier paiement Orange Money
            val paymentResult = paymentService.initiatePayment(
                amount = amount,
                orderId = transaction.id,
                description = "Recharge TourismUp"
            )

            when (paymentResult) {
                is OrangeMoneyPaymentService.PaymentResult.Success -> {
                    // Lancer le paiement
                    paymentService.launchPayment(paymentResult)
                    Result.success(transaction)
                }
                is OrangeMoneyPaymentService.PaymentResult.UssdFallback -> {
                    paymentService.launchPayment(paymentResult)
                    Result.success(transaction)
                }
                is OrangeMoneyPaymentService.PaymentResult.Error -> {
                    database.walletTransactionDao().updateStatus(
                        transaction.id,
                        TransactionStatus.FAILED
                    )
                    Result.failure(Exception(paymentResult.message))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== RECHARGE CASH (via agent) ==========
    suspend fun depositWithCash(
        userId: String,
        amount: Int,
        agentCode: String
    ): Result<WalletTransactionEntity> {
        return try {
            if (amount < 500) {
                return Result.failure(Exception("Montant minimum : 500 FCFA"))
            }

            val transaction = WalletTransactionEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                amountFcfa = amount,
                type = TransactionType.DEPOSIT,
                status = TransactionStatus.PENDING,
                paymentMethod = "cash_agent",
                description = "Recharge via agent $agentCode",
                paymentReference = agentCode
            )

            database.walletTransactionDao().insert(transaction)
            Result.success(transaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== CONFIRMER RECHARGE (appelé après paiement) ==========
    // CORRECTION : la version précédente faisait
    //   database.walletTransactionDao().getUserTransactions("").let { flow -> flow.collect { ... } }
    // Deux bugs ici : (1) un Flow Room observe la base en continu et ne se
    // termine jamais, donc .collect{} à l'intérieur d'une fonction suspend
    // bloquait indéfiniment la coroutine appelante (gel de l'écran de
    // confirmation de paiement) ; (2) la requête utilisait un userId vide ""
    // au lieu de chercher par l'ID de la transaction elle-même. Utilisation
    // directe de la requête getById (ajoutée à WalletTransactionDao) à la place.
    suspend fun confirmDeposit(transactionId: String): Result<WalletTransactionEntity> {
        return try {
            val transaction = database.walletTransactionDao().getById(transactionId)

            if (transaction == null) {
                return Result.failure(Exception("Transaction non trouvée"))
            }

            // Vérifier statut paiement
            if (transaction.status == TransactionStatus.COMPLETED) {
                return Result.failure(Exception("Transaction déjà traitée"))
            }

            // Créditer le portefeuille
            database.userDao().creditWallet(transaction.userId, transaction.amountFcfa)

            // Mettre à jour transaction
            val updated = transaction.copy(
                status = TransactionStatus.COMPLETED,
                processedAt = System.currentTimeMillis(),
                syncStatus = SyncStatus.PENDING_UPDATE
            )
            database.walletTransactionDao().update(updated)

            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== VÉRIFIER SOLDE SUFFISANT ==========
    suspend fun hasSufficientBalance(userId: String, amount: Int): Boolean {
        val user = database.userDao().getById(userId)
        return user != null && user.walletBalanceFcfa >= amount
    }
}

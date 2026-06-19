package com.tourismup.rca.data.repository

import com.tourismup.rca.data.local.TourismUpDatabase
import com.tourismup.rca.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

// CORRECTION : structure de données pour sérialiser proprement les articles
// d'une commande en JSON (voir checkoutWithWallet ci-dessous). Remplace la
// concaténation de chaînes invalide de la version précédente.
@Serializable
data class OrderItemDto(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Int,
    val totalPrice: Int
)

@Singleton
class CartRepository @Inject constructor(
    private val database: TourismUpDatabase
) {

    // ========== PANIER ==========
    fun getUserCart(userId: String): Flow<List<CartItemEntity>> {
        return database.cartItemDao().getUserCart(userId)
    }

    fun getCartTotal(userId: String): Flow<Int?> {
        return database.cartItemDao().getCartTotal(userId)
    }

    fun getCartItemCount(userId: String): Flow<Int> {
        return database.cartItemDao().getCartItemCount(userId)
    }

    suspend fun addToCart(userId: String, product: ProductEntity, quantity: Int = 1): Result<CartItemEntity> {
        return try {
            // Vérifier si déjà dans le panier
            val existing = database.cartItemDao().getCartItem(userId, product.id)

            if (existing != null) {
                // Incrémenter quantité
                database.cartItemDao().incrementQuantity(existing.id)
                Result.success(existing.copy(quantity = existing.quantity + 1))
            } else {
                // Nouvel article
                val cartItem = CartItemEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    productId = product.id,
                    productName = product.name,
                    productImageUrl = product.images.split(",").firstOrNull(),
                    artisanId = product.artisanId,
                    artisanName = product.artisanName,
                    unitPriceFcfa = product.priceFcfa,
                    quantity = quantity,
                    totalPriceFcfa = product.priceFcfa * quantity
                )
                database.cartItemDao().insert(cartItem)
                Result.success(cartItem)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // CORRECTION : la version précédente faisait
    //   database.cartItemDao().getUserCart("").first().find { it.id == cartItemId }
    // ce qui cherche dans le panier de l'utilisateur "" (chaîne vide) — un panier
    // qui n'existe jamais — donc l'article n'était jamais trouvé. Utilisation
    // directe de getById (ajouté à CartItemDao). Le cas de suppression renvoie
    // maintenant Result<Unit> au lieu d'un CartItemEntity vide et trompeur.
    suspend fun updateQuantity(cartItemId: String, newQuantity: Int): Result<Unit> {
        return try {
            if (newQuantity <= 0) {
                database.cartItemDao().removeFromCart(cartItemId)
                return Result.success(Unit)
            }

            val item = database.cartItemDao().getById(cartItemId)
            if (item == null) {
                return Result.failure(Exception("Article non trouvé"))
            }
            val updated = item.copy(quantity = newQuantity, totalPriceFcfa = item.unitPriceFcfa * newQuantity)
            database.cartItemDao().update(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        return try {
            database.cartItemDao().removeFromCart(cartItemId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearCart(userId: String): Result<Unit> {
        return try {
            database.cartItemDao().clearCart(userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== ACHAT AVEC PORTEFEUILLE ==========
    suspend fun checkoutWithWallet(userId: String): Result<OrderEntity> {
        return try {
            val cartItems = database.cartItemDao().getUserCart(userId).first()
            if (cartItems.isEmpty()) {
                return Result.failure(Exception("Votre panier est vide"))
            }

            val totalAmount = cartItems.sumOf { it.totalPriceFcfa }
            val commission = (totalAmount * 0.10).toInt() // 10% commission
            val finalTotal = totalAmount + commission

            // Vérifier solde
            val user = database.userDao().getById(userId)
            if (user == null) {
                return Result.failure(Exception("Utilisateur non trouvé"))
            }

            if (user.walletBalanceFcfa < finalTotal) {
                return Result.failure(
                    Exception("Solde insuffisant. Vous avez ${user.walletBalanceFcfa} FCFA, il faut ${finalTotal} FCFA")
                )
            }

            // Débiter le portefeuille
            val debited = database.userDao().debitWallet(userId, finalTotal)
            if (debited == 0) {
                return Result.failure(Exception("Échec du paiement. Vérifiez votre solde."))
            }

            // Créer la commande
            // CORRECTION : la version précédente construisait le JSON par
            // concaténation de chaînes avec des guillemets non échappés à
            // l'intérieur d'un littéral déjà délimité par des guillemets —
            // une erreur de syntaxe Kotlin qui empêche la compilation du fichier.
            // Remplacé par kotlinx.serialization, déjà utilisé ailleurs dans le
            // projet (Converters.kt), pour produire un JSON valide de façon fiable.
            val orderItems = Json.encodeToString(
                cartItems.map {
                    OrderItemDto(
                        productId = it.productId,
                        productName = it.productName,
                        quantity = it.quantity,
                        unitPrice = it.unitPriceFcfa,
                        totalPrice = it.totalPriceFcfa
                    )
                }
            )

            val order = OrderEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                userName = user.name,
                userPhone = user.phone,
                userAddress = null,
                deliveryMethod = DeliveryMethod.PICKUP,
                items = orderItems,
                subtotalFcfa = totalAmount,
                deliveryFeeFcfa = 0,
                commissionFcfa = commission,
                totalFcfa = finalTotal,
                status = OrderStatus.PAID,
                paymentMethod = "wallet",
                paymentStatus = PaymentStatus.PAID
            )

            database.orderDao().insert(order)

            // Enregistrer la transaction
            val transaction = WalletTransactionEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                amountFcfa = finalTotal,
                type = TransactionType.PAYMENT,
                status = TransactionStatus.COMPLETED,
                paymentMethod = "wallet",
                description = "Achat marketplace - Commande ${order.id.take(8)}",
                processedAt = System.currentTimeMillis()
            )
            database.walletTransactionDao().insert(transaction)

            // Vider le panier
            database.cartItemDao().clearCart(userId)

            // Décrémenter le stock
            cartItems.forEach { item ->
                database.productDao().decrementStock(item.productId, item.quantity)
            }

            Result.success(order)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

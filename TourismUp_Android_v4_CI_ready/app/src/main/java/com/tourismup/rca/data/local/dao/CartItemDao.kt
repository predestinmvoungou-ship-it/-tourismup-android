package com.tourismup.rca.data.local.dao

import androidx.room.*
import com.tourismup.rca.data.local.entity.CartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CartItemDao {

    @Query("SELECT * FROM cart_items WHERE userId = :userId ORDER BY addedAt DESC")
    fun getUserCart(userId: String): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND productId = :productId LIMIT 1")
    suspend fun getCartItem(userId: String, productId: String): CartItemEntity?

    // CORRECTION : requête absente du DAO original. CartRepository.updateQuantity()
    // n'avait aucun moyen de retrouver un article du panier par son propre ID
    // (sans connaître le userId), ce qui causait un bug similaire à celui du
    // WalletTransactionDao ci-dessus.
    @Query("SELECT * FROM cart_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CartItemEntity?

    @Query("SELECT SUM(totalPriceFcfa) FROM cart_items WHERE userId = :userId")
    fun getCartTotal(userId: String): Flow<Int?>

    @Query("SELECT COUNT(*) FROM cart_items WHERE userId = :userId")
    fun getCartItemCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cartItem: CartItemEntity)

    @Update
    suspend fun update(cartItem: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = quantity + 1, totalPriceFcfa = unitPriceFcfa * (quantity + 1) WHERE id = :cartItemId")
    suspend fun incrementQuantity(cartItemId: String): Int

    @Query("UPDATE cart_items SET quantity = quantity - 1, totalPriceFcfa = unitPriceFcfa * (quantity - 1) WHERE id = :cartItemId AND quantity > 1")
    suspend fun decrementQuantity(cartItemId: String): Int

    @Query("DELETE FROM cart_items WHERE id = :cartItemId")
    suspend fun removeFromCart(cartItemId: String)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearCart(userId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM cart_items WHERE userId = :userId AND productId = :productId)")
    suspend fun isInCart(userId: String, productId: String): Boolean
}

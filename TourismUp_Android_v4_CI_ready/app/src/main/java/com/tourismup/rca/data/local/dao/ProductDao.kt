package com.tourismup.rca.data.local.dao

import androidx.room.*
import com.tourismup.rca.data.local.entity.ProductEntity
import com.tourismup.rca.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM products WHERE isDeleted = 0 AND isAvailable = 1 ORDER BY isFeatured DESC, rating DESC")
    fun getAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isDeleted = 0 AND artisanId = :artisanId ORDER BY name ASC")
    fun getByArtisan(artisanId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isDeleted = 0 AND category = :category ORDER BY rating DESC")
    fun getByCategory(category: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isDeleted = 0 AND isAvailable = 1 AND (name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') ORDER BY isFeatured DESC, rating DESC")
    fun search(query: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): ProductEntity?

    @Query("SELECT * FROM products WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update
    suspend fun update(product: ProductEntity)

    @Query("UPDATE products SET stock = stock - :quantity WHERE id = :id AND stock >= :quantity")
    suspend fun decrementStock(id: String, quantity: Int): Int

    @Query("SELECT COUNT(*) FROM products WHERE isDeleted = 0 AND isAvailable = 1")
    fun getCount(): Flow<Int>
}

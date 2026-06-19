package com.tourismup.rca.data.local.dao

import androidx.room.*
import com.tourismup.rca.data.local.entity.ArtisanEntity
import com.tourismup.rca.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtisanDao {

    @Query("SELECT * FROM artisans WHERE isDeleted = 0 ORDER BY rating DESC, name ASC")
    fun getAll(): Flow<List<ArtisanEntity>>

    @Query("SELECT * FROM artisans WHERE isDeleted = 0 AND category = :category ORDER BY rating DESC")
    fun getByCategory(category: String): Flow<List<ArtisanEntity>>

    @Query("SELECT * FROM artisans WHERE isDeleted = 0 AND (name LIKE '%' || :query || '%' OR specialty LIKE '%' || :query || '%') ORDER BY rating DESC")
    fun search(query: String): Flow<List<ArtisanEntity>>

    @Query("SELECT * FROM artisans WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): ArtisanEntity?

    @Query("SELECT * FROM artisans WHERE isDeleted = 0 AND latitude IS NOT NULL AND longitude IS NOT NULL AND ((latitude - :lat) * (latitude - :lat) + (longitude - :lng) * (longitude - :lng)) < :radiusSquared ORDER BY rating DESC")
    fun getNearby(lat: Double, lng: Double, radiusSquared: Double): Flow<List<ArtisanEntity>>

    @Query("SELECT * FROM artisans WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<ArtisanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(artisan: ArtisanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(artisans: List<ArtisanEntity>)

    @Update
    suspend fun update(artisan: ArtisanEntity)

    @Query("UPDATE artisans SET isDeleted = 1, syncStatus = :status WHERE id = :id")
    suspend fun softDelete(id: String, status: SyncStatus = SyncStatus.PENDING_DELETE)

    @Query("DELETE FROM artisans WHERE isDeleted = 1 AND syncStatus = 'SYNCED'")
    suspend fun cleanDeleted()

    @Query("SELECT COUNT(*) FROM artisans WHERE isDeleted = 0")
    fun getCount(): Flow<Int>
}

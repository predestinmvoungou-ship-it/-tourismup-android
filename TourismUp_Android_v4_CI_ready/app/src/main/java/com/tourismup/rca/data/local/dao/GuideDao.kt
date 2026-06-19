package com.tourismup.rca.data.local.dao

import androidx.room.*
import com.tourismup.rca.data.local.entity.GuideEntity
import com.tourismup.rca.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface GuideDao {

    @Query("SELECT * FROM guides WHERE isDeleted = 0 AND isAvailable = 1 ORDER BY rating DESC, name ASC")
    fun getAll(): Flow<List<GuideEntity>>

    @Query("SELECT * FROM guides WHERE isDeleted = 0 AND isVerified = 1 ORDER BY rating DESC")
    fun getVerified(): Flow<List<GuideEntity>>

    @Query("SELECT * FROM guides WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): GuideEntity?

    @Query("SELECT * FROM guides WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<GuideEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(guide: GuideEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(guides: List<GuideEntity>)

    @Update
    suspend fun update(guide: GuideEntity)

    @Query("SELECT COUNT(*) FROM guides WHERE isDeleted = 0 AND isAvailable = 1")
    fun getCount(): Flow<Int>
}

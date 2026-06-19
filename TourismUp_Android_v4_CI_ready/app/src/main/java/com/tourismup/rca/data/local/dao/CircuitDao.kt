package com.tourismup.rca.data.local.dao

import androidx.room.*
import com.tourismup.rca.data.local.entity.CircuitEntity
import com.tourismup.rca.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface CircuitDao {

    @Query("SELECT * FROM circuits WHERE isDeleted = 0 AND isAvailable = 1 ORDER BY isSolidarity DESC, rating DESC")
    fun getAll(): Flow<List<CircuitEntity>>

    @Query("SELECT * FROM circuits WHERE isDeleted = 0 AND category = :category ORDER BY rating DESC")
    fun getByCategory(category: String): Flow<List<CircuitEntity>>

    @Query("SELECT * FROM circuits WHERE isDeleted = 0 AND isSolidarity = 1 ORDER BY rating DESC")
    fun getSolidarityCircuits(): Flow<List<CircuitEntity>>

    @Query("SELECT * FROM circuits WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): CircuitEntity?

    @Query("SELECT * FROM circuits WHERE guideId = :guideId AND isDeleted = 0")
    fun getByGuide(guideId: String): Flow<List<CircuitEntity>>

    @Query("SELECT * FROM circuits WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<CircuitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(circuit: CircuitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(circuits: List<CircuitEntity>)

    @Update
    suspend fun update(circuit: CircuitEntity)

    @Query("UPDATE circuits SET isAvailable = :available WHERE id = :id")
    suspend fun setAvailability(id: String, available: Boolean)

    @Query("SELECT COUNT(*) FROM circuits WHERE isDeleted = 0 AND isAvailable = 1")
    fun getCount(): Flow<Int>
}

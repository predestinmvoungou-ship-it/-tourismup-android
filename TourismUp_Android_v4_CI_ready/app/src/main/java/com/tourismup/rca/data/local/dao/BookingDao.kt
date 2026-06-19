package com.tourismup.rca.data.local.dao

import androidx.room.*
import com.tourismup.rca.data.local.entity.BookingEntity
import com.tourismup.rca.data.local.entity.BookingStatus
import com.tourismup.rca.data.local.entity.PaymentStatus
import com.tourismup.rca.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {

    @Query("SELECT * FROM bookings WHERE userId = :userId ORDER BY bookingDate DESC")
    fun getUserBookings(userId: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE guideId = :guideId ORDER BY bookingDate DESC")
    fun getGuideBookings(guideId: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE status = :status ORDER BY bookingDate ASC")
    fun getByStatus(status: BookingStatus): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun getById(id: String): BookingEntity?

    @Query("SELECT * FROM bookings WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<BookingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(booking: BookingEntity)

    @Update
    suspend fun update(booking: BookingEntity)

    @Query("UPDATE bookings SET status = :status, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateStatus(id: String, status: BookingStatus, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE bookings SET paymentStatus = :status, paymentReference = :ref WHERE id = :id")
    suspend fun updatePayment(id: String, status: PaymentStatus, ref: String?)

    @Query("SELECT COUNT(*) FROM bookings WHERE userId = :userId")
    fun getUserBookingCount(userId: String): Flow<Int>
}

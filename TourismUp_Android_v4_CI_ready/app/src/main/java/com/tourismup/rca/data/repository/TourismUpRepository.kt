package com.tourismup.rca.data.repository

import com.tourismup.rca.data.local.TourismUpDatabase
import com.tourismup.rca.data.local.entity.*
import com.tourismup.rca.data.remote.TourismUpApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TourismUpRepository @Inject constructor(
    private val database: TourismUpDatabase,
    private val apiService: TourismUpApiService,
    private val networkMonitor: NetworkMonitor
) {
    // ========== ARTISANS ==========
    fun getArtisans(category: String? = null): Flow<List<ArtisanEntity>> {
        return if (category != null) {
            database.artisanDao().getByCategory(category)
        } else {
            database.artisanDao().getAll()
        }
    }

    fun searchArtisans(query: String): Flow<List<ArtisanEntity>> {
        return database.artisanDao().search(query)
    }

    fun getNearbyArtisans(lat: Double, lng: Double, radiusKm: Double): Flow<List<ArtisanEntity>> {
        val radiusSquared = radiusKm * radiusKm / 111.0 // Approximation degrés -> km
        return database.artisanDao().getNearby(lat, lng, radiusSquared)
    }

    suspend fun refreshArtisans(category: String? = null): Result<List<ArtisanEntity>> {
        return try {
            if (!networkMonitor.isOnline) {
                return Result.failure(Exception("Pas de connexion internet"))
            }
            val lastSync = database.artisanDao().getPendingSync().maxOfOrNull { it.updatedAt } ?: 0
            val response = apiService.getArtisans(category = category, lastUpdated = lastSync)
            if (response.isSuccessful) {
                response.body()?.let { artisans ->
                    database.artisanDao().insertAll(artisans)
                }
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Erreur serveur: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== CIRCUITS ==========
    fun getCircuits(category: String? = null, solidarityOnly: Boolean = false): Flow<List<CircuitEntity>> {
        return when {
            solidarityOnly -> database.circuitDao().getSolidarityCircuits()
            category != null -> database.circuitDao().getByCategory(category)
            else -> database.circuitDao().getAll()
        }
    }

    suspend fun getCircuitById(id: String): CircuitEntity? {
        return database.circuitDao().getById(id)
    }

    suspend fun refreshCircuits(): Result<List<CircuitEntity>> {
        return try {
            if (!networkMonitor.isOnline) {
                return Result.failure(Exception("Pas de connexion internet"))
            }
            val lastSync = database.circuitDao().getPendingSync().maxOfOrNull { it.updatedAt } ?: 0
            val response = apiService.getCircuits(lastUpdated = lastSync)
            if (response.isSuccessful) {
                response.body()?.let { circuits ->
                    database.circuitDao().insertAll(circuits)
                }
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Erreur serveur: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== PRODUCTS ==========
    fun getProducts(artisanId: String? = null, category: String? = null): Flow<List<ProductEntity>> {
        return when {
            artisanId != null -> database.productDao().getByArtisan(artisanId)
            category != null -> database.productDao().getByCategory(category)
            else -> database.productDao().getAll()
        }
    }

    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        return database.productDao().search(query)
    }

    suspend fun getProductById(id: String): ProductEntity? {
        return database.productDao().getById(id)
    }

    // ========== GUIDES ==========
    fun getGuides(verifiedOnly: Boolean = false): Flow<List<GuideEntity>> {
        return if (verifiedOnly) database.guideDao().getVerified() else database.guideDao().getAll()
    }

    suspend fun getGuideById(id: String): GuideEntity? {
        return database.guideDao().getById(id)
    }

    // ========== BOOKINGS ==========
    fun getUserBookings(userId: String): Flow<List<BookingEntity>> {
        return database.bookingDao().getUserBookings(userId)
    }

    suspend fun createBooking(booking: BookingEntity): Result<BookingEntity> {
        return try {
            database.bookingDao().insert(booking)
            if (networkMonitor.isOnline) {
                val response = apiService.createBooking(booking)
                if (response.isSuccessful) {
                    response.body()?.let { updated ->
                        database.bookingDao().update(updated.copy(syncStatus = SyncStatus.SYNCED))
                    }
                }
            }
            Result.success(booking)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== ORDERS ==========
    fun getUserOrders(userId: String): Flow<List<OrderEntity>> {
        return database.orderDao().getUserOrders(userId)
    }

    suspend fun createOrder(order: OrderEntity): Result<OrderEntity> {
        return try {
            database.orderDao().insert(order)
            if (networkMonitor.isOnline) {
                val response = apiService.createOrder(order)
                if (response.isSuccessful) {
                    response.body()?.let { updated ->
                        database.orderDao().update(updated.copy(syncStatus = SyncStatus.SYNCED))
                    }
                }
            }
            Result.success(order)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== SYNC ==========
    suspend fun syncPendingData(): SyncResult {
        if (!networkMonitor.isOnline) return SyncResult.NoConnection

        var synced = 0
        var failed = 0

        // Sync artisans
        database.artisanDao().getPendingSync().forEach { artisan ->
            try {
                when (artisan.syncStatus) {
                    SyncStatus.PENDING_CREATE -> apiService.createArtisan(artisan)
                    SyncStatus.PENDING_UPDATE -> apiService.updateArtisan(artisan.id, artisan)
                    else -> null
                }?.let { response ->
                    if (response.isSuccessful) {
                        database.artisanDao().update(artisan.copy(syncStatus = SyncStatus.SYNCED))
                        synced++
                    } else {
                        failed++
                    }
                }
            } catch (e: Exception) {
                failed++
            }
        }

        // Sync bookings
        database.bookingDao().getPendingSync().forEach { booking ->
            try {
                val response = apiService.createBooking(booking)
                if (response.isSuccessful) {
                    database.bookingDao().update(booking.copy(syncStatus = SyncStatus.SYNCED))
                    synced++
                } else {
                    failed++
                }
            } catch (e: Exception) {
                failed++
            }
        }

        // Sync orders
        database.orderDao().getPendingSync().forEach { order ->
            try {
                val response = apiService.createOrder(order)
                if (response.isSuccessful) {
                    database.orderDao().update(order.copy(syncStatus = SyncStatus.SYNCED))
                    synced++
                } else {
                    failed++
                }
            } catch (e: Exception) {
                failed++
            }
        }

        return if (failed == 0) SyncResult.Success(synced) else SyncResult.Partial(synced, failed)
    }

    // ========== STATS ==========
    fun getStats(): Flow<AppStats> = kotlinx.coroutines.flow.combine(
        database.artisanDao().getCount(),
        database.guideDao().getCount(),
        database.circuitDao().getCount()
    ) { artisans, guides, circuits ->
        AppStats(artisans, guides, circuits)
    }
}

data class AppStats(
    val artisanCount: Int,
    val guideCount: Int,
    val circuitCount: Int
)

sealed class SyncResult {
    data class Success(val count: Int) : SyncResult()
    data class Partial(val synced: Int, val failed: Int) : SyncResult()
    object NoConnection : SyncResult()
}

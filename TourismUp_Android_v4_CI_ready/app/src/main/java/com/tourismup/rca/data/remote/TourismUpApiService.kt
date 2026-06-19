package com.tourismup.rca.data.remote

import com.tourismup.rca.data.local.entity.*
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.*

interface TourismUpApiService {

    // ========== AUTHENTICATION ==========
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<AuthResponse>

    // ========== ARTISANS ==========
    @GET("artisans")
    suspend fun getArtisans(
        @Query("category") category: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("radius") radius: Double? = null,
        @Query("last_updated") lastUpdated: Long? = null
    ): Response<List<ArtisanEntity>>

    @GET("artisans/{id}")
    suspend fun getArtisan(@Path("id") id: String): Response<ArtisanEntity>

    @POST("artisans")
    suspend fun createArtisan(@Body artisan: ArtisanEntity): Response<ArtisanEntity>

    @PUT("artisans/{id}")
    suspend fun updateArtisan(@Path("id") id: String, @Body artisan: ArtisanEntity): Response<ArtisanEntity>

    // ========== CIRCUITS ==========
    @GET("circuits")
    suspend fun getCircuits(
        @Query("category") category: String? = null,
        @Query("solidarity") solidarity: Boolean? = null,
        @Query("last_updated") lastUpdated: Long? = null
    ): Response<List<CircuitEntity>>

    @GET("circuits/{id}")
    suspend fun getCircuit(@Path("id") id: String): Response<CircuitEntity>

    // ========== PRODUCTS ==========
    @GET("products")
    suspend fun getProducts(
        @Query("artisan_id") artisanId: String? = null,
        @Query("category") category: String? = null,
        @Query("last_updated") lastUpdated: Long? = null
    ): Response<List<ProductEntity>>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: String): Response<ProductEntity>

    // ========== GUIDES ==========
    @GET("guides")
    suspend fun getGuides(
        @Query("verified") verified: Boolean? = null,
        @Query("last_updated") lastUpdated: Long? = null
    ): Response<List<GuideEntity>>

    // ========== BOOKINGS ==========
    @POST("bookings")
    suspend fun createBooking(@Body booking: BookingEntity): Response<BookingEntity>

    @GET("bookings/user/{userId}")
    suspend fun getUserBookings(@Path("userId") userId: String): Response<List<BookingEntity>>

    @PUT("bookings/{id}/status")
    suspend fun updateBookingStatus(
        @Path("id") id: String,
        @Body status: StatusUpdateRequest
    ): Response<BookingEntity>

    // ========== ORDERS ==========
    @POST("orders")
    suspend fun createOrder(@Body order: OrderEntity): Response<OrderEntity>

    @GET("orders/user/{userId}")
    suspend fun getUserOrders(@Path("userId") userId: String): Response<List<OrderEntity>>

    @PUT("orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: String,
        @Body status: StatusUpdateRequest
    ): Response<OrderEntity>

    // ========== PAYMENTS ==========
    @POST("payments/orange-money/initiate")
    suspend fun initiateOrangeMoneyPayment(@Body request: PaymentRequest): Response<PaymentInitResponse>

    @GET("payments/{reference}/status")
    suspend fun checkPaymentStatus(@Path("reference") reference: String): Response<PaymentStatusResponse>
}

// ========== REQUEST/RESPONSE DATA CLASSES ==========

@Serializable
data class RegisterRequest(
    val phone: String,
    val password: String,
    val name: String,
    val email: String? = null
)

@Serializable
data class LoginRequest(
    val phone: String,
    val password: String
)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val phone: String,
    val email: String?,
    val role: String
)

@Serializable
data class StatusUpdateRequest(
    val status: String,
    val reason: String? = null
)

@Serializable
data class PaymentRequest(
    val amount: Int,
    val currency: String = "OUV",
    val orderId: String,
    val returnUrl: String,
    val cancelUrl: String,
    val notificationUrl: String
)

@Serializable
data class PaymentInitResponse(
    val paymentUrl: String,
    val paymentToken: String,
    val reference: String
)

@Serializable
data class PaymentStatusResponse(
    val reference: String,
    val status: String,
    val amount: Int,
    val paidAt: Long? = null
)

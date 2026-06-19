package com.tourismup.rca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourismup.rca.data.local.entity.BookingEntity
import com.tourismup.rca.data.local.entity.PaymentStatus
import com.tourismup.rca.data.repository.TourismUpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val repository: TourismUpRepository
) : ViewModel() {

    private val _bookingState = MutableStateFlow<BookingState>(BookingState.Idle)
    val bookingState: StateFlow<BookingState> = _bookingState.asStateFlow()

    private val _userBookings = MutableStateFlow<List<BookingEntity>>(emptyList())
    val userBookings: StateFlow<List<BookingEntity>> = _userBookings.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun createBooking(
        userId: String,
        circuitId: String,
        circuitTitle: String,
        guideId: String,
        guideName: String,
        bookingDate: Long,
        participantCount: Int,
        pricePerPerson: Int,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _bookingState.value = BookingState.Processing

            val totalPrice = participantCount * pricePerPerson

            val booking = BookingEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                circuitId = circuitId,
                circuitTitle = circuitTitle,
                guideId = guideId,
                guideName = guideName,
                bookingDate = bookingDate,
                participantCount = participantCount,
                totalPriceFcfa = totalPrice,
                paymentMethod = paymentMethod,
                paymentStatus = if (paymentMethod == "cash") PaymentStatus.PENDING else PaymentStatus.PROCESSING
            )

            val result = repository.createBooking(booking)

            result.fold(
                onSuccess = {
                    _bookingState.value = BookingState.Success(it)
                    loadUserBookings(userId)
                },
                onFailure = { error ->
                    _bookingState.value = BookingState.Error(error.message ?: "Erreur de réservation")
                }
            )

            _isLoading.value = false
        }
    }

    fun loadUserBookings(userId: String) {
        viewModelScope.launch {
            repository.getUserBookings(userId).collect { bookings ->
                _userBookings.value = bookings
            }
        }
    }

    fun resetState() {
        _bookingState.value = BookingState.Idle
    }

    sealed class BookingState {
        object Idle : BookingState()
        object Processing : BookingState()
        data class Success(val booking: BookingEntity) : BookingState()
        data class Error(val message: String) : BookingState()
    }
}

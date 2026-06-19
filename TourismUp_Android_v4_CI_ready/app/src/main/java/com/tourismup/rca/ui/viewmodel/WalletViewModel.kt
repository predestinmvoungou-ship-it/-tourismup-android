package com.tourismup.rca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourismup.rca.data.local.entity.WalletTransactionEntity
import com.tourismup.rca.data.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val walletRepository: WalletRepository
) : ViewModel() {

    private val _walletBalance = MutableStateFlow(0)
    val walletBalance: StateFlow<Int> = _walletBalance.asStateFlow()

    private val _transactions = MutableStateFlow<List<WalletTransactionEntity>>(emptyList())
    val transactions: StateFlow<List<WalletTransactionEntity>> = _transactions.asStateFlow()

    private val _depositState = MutableStateFlow<DepositState>(DepositState.Idle)
    val depositState: StateFlow<DepositState> = _depositState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadWalletData(userId: String) {
        viewModelScope.launch {
            walletRepository.getWalletBalance(userId).collect { balance ->
                _walletBalance.value = balance
            }
        }
        viewModelScope.launch {
            walletRepository.getTransactionHistory(userId).collect { history ->
                _transactions.value = history
            }
        }
    }

    // ========== RECHARGE ORANGE MONEY ==========
    fun depositWithOrangeMoney(userId: String, amount: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _depositState.value = DepositState.Processing

            if (amount < 500) {
                _depositState.value = DepositState.Error("Montant minimum : 500 FCFA")
                _isLoading.value = false
                return@launch
            }

            val result = walletRepository.depositWithOrangeMoney(userId, amount)
            result.fold(
                onSuccess = { transaction ->
                    _depositState.value = DepositState.Pending(transaction)
                },
                onFailure = { error ->
                    _depositState.value = DepositState.Error(error.message ?: "Erreur de recharge")
                }
            )
            _isLoading.value = false
        }
    }

    // ========== RECHARGE CASH ==========
    fun depositWithCash(userId: String, amount: Int, agentCode: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _depositState.value = DepositState.Processing

            if (amount < 500) {
                _depositState.value = DepositState.Error("Montant minimum : 500 FCFA")
                _isLoading.value = false
                return@launch
            }

            if (agentCode.isBlank()) {
                _depositState.value = DepositState.Error("Code agent requis")
                _isLoading.value = false
                return@launch
            }

            val result = walletRepository.depositWithCash(userId, amount, agentCode)
            result.fold(
                onSuccess = { transaction ->
                    _depositState.value = DepositState.Pending(transaction)
                },
                onFailure = { error ->
                    _depositState.value = DepositState.Error(error.message ?: "Erreur")
                }
            )
            _isLoading.value = false
        }
    }

    // ========== CONFIRMER RECHARGE ==========
    fun confirmDeposit(transactionId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = walletRepository.confirmDeposit(transactionId)
            result.fold(
                onSuccess = {
                    _depositState.value = DepositState.Success(it)
                },
                onFailure = { error ->
                    _depositState.value = DepositState.Error(error.message ?: "Échec confirmation")
                }
            )
            _isLoading.value = false
        }
    }

    fun resetDepositState() {
        _depositState.value = DepositState.Idle
    }

    sealed class DepositState {
        object Idle : DepositState()
        object Processing : DepositState()
        data class Pending(val transaction: WalletTransactionEntity) : DepositState()
        data class Success(val transaction: WalletTransactionEntity) : DepositState()
        data class Error(val message: String) : DepositState()
    }
}

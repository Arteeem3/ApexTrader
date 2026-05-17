package com.apex.trader.ui.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apex.trader.data.model.WalletBalance
import com.apex.trader.data.model.WalletTransaction
import com.apex.trader.data.repository.TradingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WalletUiState(
    val balances: List<WalletBalance> = emptyList(),
    val transactions: List<WalletTransaction> = emptyList(),
    val totalValueUsd: Double = 0.0,
    val isLoading: Boolean = true,
    val error: String? = null,
    val selectedTab: WalletTab = WalletTab.ASSETS,
)

enum class WalletTab(val label: String) {
    ASSETS("Assets"),
    ACTIVITY("Activity"),
}

class WalletViewModel(
    private val repository: TradingRepository = TradingRepository.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        loadWalletData()
    }

    fun setTab(tab: WalletTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    private fun loadWalletData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Force refresh portfolio to sync localBalances["USD"] from real API
            repository.getPortfolio()

            val balancesResult = repository.getWalletBalances()
            val transactionsResult = repository.getWalletTransactions()

            if (balancesResult.isFailure && transactionsResult.isFailure) {
                _uiState.value = WalletUiState(
                    isLoading = false,
                    error = balancesResult.exceptionOrNull()?.message ?: "Connection error",
                )
                return@launch
            }

            val balances = balancesResult.getOrDefault(emptyList())
            val transactions = transactionsResult.getOrDefault(emptyList())
            val totalValue = balances.sumOf { it.totalValue }

            _uiState.value = WalletUiState(
                balances = balances,
                transactions = transactions.sortedByDescending { it.timestamp },
                totalValueUsd = totalValue,
                isLoading = false,
            )
        }
    }

    fun refresh() {
        loadWalletData()
    }

    fun deposit(amount: Double) {
        viewModelScope.launch {
            repository.requestDeposit("USD", amount)
            loadWalletData()
        }
    }

    fun withdraw(amount: Double) {
        viewModelScope.launch {
            repository.requestWithdrawal("USD", amount)
            loadWalletData()
        }
    }
}

package com.apex.trader.ui.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apex.trader.data.model.PortfolioSummary
import com.apex.trader.data.repository.TradingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PortfolioUiState(
    val portfolio: PortfolioSummary? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
)

class PortfolioViewModel(
    private val repository: TradingRepository = TradingRepository.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PortfolioUiState())
    val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

    init {
        loadPortfolio()
    }

    private fun loadPortfolio() {
        viewModelScope.launch {
            while (isActive) {
                val result = repository.getPortfolio()
                result.fold(
                    onSuccess = { portfolio ->
                        _uiState.value = PortfolioUiState(
                            portfolio = portfolio,
                            isLoading = false,
                        )
                    },
                    onFailure = { e ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = e.message,
                        )
                    }
                )
                delay(10_000) // Refresh every 10 seconds
            }
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadPortfolio()
    }
}

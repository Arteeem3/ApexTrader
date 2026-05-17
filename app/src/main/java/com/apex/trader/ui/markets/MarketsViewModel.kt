package com.apex.trader.ui.markets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apex.trader.data.model.MarketTicker
import com.apex.trader.data.repository.TradingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class SortOption { Default, Gainers, Losers, Alphabetical }

data class MarketsUiState(
    val tickers: List<MarketTicker> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val sortOption: SortOption = SortOption.Default,
)

class MarketsViewModel(
    private val repository: TradingRepository = TradingRepository.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MarketsUiState())
    val uiState: StateFlow<MarketsUiState> = _uiState.asStateFlow()

    constructor(repo: TradingRepository, dummy: Unit = Unit) : this(repo)

    init {
        loadTickers()
    }

    fun setRepository(repo: TradingRepository) {
        // Re-init with new repo (used when passing from auth)
    }

    private fun loadTickers() {
        viewModelScope.launch {
            while (isActive) {
                val result = repository.getMarketTickers()
                result.fold(
                    onSuccess = { tickers ->
                        val sortedTickers = when (_uiState.value.sortOption) {
                            SortOption.Gainers -> tickers.sortedByDescending { it.changePercent }
                            SortOption.Losers -> tickers.sortedBy { it.changePercent }
                            SortOption.Alphabetical -> tickers.sortedBy { it.symbol }
                            SortOption.Default -> tickers
                        }
                        _uiState.value = _uiState.value.copy(
                            tickers = sortedTickers,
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
                delay(5_000) // Refresh every 5 seconds
            }
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadTickers()
    }

    fun setSortOption(option: SortOption) {
        _uiState.value = _uiState.value.copy(sortOption = option)
        val sortedTickers = when (option) {
            SortOption.Gainers -> _uiState.value.tickers.sortedByDescending { it.changePercent }
            SortOption.Losers -> _uiState.value.tickers.sortedBy { it.changePercent }
            SortOption.Alphabetical -> _uiState.value.tickers.sortedBy { it.symbol }
            SortOption.Default -> _uiState.value.tickers.sortedBy { it.symbol } // fallback, should reload
        }
        _uiState.value = _uiState.value.copy(tickers = sortedTickers)
    }
}

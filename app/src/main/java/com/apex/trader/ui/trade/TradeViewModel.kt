package com.apex.trader.ui.trade

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apex.trader.data.model.*
import com.apex.trader.data.repository.TradingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class TradeUiState(
    val symbol: String = "SBER",
    val symbolName: String = "Сбербанк",
    val currentPrice: Double = 307.45,
    val changePercent: Double = 1.24,
    val orderType: OrderType = OrderType.MARKET,
    val amount: String = "",
    val limitPrice: String = "",
    val available: Double = 0.4500,
    val estimatedValue: Double = 0.0,
    val isSubmitting: Boolean = false,
    val orderSuccess: Boolean = false,
    val error: String? = null,
    val selectedInterval: String = "1m",
    val availableTickers: List<MarketTicker> = emptyList(),
    val priceHistory: List<PricePoint> = emptyList(),
    val isLoadingHistory: Boolean = false,
    val scrolledPricePoint: PricePoint? = null,
)

class TradeViewModel(
    private val repository: TradingRepository = TradingRepository.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TradeUiState())
    val uiState: StateFlow<TradeUiState> = _uiState.asStateFlow()

    init {
        loadTickers()
        loadPriceHistory()
        observeLiveQuotes()
        updateAvailableAmount()
    }

    private fun observeLiveQuotes() {
        viewModelScope.launch {
            repository.observeQuotes(listOf(_uiState.value.symbol)).collectLatest { quote ->
                if (quote.symbol == _uiState.value.symbol) {
                    val price = quote.price.toDoubleOrNull() ?: _uiState.value.currentPrice
                    val change = quote.change24h.toDoubleOrNull() ?: _uiState.value.changePercent
                    
                    _uiState.value = _uiState.value.copy(
                        currentPrice = price,
                        changePercent = change
                    )
                    updateAvailableAmount()
                }
            }
        }
    }

    private fun updateAvailableAmount() {
        viewModelScope.launch {
            val symbol = _uiState.value.symbol
            val portfolio = repository.getPortfolio().getOrNull()
            val cash = portfolio?.cashBalance ?: 0.0
            val position = portfolio?.positions?.find { it.symbol == symbol }
            
            _uiState.value = _uiState.value.copy(
                available = position?.quantity?.toDouble() ?: 0.0,
            )
        }
    }

    private fun loadTickers() {
        viewModelScope.launch {
            repository.getMarketTickers().onSuccess { tickers ->
                _uiState.value = _uiState.value.copy(availableTickers = tickers)
            }
        }
    }

    private fun loadPriceHistory() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingHistory = true)
            // Use getQuoteHistory which calls real API with fallback to mock
            repository.getQuoteHistory(state.symbol, state.selectedInterval).fold(
                onSuccess = { history ->
                    _uiState.value = _uiState.value.copy(
                        priceHistory = history,
                        isLoadingHistory = false
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoadingHistory = false)
                }
            )
        }
    }

    fun setTicker(ticker: MarketTicker) {
        _uiState.value = _uiState.value.copy(
            symbol = ticker.symbol,
            symbolName = ticker.name,
            currentPrice = ticker.price,
            changePercent = ticker.changePercent,
        )
        loadPriceHistory()
    }

    fun onOrderTypeChange(type: OrderType) {
        _uiState.value = _uiState.value.copy(orderType = type)
    }

    fun onAmountChange(value: String) {
        val amount = value.toDoubleOrNull() ?: 0.0
        val price = _uiState.value.currentPrice
        _uiState.value = _uiState.value.copy(
            amount = value,
            estimatedValue = amount * price,
            error = null,
        )
    }

    fun onLimitPriceChange(value: String) {
        _uiState.value = _uiState.value.copy(limitPrice = value, error = null)
    }

    fun onPercentageClick(percent: Double) {
        val available = _uiState.value.available
        val amount = available * percent
        onAmountChange(String.format("%.4f", amount))
    }

    fun onIntervalChange(interval: String) {
        _uiState.value = _uiState.value.copy(selectedInterval = interval)
        loadPriceHistory()
    }

    fun onScrub(point: PricePoint?) {
        _uiState.value = _uiState.value.copy(scrolledPricePoint = point)
    }

    fun submitOrder(side: OrderSide) {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.value = state.copy(error = "Введите корректное количество")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSubmitting = true, error = null)
            val order = TradeOrder(
                symbol = state.symbol,
                side = side.name,
                type = state.orderType.name,
                quantity = amount,
                price = if (state.orderType != OrderType.MARKET)
                    state.limitPrice.toDoubleOrNull() else null,
            )
            val result = repository.submitOrder(order)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        orderSuccess = true,
                        amount = "",
                        estimatedValue = 0.0,
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        error = e.message ?: "Ошибка размещения ордера",
                    )
                }
            )
        }
    }

    fun dismissSuccess() {
        _uiState.value = _uiState.value.copy(orderSuccess = false)
    }
}

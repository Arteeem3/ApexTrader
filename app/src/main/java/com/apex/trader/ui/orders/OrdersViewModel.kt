package com.apex.trader.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apex.trader.data.model.OrderRecord
import com.apex.trader.data.repository.TradingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrdersUiState(
    val orders: List<OrderRecord> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val selectedFilter: OrderFilter = OrderFilter.ALL,
)

enum class OrderFilter(val label: String) {
    ALL("All"),
    FILLED("Filled"),
    PENDING("Open"),
    CANCELLED("Cancelled"),
}

class OrdersViewModel(
    private val repository: TradingRepository = TradingRepository.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun setFilter(filter: OrderFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }

    fun getFilteredOrders(): List<OrderRecord> {
        val state = _uiState.value
        return when (state.selectedFilter) {
            OrderFilter.ALL -> state.orders
            OrderFilter.FILLED -> state.orders.filter { it.status == "FILLED" }
            OrderFilter.PENDING -> state.orders.filter { it.status == "PENDING" || it.status == "PARTIALLY_FILLED" }
            OrderFilter.CANCELLED -> state.orders.filter { it.status == "CANCELLED" || it.status == "REJECTED" }
        }
    }

    private fun loadOrders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = repository.getOrderHistory()
            result.fold(
                onSuccess = { orders ->
                    _uiState.value = OrdersUiState(
                        orders = orders.sortedByDescending { it.timestamp },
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
        }
    }

    fun refresh() {
        loadOrders()
    }
}

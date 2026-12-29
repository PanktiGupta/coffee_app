package com.neatroots.coffee_app.ui.screens.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.Order
import com.neatroots.coffee_app.domain.repository.CartRepository
import com.neatroots.coffee_app.domain.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrdersUiState(
    val isLoading: Boolean = true,
    val orders: List<Order> = emptyList(),
    val cartItemCount: Int = 0,
)

class OrdersViewModel(
    private val orderRepository: OrderRepository = AppContainer.orderRepository,
    private val cartRepository: CartRepository = AppContainer.cartRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            orderRepository.observeOrders().collect { orders ->
                _uiState.update { it.copy(isLoading = false, orders = orders) }
            }
        }
        viewModelScope.launch {
            cartRepository.observeTotalQuantity().collect { count ->
                _uiState.update { it.copy(cartItemCount = count) }
            }
        }
    }
}

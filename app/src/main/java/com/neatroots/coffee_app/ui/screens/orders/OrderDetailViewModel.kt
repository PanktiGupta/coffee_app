package com.neatroots.coffee_app.ui.screens.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.Order
import com.neatroots.coffee_app.domain.model.OrderStatus
import com.neatroots.coffee_app.domain.repository.OrderRepository
import com.neatroots.coffee_app.domain.usecase.OrderStatusRules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderDetailUiState(
    val isLoading: Boolean = true,
    val order: Order? = null,
)

class OrderDetailViewModel(
    private val orderId: String,
    private val orderRepository: OrderRepository = AppContainer.orderRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailUiState())
    val uiState: StateFlow<OrderDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            orderRepository.observeOrderById(orderId).collect { order ->
                _uiState.update { it.copy(isLoading = false, order = order) }
            }
        }
    }

    fun advanceStatus() {
        val order = _uiState.value.order ?: return
        val next = OrderStatusRules.nextStatus(order.status) ?: return
        viewModelScope.launch {
            orderRepository.updateOrderStatus(order.orderId, next)
        }
    }

    fun cancelOrder() {
        val order = _uiState.value.order ?: return
        if (!OrderStatusRules.canCancel(order.status)) return
        viewModelScope.launch {
            orderRepository.updateOrderStatus(order.orderId, OrderStatus.CANCELLED)
        }
    }

    companion object {
        fun provideFactory(orderId: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return OrderDetailViewModel(orderId = orderId) as T
                }
            }
    }
}

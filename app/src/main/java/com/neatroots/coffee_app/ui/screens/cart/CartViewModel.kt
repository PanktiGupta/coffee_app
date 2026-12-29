package com.neatroots.coffee_app.ui.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CartSummary
import com.neatroots.coffee_app.domain.repository.CartRepository
import com.neatroots.coffee_app.domain.usecase.CalculateCartSummaryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartUiState(
    val isLoading: Boolean = true,
    val summary: CartSummary = CartSummary(),
    val errorMessage: String? = null,
)

class CartViewModel(
    private val cartRepository: CartRepository = AppContainer.cartRepository,
    private val cartSummaryUseCase: CalculateCartSummaryUseCase = AppContainer.calculateCartSummaryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                cartRepository.observeCartItems().collect { items ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            summary = cartSummaryUseCase(items),
                            errorMessage = null,
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Unable to load your bag.",
                    )
                }
            }
        }
    }

    fun increaseQuantity(item: CartItem) {
        viewModelScope.launch {
            cartRepository.updateQuantity(item.id, item.customization.quantity + 1)
        }
    }

    fun decreaseQuantity(item: CartItem) {
        viewModelScope.launch {
            cartRepository.updateQuantity(item.id, item.customization.quantity - 1)
        }
    }

    fun removeItem(item: CartItem) {
        viewModelScope.launch {
            cartRepository.removeItem(item.id)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            cartRepository.clearCart()
        }
    }
}

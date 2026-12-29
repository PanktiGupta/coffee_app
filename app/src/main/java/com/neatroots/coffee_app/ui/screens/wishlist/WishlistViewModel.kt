package com.neatroots.coffee_app.ui.screens.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.repository.CartRepository
import com.neatroots.coffee_app.domain.repository.WishlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WishlistUiState(
    val isLoading: Boolean = true,
    val items: List<CoffeeProduct> = emptyList(),
    val cartItemCount: Int = 0,
)

class WishlistViewModel(
    private val wishlistRepository: WishlistRepository = AppContainer.wishlistRepository,
    private val cartRepository: CartRepository = AppContainer.cartRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            wishlistRepository.observeWishlistedProducts().collect { products ->
                _uiState.update { it.copy(isLoading = false, items = products) }
            }
        }
        viewModelScope.launch {
            cartRepository.observeTotalQuantity().collect { count ->
                _uiState.update { it.copy(cartItemCount = count) }
            }
        }
    }

    fun removeFromWishlist(productId: Int) {
        viewModelScope.launch {
            wishlistRepository.removeFromWishlist(productId)
        }
    }

    fun addToCart(product: CoffeeProduct) {
        viewModelScope.launch {
            cartRepository.addToCart(product, CoffeeCustomization())
        }
    }
}

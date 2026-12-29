package com.neatroots.coffee_app.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.model.CoffeeSize
import com.neatroots.coffee_app.domain.model.MilkOption
import com.neatroots.coffee_app.domain.model.SugarLevel
import com.neatroots.coffee_app.domain.repository.CartRepository
import com.neatroots.coffee_app.domain.repository.CoffeeRepository
import com.neatroots.coffee_app.domain.repository.WishlistRepository
import com.neatroots.coffee_app.domain.usecase.CalculateCoffeePriceUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = true,
    val product: CoffeeProduct? = null,
    val customization: CoffeeCustomization = CoffeeCustomization(),
    val unitPriceInr: Double = 0.0,
    val totalPriceInr: Double = 0.0,
    val isWishlisted: Boolean = false,
    val errorMessage: String? = null,
)

class DetailViewModel(
    private val productId: Int,
    private val coffeeRepository: CoffeeRepository = AppContainer.coffeeRepository,
    private val cartRepository: CartRepository = AppContainer.cartRepository,
    private val wishlistRepository: WishlistRepository = AppContainer.wishlistRepository,
    private val priceUseCase: CalculateCoffeePriceUseCase = AppContainer.calculateCoffeePriceUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
        observeWishlist()
    }

    private fun loadProduct() {
        viewModelScope.launch {
            val product = coffeeRepository.getProductById(productId)
            if (product == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "We couldn't find that coffee.",
                    )
                }
            } else {
                val initial = CoffeeCustomization()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        product = product,
                        customization = initial,
                        unitPriceInr = priceUseCase.calculateUnitPrice(product.basePriceInr, initial),
                        totalPriceInr = priceUseCase.calculateTotalPrice(product.basePriceInr, initial),
                        errorMessage = null,
                    )
                }
            }
        }
    }

    private fun observeWishlist() {
        viewModelScope.launch {
            wishlistRepository.observeWishlistIds().collect { ids ->
                _uiState.update { it.copy(isWishlisted = productId in ids) }
            }
        }
    }

    fun selectSize(size: CoffeeSize) = updateCustomization { it.copy(size = size) }

    fun selectMilk(milk: MilkOption) = updateCustomization { it.copy(milk = milk) }

    fun selectSugar(sugarLevel: SugarLevel) = updateCustomization { it.copy(sugarLevel = sugarLevel) }

    fun toggleExtraShot() = updateCustomization {
        it.copy(extraEspressoShot = !it.extraEspressoShot)
    }

    fun toggleExtraWhippedCream() = updateCustomization {
        it.copy(extraWhippedCream = !it.extraWhippedCream)
    }

    fun increaseQuantity() = updateCustomization { current ->
        val next = (current.quantity + 1).coerceAtMost(CalculateCoffeePriceUseCase.MAX_QUANTITY)
        current.copy(quantity = next)
    }

    fun decreaseQuantity() = updateCustomization { current ->
        val next = (current.quantity - 1).coerceAtLeast(CalculateCoffeePriceUseCase.MIN_QUANTITY)
        current.copy(quantity = next)
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            wishlistRepository.toggleWishlist(productId)
        }
    }

    fun addCurrentSelectionToCart(onAdded: () -> Unit) {
        val current = _uiState.value
        val product = current.product ?: return
        viewModelScope.launch {
            cartRepository.addToCart(product, current.customization)
            onAdded()
        }
    }

    private fun updateCustomization(transform: (CoffeeCustomization) -> CoffeeCustomization) {
        _uiState.update { current ->
            val product = current.product ?: return@update current
            val updated = transform(current.customization)
            current.copy(
                customization = updated,
                unitPriceInr = priceUseCase.calculateUnitPrice(product.basePriceInr, updated),
                totalPriceInr = priceUseCase.calculateTotalPrice(product.basePriceInr, updated),
            )
        }
    }

    companion object {
        fun provideFactory(productId: Int): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DetailViewModel(productId = productId) as T
                }
            }
    }
}

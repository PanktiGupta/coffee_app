package com.neatroots.coffee_app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.CoffeeCategory
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.model.SortOption
import com.neatroots.coffee_app.domain.repository.CartRepository
import com.neatroots.coffee_app.domain.repository.CoffeeRepository
import com.neatroots.coffee_app.domain.repository.WishlistRepository
import com.neatroots.coffee_app.domain.usecase.FilterCoffeesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeUiState(
    val greeting: String = "Good morning",
    val deliveryLocation: String = "Indiranagar, Bengaluru",
    val isLoading: Boolean = true,
    val allProducts: List<CoffeeProduct> = emptyList(),
    val filteredProducts: List<CoffeeProduct> = emptyList(),
    val popularProducts: List<CoffeeProduct> = emptyList(),
    val bestSellers: List<CoffeeProduct> = emptyList(),
    val recommendedProducts: List<CoffeeProduct> = emptyList(),
    val newArrivals: List<CoffeeProduct> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: CoffeeCategory? = null,
    val wishlistedIds: Set<Int> = emptySet(),
    val cartItemCount: Int = 0,
    val errorMessage: String? = null,
) {
    val isFiltering: Boolean
        get() = searchQuery.isNotBlank() || selectedCategory != null
}

class HomeViewModel(
    private val coffeeRepository: CoffeeRepository = AppContainer.coffeeRepository,
    private val cartRepository: CartRepository = AppContainer.cartRepository,
    private val wishlistRepository: WishlistRepository = AppContainer.wishlistRepository,
    private val filterCoffeesUseCase: FilterCoffeesUseCase = AppContainer.filterCoffeesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(greeting = computeGreeting()),
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeCatalog()
        observeWishlist()
        observeCartCount()
    }

    private fun observeCatalog() {
        viewModelScope.launch {
            try {
                coffeeRepository.observeProducts().collect { products ->
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            allProducts = products,
                            filteredProducts = filterCoffeesUseCase(
                                products = products,
                                query = current.searchQuery,
                                selectedCategory = current.selectedCategory,
                                sortOption = SortOption.POPULAR,
                            ),
                            popularProducts = products.filter { it.isPopular },
                            bestSellers = products.filter { it.isBestSeller },
                            recommendedProducts = products.filter { it.isRecommended },
                            newArrivals = products.filter { it.isNewArrival },
                            errorMessage = null,
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Unable to load coffee menu.",
                    )
                }
            }
        }
    }

    private fun observeWishlist() {
        viewModelScope.launch {
            wishlistRepository.observeWishlistIds().collect { ids ->
                _uiState.update { it.copy(wishlistedIds = ids) }
            }
        }
    }

    private fun observeCartCount() {
        viewModelScope.launch {
            cartRepository.observeTotalQuantity().collect { count ->
                _uiState.update { it.copy(cartItemCount = count) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredProducts = filterCoffeesUseCase(
                    products = current.allProducts,
                    query = query,
                    selectedCategory = current.selectedCategory,
                    sortOption = SortOption.POPULAR,
                ),
            )
        }
    }

    fun onCategorySelected(category: CoffeeCategory?) {
        _uiState.update { current ->
            current.copy(
                selectedCategory = category,
                filteredProducts = filterCoffeesUseCase(
                    products = current.allProducts,
                    query = current.searchQuery,
                    selectedCategory = category,
                    sortOption = SortOption.POPULAR,
                ),
            )
        }
    }

    fun clearFilters() {
        _uiState.update { current ->
            current.copy(
                searchQuery = "",
                selectedCategory = null,
                filteredProducts = current.allProducts,
            )
        }
    }

    fun toggleWishlist(productId: Int) {
        viewModelScope.launch {
            wishlistRepository.toggleWishlist(productId)
        }
    }

    fun addToCart(product: CoffeeProduct) {
        viewModelScope.launch {
            cartRepository.addToCart(product, CoffeeCustomization())
        }
    }

    private fun computeGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Late-night brew"
        }
    }
}

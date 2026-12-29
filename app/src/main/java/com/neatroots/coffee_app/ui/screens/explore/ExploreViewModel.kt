package com.neatroots.coffee_app.ui.screens.explore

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

data class ExploreUiState(
    val isLoading: Boolean = true,
    val allProducts: List<CoffeeProduct> = emptyList(),
    val filteredProducts: List<CoffeeProduct> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: CoffeeCategory? = null,
    val selectedSort: SortOption = SortOption.POPULAR,
    val wishlistedIds: Set<Int> = emptySet(),
    val cartItemCount: Int = 0,
    val errorMessage: String? = null,
)

class ExploreViewModel(
    private val coffeeRepository: CoffeeRepository = AppContainer.coffeeRepository,
    private val cartRepository: CartRepository = AppContainer.cartRepository,
    private val wishlistRepository: WishlistRepository = AppContainer.wishlistRepository,
    private val filterCoffeesUseCase: FilterCoffeesUseCase = AppContainer.filterCoffeesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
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
                                sortOption = current.selectedSort,
                            ),
                            errorMessage = null,
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Unable to load coffees.",
                    )
                }
            }
        }
        viewModelScope.launch {
            wishlistRepository.observeWishlistIds().collect { ids ->
                _uiState.update { it.copy(wishlistedIds = ids) }
            }
        }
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
                    sortOption = current.selectedSort,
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
                    sortOption = current.selectedSort,
                ),
            )
        }
    }

    fun onSortSelected(sortOption: SortOption) {
        _uiState.update { current ->
            current.copy(
                selectedSort = sortOption,
                filteredProducts = filterCoffeesUseCase(
                    products = current.allProducts,
                    query = current.searchQuery,
                    selectedCategory = current.selectedCategory,
                    sortOption = sortOption,
                ),
            )
        }
    }

    fun clearFilters() {
        _uiState.update { current ->
            current.copy(
                searchQuery = "",
                selectedCategory = null,
                selectedSort = SortOption.POPULAR,
                filteredProducts = filterCoffeesUseCase(
                    products = current.allProducts,
                    query = "",
                    selectedCategory = null,
                    sortOption = SortOption.POPULAR,
                ),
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
}

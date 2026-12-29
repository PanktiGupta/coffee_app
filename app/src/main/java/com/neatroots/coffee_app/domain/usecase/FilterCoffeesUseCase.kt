package com.neatroots.coffee_app.domain.usecase

import com.neatroots.coffee_app.domain.model.CoffeeCategory
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.model.SortOption

class FilterCoffeesUseCase {

    operator fun invoke(
        products: List<CoffeeProduct>,
        query: String = "",
        selectedCategory: CoffeeCategory? = null,
        sortOption: SortOption = SortOption.POPULAR,
    ): List<CoffeeProduct> {
        val trimmedQuery = query.trim()

        val filtered = products.filter { product ->
            val matchesCategory = selectedCategory == null || product.category == selectedCategory
            val matchesQuery = trimmedQuery.isEmpty() ||
                product.name.contains(trimmedQuery, ignoreCase = true) ||
                product.shortDescription.contains(trimmedQuery, ignoreCase = true) ||
                product.category.displayName.contains(trimmedQuery, ignoreCase = true) ||
                product.ingredients.any { it.contains(trimmedQuery, ignoreCase = true) }

            matchesCategory && matchesQuery
        }

        return when (sortOption) {
            SortOption.POPULAR -> filtered.sortedWith(
                compareByDescending<CoffeeProduct> { it.isPopular }
                    .thenByDescending { it.isBestSeller }
                    .thenBy { it.name },
            )
            SortOption.PRICE_LOW_TO_HIGH -> filtered.sortedWith(
                compareBy<CoffeeProduct> { it.basePriceInr }.thenBy { it.name },
            )
            SortOption.PRICE_HIGH_TO_LOW -> filtered.sortedWith(
                compareByDescending<CoffeeProduct> { it.basePriceInr }.thenBy { it.name },
            )
            SortOption.NEW_ARRIVALS -> filtered.sortedWith(
                compareByDescending<CoffeeProduct> { it.isNewArrival }.thenBy { it.name },
            )
        }
    }
}

package com.neatroots.coffee_app.data.repository

import com.neatroots.coffee_app.data.local.CoffeeCatalogDataSource
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.repository.CoffeeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class LocalCoffeeRepository(
    private val products: List<CoffeeProduct> = CoffeeCatalogDataSource.products,
) : CoffeeRepository {

    override fun observeProducts(): Flow<List<CoffeeProduct>> = flowOf(products)

    override suspend fun getProductById(productId: Int): CoffeeProduct? =
        products.firstOrNull { it.id == productId }
}

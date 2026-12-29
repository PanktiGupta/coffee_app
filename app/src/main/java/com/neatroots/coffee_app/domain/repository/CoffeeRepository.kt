package com.neatroots.coffee_app.domain.repository

import com.neatroots.coffee_app.domain.model.CoffeeProduct
import kotlinx.coroutines.flow.Flow

interface CoffeeRepository {
    fun observeProducts(): Flow<List<CoffeeProduct>>
    suspend fun getProductById(productId: Int): CoffeeProduct?
}

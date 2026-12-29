package com.neatroots.coffee_app.data.repository

import com.neatroots.coffee_app.data.local.CoffeeCatalogDataSource
import com.neatroots.coffee_app.data.local.db.CoffeeDao
import com.neatroots.coffee_app.data.local.db.toDomain
import com.neatroots.coffee_app.data.local.db.toEntity
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.repository.CoffeeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class RoomCoffeeRepository(
    private val coffeeDao: CoffeeDao,
) : CoffeeRepository {

    private var syncedThisSession = false

    override fun observeProducts(): Flow<List<CoffeeProduct>> =
        coffeeDao.observeAll()
            .onStart { ensureSeeded() }
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun getProductById(productId: Int): CoffeeProduct? {
        ensureSeeded()
        return coffeeDao.getById(productId)?.toDomain()
    }

    private suspend fun ensureSeeded() {
        // Keep coffee_products synced with the bundled catalog without wiping Cart/Wishlist tables.
        if (!syncedThisSession) {
            coffeeDao.insertAll(CoffeeCatalogDataSource.products.map { it.toEntity() })
            syncedThisSession = true
        }
    }
}

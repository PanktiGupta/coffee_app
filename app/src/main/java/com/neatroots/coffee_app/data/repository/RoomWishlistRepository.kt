package com.neatroots.coffee_app.data.repository

import com.neatroots.coffee_app.data.local.db.WishlistDao
import com.neatroots.coffee_app.data.local.db.WishlistItemEntity
import com.neatroots.coffee_app.data.local.db.toDomain
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.repository.WishlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomWishlistRepository(
    private val wishlistDao: WishlistDao,
) : WishlistRepository {

    override fun observeWishlistIds(): Flow<Set<Int>> =
        wishlistDao.observeProductIds().map { it.toSet() }

    override fun observeWishlistedProducts(): Flow<List<CoffeeProduct>> =
        wishlistDao.observeWishlistedProducts().map { entities -> entities.map { it.toDomain() } }

    override suspend fun toggleWishlist(productId: Int) {
        if (wishlistDao.exists(productId)) {
            wishlistDao.deleteByProductId(productId)
        } else {
            wishlistDao.insert(
                WishlistItemEntity(
                    productId = productId,
                    addedAtEpochMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun removeFromWishlist(productId: Int) {
        wishlistDao.deleteByProductId(productId)
    }
}

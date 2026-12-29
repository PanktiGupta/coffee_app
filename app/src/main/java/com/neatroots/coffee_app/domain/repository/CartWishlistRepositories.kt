package com.neatroots.coffee_app.domain.repository

import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCartItems(): Flow<List<CartItem>>
    fun observeTotalQuantity(): Flow<Int>
    suspend fun addToCart(product: CoffeeProduct, customization: CoffeeCustomization)
    suspend fun updateQuantity(cartItemId: Long, newQuantity: Int)
    suspend fun removeItem(cartItemId: Long)
    suspend fun clearCart()
}

interface WishlistRepository {
    fun observeWishlistIds(): Flow<Set<Int>>
    fun observeWishlistedProducts(): Flow<List<CoffeeProduct>>
    suspend fun toggleWishlist(productId: Int)
    suspend fun removeFromWishlist(productId: Int)
}

package com.neatroots.coffee_app.data.repository

import com.neatroots.coffee_app.data.local.db.CartDao
import com.neatroots.coffee_app.data.local.db.CartItemEntity
import com.neatroots.coffee_app.data.local.db.toDomain
import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.model.buildCustomizationKey
import com.neatroots.coffee_app.domain.repository.CartRepository
import com.neatroots.coffee_app.domain.usecase.CalculateCoffeePriceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCartRepository(
    private val cartDao: CartDao,
    private val priceUseCase: CalculateCoffeePriceUseCase,
) : CartRepository {

    override fun observeCartItems(): Flow<List<CartItem>> =
        cartDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeTotalQuantity(): Flow<Int> =
        cartDao.observeTotalQuantity()

    override suspend fun addToCart(product: CoffeeProduct, customization: CoffeeCustomization) {
        val clampedQty = customization.quantity.coerceIn(
            CalculateCoffeePriceUseCase.MIN_QUANTITY,
            CalculateCoffeePriceUseCase.MAX_QUANTITY,
        )
        val normalized = customization.copy(quantity = clampedQty)
        val unitPrice = priceUseCase.calculateUnitPrice(product.basePriceInr, normalized)
        val key = buildCustomizationKey(product.id, normalized)

        val existing = cartDao.getByCustomizationKey(key)
        if (existing != null) {
            val mergedQty = (existing.quantity + clampedQty)
                .coerceAtMost(CalculateCoffeePriceUseCase.MAX_QUANTITY)
            cartDao.updateQuantity(existing.id, mergedQty)
        } else {
            cartDao.insert(
                CartItemEntity(
                    productId = product.id,
                    productName = product.name,
                    productImageRes = product.imageRes,
                    sizeName = normalized.size.name,
                    milkName = normalized.milk.name,
                    sugarLevelName = normalized.sugarLevel.name,
                    extraEspressoShot = normalized.extraEspressoShot,
                    extraWhippedCream = normalized.extraWhippedCream,
                    unitPriceInr = unitPrice,
                    quantity = clampedQty,
                    customizationKey = key,
                    addedAtEpochMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun updateQuantity(cartItemId: Long, newQuantity: Int) {
        if (newQuantity < CalculateCoffeePriceUseCase.MIN_QUANTITY) {
            cartDao.deleteById(cartItemId)
        } else {
            val clamped = newQuantity.coerceAtMost(CalculateCoffeePriceUseCase.MAX_QUANTITY)
            cartDao.updateQuantity(cartItemId, clamped)
        }
    }

    override suspend fun removeItem(cartItemId: Long) {
        cartDao.deleteById(cartItemId)
    }

    override suspend fun clearCart() {
        cartDao.clearAll()
    }
}

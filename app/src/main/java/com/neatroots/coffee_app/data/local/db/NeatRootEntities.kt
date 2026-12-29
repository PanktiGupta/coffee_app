package com.neatroots.coffee_app.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "coffee_products")
data class CoffeeProductEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val shortDescription: String,
    val fullDescription: String,
    val basePriceInr: Double,
    val categoryName: String,
    val imageRes: Int,
    val ingredientsCsv: String,
    val isPopular: Boolean,
    val isBestSeller: Boolean,
    val isNewArrival: Boolean,
    val isRecommended: Boolean,
    val isHotAvailable: Boolean,
    val isIcedAvailable: Boolean,
    val rating: Double?,
)

@Entity(
    tableName = "cart_items",
    indices = [Index(value = ["customizationKey"], unique = true)],
)
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Int,
    val productName: String,
    val productImageRes: Int,
    val sizeName: String,
    val milkName: String,
    val sugarLevelName: String,
    val extraEspressoShot: Boolean,
    val extraWhippedCream: Boolean,
    val unitPriceInr: Double,
    val quantity: Int,
    /** Unique key combining productId + customization options to merge duplicates safely. */
    val customizationKey: String,
    val addedAtEpochMs: Long,
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: Int,
    val addedAtEpochMs: Long,
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val statusName: String,
    val subtotalInr: Double,
    val taxInr: Double,
    val deliveryFeeInr: Double,
    val totalInr: Double,
    val paymentMethod: String,
    val deliveryType: String,
    val deliveryAddress: String,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "order_items",
    indices = [Index(value = ["orderId"])],
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderId: String,
    val productId: Int,
    val productName: String,
    val productImageRes: Int,
    val customizationSummary: String,
    val unitPriceInr: Double,
    val quantity: Int,
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val recipientName: String,
    val addressLine: String,
    val city: String,
    val pincode: String,
    val isDefault: Boolean,
)

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)],
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: String,
    val createdAtEpochMs: Long,
)

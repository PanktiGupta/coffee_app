package com.neatroots.coffee_app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CoffeeDao {
    @Query("SELECT * FROM coffee_products ORDER BY id ASC")
    fun observeAll(): Flow<List<CoffeeProductEntity>>

    @Query("SELECT * FROM coffee_products WHERE id = :productId LIMIT 1")
    suspend fun getById(productId: Int): CoffeeProductEntity?

    @Query("SELECT COUNT(*) FROM coffee_products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CoffeeProductEntity>)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY addedAtEpochMs DESC")
    fun observeAll(): Flow<List<CartItemEntity>>

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items")
    fun observeTotalQuantity(): Flow<Int>

    @Query("SELECT * FROM cart_items WHERE customizationKey = :key LIMIT 1")
    suspend fun getByCustomizationKey(key: String): CartItemEntity?

    @Query("SELECT * FROM cart_items WHERE id = :cartItemId LIMIT 1")
    suspend fun getById(cartItemId: Long): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CartItemEntity): Long

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :cartItemId")
    suspend fun updateQuantity(cartItemId: Long, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :cartItemId")
    suspend fun deleteById(cartItemId: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clearAll()
}

@Dao
interface WishlistDao {
    @Query("SELECT productId FROM wishlist_items ORDER BY addedAtEpochMs DESC")
    fun observeProductIds(): Flow<List<Int>>

    @Query(
        """
        SELECT p.* FROM coffee_products p
        INNER JOIN wishlist_items w ON p.id = w.productId
        ORDER BY w.addedAtEpochMs DESC
        """,
    )
    fun observeWishlistedProducts(): Flow<List<CoffeeProductEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist_items WHERE productId = :productId)")
    suspend fun exists(productId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WishlistItemEntity)

    @Query("DELETE FROM wishlist_items WHERE productId = :productId")
    suspend fun deleteByProductId(productId: Int)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtEpochMs DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE orderId = :orderId LIMIT 1")
    fun observeOrderById(orderId: String): Flow<OrderEntity?>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getItemsForOrder(orderId: String): List<OrderItemEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query("UPDATE orders SET statusName = :statusName WHERE orderId = :orderId")
    suspend fun updateStatus(orderId: String, statusName: String)
}

@Dao
interface AddressDao {
    @Query("SELECT * FROM addresses ORDER BY isDefault DESC, id DESC")
    fun observeAll(): Flow<List<AddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(address: AddressEntity): Long

    @Query("DELETE FROM addresses WHERE id = :addressId")
    suspend fun deleteById(addressId: Long)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)
}

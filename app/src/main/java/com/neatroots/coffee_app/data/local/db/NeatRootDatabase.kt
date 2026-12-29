package com.neatroots.coffee_app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CoffeeProductEntity::class,
        CartItemEntity::class,
        WishlistItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        AddressEntity::class,
        UserEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class NeatRootDatabase : RoomDatabase() {
    abstract fun coffeeDao(): CoffeeDao
    abstract fun cartDao(): CartDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun orderDao(): OrderDao
    abstract fun addressDao(): AddressDao
    abstract fun userDao(): UserDao

    companion object {
        private const val DB_NAME = "neatroot_coffee.db"

        @Volatile
        private var instance: NeatRootDatabase? = null

        fun getInstance(context: Context): NeatRootDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NeatRootDatabase::class.java,
                    DB_NAME,
                ).build().also { instance = it }
            }
        }
    }
}

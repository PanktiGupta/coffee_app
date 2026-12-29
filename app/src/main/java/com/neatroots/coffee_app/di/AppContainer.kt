package com.neatroots.coffee_app.di

import android.content.Context
import com.neatroots.coffee_app.data.local.ThemePreferences
import com.neatroots.coffee_app.data.local.db.NeatRootDatabase
import com.neatroots.coffee_app.data.location.LocationTracker
import com.neatroots.coffee_app.data.repository.LocalAuthRepository
import com.neatroots.coffee_app.data.repository.LocalCoffeeRepository
import com.neatroots.coffee_app.data.repository.RoomCartRepository
import com.neatroots.coffee_app.data.repository.RoomCoffeeRepository
import com.neatroots.coffee_app.data.repository.RoomOrderRepository
import com.neatroots.coffee_app.data.repository.RoomWishlistRepository
import com.neatroots.coffee_app.domain.repository.AuthRepository
import com.neatroots.coffee_app.domain.repository.CartRepository
import com.neatroots.coffee_app.domain.repository.CoffeeRepository
import com.neatroots.coffee_app.domain.repository.OrderRepository
import com.neatroots.coffee_app.domain.repository.WishlistRepository
import com.neatroots.coffee_app.domain.usecase.CalculateCartSummaryUseCase
import com.neatroots.coffee_app.domain.usecase.CalculateCheckoutTotalsUseCase
import com.neatroots.coffee_app.domain.usecase.CalculateCoffeePriceUseCase
import com.neatroots.coffee_app.domain.usecase.FilterCoffeesUseCase

/**
 * Lightweight dependency container initialized in [com.neatroots.coffee_app.NeatRootApplication].
 * Exposes repository interfaces so UI and ViewModels stay decoupled from Room/Retrofit details.
 */
object AppContainer {
    private var database: NeatRootDatabase? = null

    val calculateCoffeePriceUseCase: CalculateCoffeePriceUseCase by lazy {
        CalculateCoffeePriceUseCase()
    }
    val calculateCartSummaryUseCase: CalculateCartSummaryUseCase by lazy {
        CalculateCartSummaryUseCase()
    }
    val calculateCheckoutTotalsUseCase: CalculateCheckoutTotalsUseCase by lazy {
        CalculateCheckoutTotalsUseCase()
    }
    val filterCoffeesUseCase: FilterCoffeesUseCase by lazy {
        FilterCoffeesUseCase()
    }

    lateinit var coffeeRepository: CoffeeRepository
        private set
    lateinit var cartRepository: CartRepository
        private set
    lateinit var wishlistRepository: WishlistRepository
        private set
    lateinit var orderRepository: OrderRepository
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var themePreferences: ThemePreferences
        private set
    lateinit var locationTracker: LocationTracker
        private set

    fun initialize(context: Context) {
        if (database != null) return
        val appContext = context.applicationContext
        val db = NeatRootDatabase.getInstance(appContext)
        database = db
        coffeeRepository = RoomCoffeeRepository(db.coffeeDao())
        cartRepository = RoomCartRepository(db.cartDao(), calculateCoffeePriceUseCase)
        wishlistRepository = RoomWishlistRepository(db.wishlistDao())
        orderRepository = RoomOrderRepository(db, db.orderDao(), db.cartDao())
        authRepository = LocalAuthRepository(appContext, db.userDao())
        themePreferences = ThemePreferences(appContext)
        locationTracker = LocationTracker(appContext)
    }

    /** Fallback for Compose previews if Application.onCreate has not executed. */
    fun getCoffeeRepositoryOrLocal(): CoffeeRepository =
        if (::coffeeRepository.isInitialized) coffeeRepository else LocalCoffeeRepository()
}

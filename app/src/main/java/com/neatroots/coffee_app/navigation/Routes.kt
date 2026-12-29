package com.neatroots.coffee_app.navigation

import kotlinx.serialization.Serializable

sealed class Routes {
    @Serializable
    object WelcomeScreen : Routes()

    @Serializable
    object LoginScreen : Routes()

    @Serializable
    object HomeScreen : Routes()

    @Serializable
    object ExploreScreen : Routes()

    @Serializable
    data class Detailscreen(val productId: Int) : Routes()

    @Serializable
    object CartScreen : Routes()

    @Serializable
    object CheckoutScreen : Routes()

    @Serializable
    object OrdersScreen : Routes()

    @Serializable
    data class OrderDetailScreen(
        val orderId: String,
        val justPlaced: Boolean = false,
    ) : Routes()

    @Serializable
    object ProfileScreen : Routes()

    @Serializable
    object FavouriteScreen : Routes()
}

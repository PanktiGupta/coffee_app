package com.neatroots.coffee_app.navigation

import kotlinx.serialization.Serializable


sealed class Routes {

    @Serializable
    object WelcomeScreen : Routes()
    @Serializable
    object HomeScreen : Routes()
    @Serializable
    data class Detailscreen(val productId : Int) : Routes()
    @Serializable
    object CartScreen : Routes()
    @Serializable
    object ProfileScreen : Routes()
    @Serializable
    object FavouriteScreen : Routes()
}
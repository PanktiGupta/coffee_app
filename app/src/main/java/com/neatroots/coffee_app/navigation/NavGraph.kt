package com.neatroots.coffee_app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.neatroots.coffee_app.screen.S.welcome_screen.WelcomeScreen
import com.neatroots.coffee_app.ui.screens.auth.LoginScreen
import com.neatroots.coffee_app.ui.screens.cart.CartScreen
import com.neatroots.coffee_app.ui.screens.checkout.CheckoutScreen
import com.neatroots.coffee_app.ui.screens.detail.DetailScreen
import com.neatroots.coffee_app.ui.screens.explore.ExploreScreen
import com.neatroots.coffee_app.ui.screens.home.HomeScreen
import com.neatroots.coffee_app.ui.screens.orders.OrderDetailScreen
import com.neatroots.coffee_app.ui.screens.orders.OrdersScreen
import com.neatroots.coffee_app.ui.screens.profile.ProfileScreen
import com.neatroots.coffee_app.ui.screens.wishlist.WishlistScreen

@Composable
fun NavGraph(
    onDarkHeaderChanged: (Boolean) -> Unit = {},
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val isOnDarkHeader = destination == null ||
        destination.hasRoute<Routes.WelcomeScreen>() ||
        destination.hasRoute<Routes.LoginScreen>() ||
        destination.hasRoute<Routes.HomeScreen>()

    LaunchedEffect(isOnDarkHeader) {
        onDarkHeaderChanged(isOnDarkHeader)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.WelcomeScreen,
        enterTransition = { fadeIn(animationSpec = tween(220)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
    ) {
        composable<Routes.WelcomeScreen> {
            WelcomeScreen(navController)
        }
        composable<Routes.LoginScreen> {
            LoginScreen(
                onAuthSuccess = {
                    navController.navigate(Routes.HomeScreen) {
                        popUpTo(Routes.LoginScreen) { inclusive = true }
                    }
                },
                onContinueAsGuest = {
                    navController.navigate(Routes.HomeScreen) {
                        popUpTo(Routes.LoginScreen) { inclusive = true }
                    }
                },
            )
        }
        composable<Routes.HomeScreen> {
            HomeScreen(navController)
        }
        composable<Routes.ExploreScreen> {
            ExploreScreen(navController)
        }
        composable<Routes.Detailscreen> { entry ->
            val (productId) = entry.toRoute<Routes.Detailscreen>()
            DetailScreen(productId = productId, navController = navController)
        }
        composable<Routes.CartScreen> {
            CartScreen(navController)
        }
        composable<Routes.CheckoutScreen> {
            CheckoutScreen(navController)
        }
        composable<Routes.FavouriteScreen> {
            WishlistScreen(navController)
        }
        composable<Routes.OrdersScreen> {
            OrdersScreen(navController)
        }
        composable<Routes.OrderDetailScreen> { entry ->
            val args = entry.toRoute<Routes.OrderDetailScreen>()
            OrderDetailScreen(
                orderId = args.orderId,
                justPlaced = args.justPlaced,
                navController = navController,
            )
        }
        composable<Routes.ProfileScreen> {
            ProfileScreen(navController)
        }
    }
}

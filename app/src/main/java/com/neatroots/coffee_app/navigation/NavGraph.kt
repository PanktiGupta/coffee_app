package com.neatroots.coffee_app.navigation

import androidx.compose.runtime.Composable
import com.neatroots.coffee_app.screen.S.cart_screen.CartScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.neatroots.coffee_app.models.Product
import com.neatroots.coffee_app.favourite_screen.FavouriteScreen
import com.neatroots.coffee_app.screen.S.detailScreen.DetailScreen
import com.neatroots.coffee_app.screen.S.home_screen.HomeScreen
import com.neatroots.coffee_app.screen.S.welcome_screen.WelcomeScreen
import com.neatroots.coffee_app.navigation.Routes.FavouriteScreen
@Composable
fun NavGraph(){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.WelcomeScreen){
        composable<Routes.WelcomeScreen>{
            WelcomeScreen(navController)
        }
        composable<Routes.HomeScreen>{
            HomeScreen(navController)
        }
        composable<Routes.Detailscreen>{ backStackEntry ->
            val args = backStackEntry.toRoute<Routes.Detailscreen>()
            DetailScreen(productId = args.productId, navController)
        }
        composable<Routes.CartScreen>{
            CartScreen(navController)
        }
        composable<Routes.FavouriteScreen>{
            FavouriteScreen(navController)
        }
    }
}



package com.neatroots.coffee_app.favourite_screen

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootCartBadgeButton
import com.neatroots.coffee_app.ui.components.NeatRootTopBar

@Composable
fun FavouriteScreenTopAppBar(navController: NavController) {
    NeatRootTopBar(
        title = "Wishlist",
        actions = {
            NeatRootCartBadgeButton(
                itemCount = 0,
                onClick = { navController.navigate(Routes.CartScreen) },
            )
        },
    )
}

package com.neatroots.coffee_app.screen.S.cart_screen

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.neatroots.coffee_app.ui.components.NeatRootTopBar

@Composable
fun CartScreenTopAppBar(navController: NavController) {
    NeatRootTopBar(
        title = "Cart",
        onBackClick = { navController.navigateUp() },
    )
}

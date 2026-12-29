package com.neatroots.coffee_app.favourite_screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.models.Product
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootBottomBar
import com.neatroots.coffee_app.ui.components.NeatRootEmptyState
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing

@Composable
fun FavouriteScreen(navController: NavController) {
    var favouriteItems by remember {
        mutableStateOf(
            listOf(
                Product(id = 1, name = "Espresso", discription = "Concentrated, pressurized shot with a rich crema and bold flavor", price = 160.0, imageRes = R.drawable.img),
                Product(id = 2, name = "Ristretto & Lungo", discription = "Balanced double extraction with velvety crema and sweet finish", price = 190.0, imageRes = R.drawable.img_1),
                Product(id = 3, name = "Cappuccino", discription = "Equal parts espresso, steamed milk, and airy microfoam", price = 220.0, imageRes = R.drawable.img_3),
                Product(id = 4, name = "Latte", discription = "Smooth espresso folded into silky steamed milk", price = 240.0, imageRes = R.drawable.coffee),
                Product(id = 5, name = "Macchiato", discription = "Bold espresso marked with a dollop of warm milk foam", price = 210.0, imageRes = R.drawable.img_14),
            ),
        )
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { FavouriteScreenTopAppBar(navController = navController) },
        bottomBar = {
            NeatRootBottomBar(
                navController = navController,
                currentRoute = Routes.FavouriteScreen,
            )
        },
    ) { innerPadding ->
        if (favouriteItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                NeatRootEmptyState(
                    iconRes = R.drawable.img_6,
                    title = "Your Wishlist is Empty",
                    message = "Save your favourite coffees here for quick ordering later.",
                    actionLabel = "Browse Menu",
                    onActionClick = {
                        navController.navigate(Routes.HomeScreen) {
                            popUpTo(Routes.HomeScreen) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = NeatRootSpacing.screenHorizontal),
            ) {
                items(favouriteItems, key = { it.id }) { product ->
                    FavouriteItemCart(
                        product = product,
                        onRemove = { favouriteItems = favouriteItems - product },
                        onClick = { navController.navigate(Routes.Detailscreen(productId = product.id)) },
                    )
                }
            }
        }
    }
}

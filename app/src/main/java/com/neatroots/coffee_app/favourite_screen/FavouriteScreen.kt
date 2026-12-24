package com.neatroots.coffee_app.favourite_screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.models.Product
import com.neatroots.coffee_app.screen.S.ui_components.MyButtonNavBar

@Composable
fun FavouriteScreen(navController: NavController) {
    var FavouriteItem by remember() {
        mutableStateOf(
            listOf(
                Product(
                    id = 1,
                    name = "Espresso",
                    discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                    price = 2.6,
                    imageRes = R.drawable.img
                ),
                Product(
                    id = 2,
                    name = "Ristretto & Lungo",
                    discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                    price = 3.2,
                    imageRes = R.drawable.img_1
                ),
                Product(
                    id = 3,
                    name = "Cappuccino",
                    discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                    price = 4.0,
                    imageRes = R.drawable.img_3
                ),
                Product(
                    id = 4,
                    name = "Latte",
                    discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                    price = 5.0,
                    imageRes = R.drawable.coffee
                ),
                Product(
                    id = 5,
                    name = "Macchiato",
                    discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                    price = 6.1,
                    imageRes = R.drawable.img
                )
            )
        )
    }
    Scaffold(
        topBar = { FavouriteScreenTopAppBar(navController = navController) },
        bottomBar = { MyButtonNavBar(navController = navController,"Favourites") }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(innerPadding)
        ) {
            item {
                FavouriteItem.forEach { pro ->
                    FavouriteItemCart(
                        product = pro,
                        onRemove = { FavouriteItem = FavouriteItem - pro })
                }
            }
        }
    }
}
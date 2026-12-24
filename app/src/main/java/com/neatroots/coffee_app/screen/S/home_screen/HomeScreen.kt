package com.neatroots.coffee_app.screen.S.home_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.models.Product
import com.neatroots.coffee_app.screen.S.ui_components.MyButtonNavBar

@Composable
fun HomeScreen(navController: NavController) {
    val location = "Tarwara Siwan Bihar"
    Scaffold(
        bottomBar = { MyButtonNavBar(navController,"home") }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(1f / 3f)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF303030),
                            Color(0xFF1F1F1F),
                            Color(0xFF121212)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(paddingValues = innerPadding)
        ) {
            val products = listOf(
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
                ),
                Product(
                    id = 6,
                    name = "Mocha",
                    discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                    price = 6.3,
                    imageRes = R.drawable.img
                ),
                Product(
                    id = 7,
                    name = "Flat White",
                    discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                    price = 2.5,
                    imageRes = R.drawable.img
                ),
                Product(
                    id = 8,
                    name = "Americano",
                    discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                    price = 2.6,
                    imageRes = R.drawable.img_10
                )
            )

            ProductsGrid(
                Products = products,
                navController = navController,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Location", fontSize = 15.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        location,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.LightGray
                    )
                    Icon(
                        painter = painterResource(R.drawable.img_11),
                        contentDescription = "arrow down",
                        tint = Color.LightGray
                    )
                }
                Spacer(modifier = Modifier.height(30.dp))
                MySearchBar()
                Spacer(modifier = Modifier.height(35.dp))
                Image(
                    painter = painterResource(R.drawable.img_10),
                    contentDescription = "promo"
                )
                Spacer(modifier = Modifier.height(16.dp))
                HomeScreenCategories()
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

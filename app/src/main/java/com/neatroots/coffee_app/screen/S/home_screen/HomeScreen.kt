package com.neatroots.coffee_app.screen.S.home_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.models.Product
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootBottomBar
import com.neatroots.coffee_app.ui.components.NeatRootCartBadgeButton
import com.neatroots.coffee_app.ui.theme.EspressoHeaderEnd
import com.neatroots.coffee_app.ui.theme.EspressoHeaderStart
import com.neatroots.coffee_app.ui.theme.LightInk
import com.neatroots.coffee_app.ui.theme.MutedLightInk
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing

@Composable
fun HomeScreen(navController: NavController) {
    val location = "Tarwara Siwan Bihar"
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NeatRootBottomBar(
                navController = navController,
                currentRoute = Routes.HomeScreen,
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.34f)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(EspressoHeaderStart, EspressoHeaderEnd),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues = innerPadding)
                    .padding(horizontal = NeatRootSpacing.screenHorizontal),
            ) {
                val products = listOf(
                    Product(
                        id = 1,
                        name = "Espresso",
                        discription = "Concentrated, pressurized shot with a rich crema and bold flavor",
                        price = 160.0,
                        imageRes = R.drawable.img,
                    ),
                    Product(
                        id = 2,
                        name = "Ristretto & Lungo",
                        discription = "Balanced double extraction with velvety crema and sweet finish",
                        price = 190.0,
                        imageRes = R.drawable.img_1,
                    ),
                    Product(
                        id = 3,
                        name = "Cappuccino",
                        discription = "Equal parts espresso, steamed milk, and airy microfoam",
                        price = 220.0,
                        imageRes = R.drawable.img_3,
                    ),
                    Product(
                        id = 4,
                        name = "Latte",
                        discription = "Smooth espresso folded into silky steamed milk",
                        price = 240.0,
                        imageRes = R.drawable.coffee,
                    ),
                    Product(
                        id = 5,
                        name = "Macchiato",
                        discription = "Bold espresso marked with a dollop of warm milk foam",
                        price = 210.0,
                        imageRes = R.drawable.img_14,
                    ),
                    Product(
                        id = 6,
                        name = "Mocha",
                        discription = "Rich espresso blended with dark chocolate and steamed milk",
                        price = 260.0,
                        imageRes = R.drawable.img_15,
                    ),
                    Product(
                        id = 7,
                        name = "Flat White",
                        discription = "Double ristretto topped with fine, glossy microfoam",
                        price = 230.0,
                        imageRes = R.drawable.img,
                    ),
                    Product(
                        id = 8,
                        name = "Americano",
                        discription = "Freshly pulled espresso lengthened with hot water",
                        price = 180.0,
                        imageRes = R.drawable.img_10,
                    ),
                )

                ProductsGrid(
                    Products = products,
                    navController = navController,
                    modifier = Modifier.weight(1f),
                ) {
                    Spacer(modifier = Modifier.height(NeatRootSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Location",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedLightInk,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = location,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LightInk,
                                )
                                Icon(
                                    painter = painterResource(R.drawable.img_11),
                                    contentDescription = "Select location",
                                    tint = LightInk,
                                    modifier = Modifier.padding(start = NeatRootSpacing.xxs),
                                )
                            }
                        }
                        NeatRootCartBadgeButton(
                            itemCount = 0,
                            onClick = { navController.navigate(Routes.CartScreen) },
                            tint = Color.White,
                        )
                    }
                    Spacer(modifier = Modifier.height(NeatRootSpacing.lg))
                    MySearchBar()
                    Spacer(modifier = Modifier.height(NeatRootSpacing.lg))
                    Image(
                        painter = painterResource(R.drawable.img_10),
                        contentDescription = "Special coffee promotion",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clip(MaterialTheme.shapes.large),
                    )
                    Spacer(modifier = Modifier.height(NeatRootSpacing.md))
                    HomeScreenCategories()
                    Spacer(modifier = Modifier.height(NeatRootSpacing.sm))
                }
            }
        }
    }
}

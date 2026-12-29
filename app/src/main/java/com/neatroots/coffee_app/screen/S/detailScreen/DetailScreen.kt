package com.neatroots.coffee_app.screen.S.detailScreen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.models.Product

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DetailScreenPreview() {
    DetailScreen(productId = 1, navController = rememberNavController())
}

@Composable
fun DetailScreen(productId: Int, navController: NavController) {
    val products = listOf(
        Product(id = 1, "Espresso", "Concentrated, pressurized shot with a rich crema and bold flavor", 160.0, R.drawable.img),
        Product(id = 2, "Ristretto & Lungo", "Balanced double extraction with velvety crema and sweet finish", 190.0, R.drawable.img_1),
        Product(id = 3, "Cappuccino", "Equal parts espresso, steamed milk, and airy microfoam", 220.0, R.drawable.img_3),
        Product(id = 4, "Latte", "Smooth espresso folded into silky steamed milk", 240.0, R.drawable.coffee),
        Product(id = 5, "Macchiato", "Bold espresso marked with a dollop of warm milk foam", 210.0, R.drawable.img_14),
        Product(id = 6, "Mocha", "Rich espresso blended with dark chocolate and steamed milk", 260.0, R.drawable.img_15),
        Product(id = 7, "Flat White", "Double ristretto topped with fine, glossy microfoam", 230.0, R.drawable.img),
        Product(id = 8, "Americano", "Freshly pulled espresso lengthened with hot water", 180.0, R.drawable.img_10),
    )
    val selectedProduct = products.find { it.id == productId }
    if (selectedProduct == null) {
        Text("Product Not Found", color = Color.Red)
        return
    }

    var selectedSize by remember { mutableStateOf("M") }
    val sizeExtra = when (selectedSize) {
        "L" -> 60.0
        "M" -> 30.0
        else -> 0.0
    }
    val displayPrice = selectedProduct.price + sizeExtra

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        topBar = { DetailScreenTopAppBar(navController) },
        bottomBar = { DetailScreenBottomBar(price = displayPrice) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item {
                ProductDetailContent(
                    product = selectedProduct,
                    selectedSize = selectedSize,
                    onSizeSelected = { selectedSize = it },
                )
            }
        }
    }
}

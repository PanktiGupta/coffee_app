package com.neatroots.coffee_app.screen.S.detailScreen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
fun DetailScreen(productId : Int, navController: NavController){

    val products = listOf(
        Product(id = 1,"Espresso","Concentrated, pressurized shot with a rich crema and bold flavor",2.6,
            R.drawable.img),
        Product(id = 2,"Ristretto & Lungo","Concentrated, pressurized shot with a rich crema and bold flavor",3.2,
            R.drawable.img_1),
        Product(id = 3,"Cappuccino","Concentrated, pressurized shot with a rich crema and bold flavor",4.0,
            R.drawable.img_3),
        Product(id = 4,"Latte","Concentrated, pressurized shot with a rich crema and bold flavor",5.0,
            R.drawable.coffee),
        Product(id = 5,"Macchiato","Concentrated, pressurized shot with a rich crema and bold flavor",6.1,
            R.drawable.img_14),
        Product(id = 6,"Mocha","Concentrated, pressurized shot with a rich crema and bold flavor",6.3,
            R.drawable.img_15),
        Product(id = 7,"Flat White","Concentrated, pressurized shot with a rich crema and bold flavor",2.5,
            R.drawable.img),
        Product(id = 8,"Americano","Concentrated, pressurized shot with a rich crema and bold flavor",2.6,
            R.drawable.img_3)
    )
    val selectedProduct = products.find { it.id == productId }
    if(selectedProduct == null){
        Text("Product Not Found", color = Color.Red)
        return
    }

    Scaffold(
        topBar = { DetailScreenTopAppBar(navController) },
        bottomBar = { DetailScreenBottomBar() }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            selectedProduct.let { product ->
                item {
                    ProductDetailContent(product = product)
                }
            }
        }
    }
}

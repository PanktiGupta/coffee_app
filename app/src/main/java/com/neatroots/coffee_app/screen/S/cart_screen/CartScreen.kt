package com.neatroots.coffee_app.screen.S.cart_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import com.neatroots.coffee_app.ui.theme.LightGray
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.models.Product
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.screen.S.ui_components.MyButtonNavBar
import com.neatroots.coffee_app.ui.theme.LightBrown
//@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CartScreen(navController: NavController){
    val cartProducts = listOf(
        Product(id = 1, name = "Espresso", discription = "Concentrated, pressurized shot with a rich crema and bold flavor", price = 2.6, imageRes = R.drawable.img),
        Product(id = 2, name = "Ristretto & Lungo", discription = "Concentrated, pressurized shot with a rich crema and bold flavor", price = 3.2, imageRes = R.drawable.img_1),
        Product(id = 3, name = "Cappuccino", discription = "Concentrated, pressurized shot with a rich crema and bold flavor", price = 4.0, imageRes = R.drawable.img_3)
    )
    var amount by remember { mutableDoubleStateOf(12.5) }
    var deliverFee by remember { mutableDoubleStateOf(1.5) }
    var totalAmount by remember { mutableDoubleStateOf(amount + deliverFee) }
    //var paymentMode by remember { mutableStateOf("Cash on Delivery") }
    Scaffold(
        topBar = { CartScreenTopAppBar(navController) },
        bottomBar = { MyButtonNavBar(navController = navController,"Cart") }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(13.dp)
                .padding(innerPadding)
        ) {
            item {
                Row() {
                    Text("Delivery",
                        modifier = Modifier,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        color = LightBrown
                        )
                }
                Spacer(modifier = Modifier.height(15.dp))
                cartProducts.forEach { product ->
                    CartItemCard( product = product)

                }
                Spacer(modifier = Modifier.height(15.dp))
                Text("Payment Summary",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                )
                Spacer(modifier = Modifier.height(13.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Price", fontSize = 15.sp)
                    Text("$ $amount", fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Delivery Fee", fontSize = 15.sp)
                    Text("$ $deliverFee", fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = LightGray, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Payment", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("$ ${amount + deliverFee}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LightBrown)
                }
                
                Spacer(modifier = Modifier.height(15.dp))
                PaymentModeSelectionCart(amount)
                //Spacer(modifier = Modifier.height(20.dp))

            }
        }

    }
}
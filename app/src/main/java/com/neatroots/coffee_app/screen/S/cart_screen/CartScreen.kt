package com.neatroots.coffee_app.screen.S.cart_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.models.Product
import com.neatroots.coffee_app.models.formatInr
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootBottomBar
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing

@Composable
fun CartScreen(navController: NavController) {
    val cartProducts = remember {
        listOf(
            Product(id = 1, name = "Espresso", discription = "Concentrated, pressurized shot with a rich crema and bold flavor", price = 160.0, imageRes = R.drawable.img),
            Product(id = 2, name = "Ristretto & Lungo", discription = "Balanced double extraction with velvety crema and sweet finish", price = 190.0, imageRes = R.drawable.img_1),
            Product(id = 3, name = "Cappuccino", discription = "Equal parts espresso, steamed milk, and airy microfoam", price = 220.0, imageRes = R.drawable.img_3),
        )
    }
    var quantities by remember {
        mutableStateOf(cartProducts.associate { it.id to 1 })
    }
    val subtotal = cartProducts.sumOf { product ->
        product.price * (quantities[product.id] ?: 1)
    }
    val deliveryFee = if (cartProducts.isEmpty()) 0.0 else 40.0
    val totalAmount = subtotal + deliveryFee

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { CartScreenTopAppBar(navController) },
        bottomBar = {
            NeatRootBottomBar(
                navController = navController,
                currentRoute = Routes.CartScreen,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = NeatRootSpacing.screenHorizontal),
        ) {
            item {
                Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
                Text(
                    text = "Delivery",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(NeatRootSpacing.sm))
            }
            items(cartProducts, key = { it.id }) { product ->
                val qty = quantities[product.id] ?: 1
                CartItemCard(
                    product = product,
                    quantity = qty,
                    onIncrease = {
                        quantities = quantities + (product.id to (qty + 1))
                    },
                    onDecrease = {
                        if (qty > 1) {
                            quantities = quantities + (product.id to (qty - 1))
                        }
                    },
                )
            }
            item {
                Spacer(modifier = Modifier.height(NeatRootSpacing.md))
                Text(
                    text = "Payment Summary",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(NeatRootSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Price",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatInr(subtotal),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(modifier = Modifier.height(NeatRootSpacing.xxs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Delivery Fee",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatInr(deliveryFee),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(NeatRootSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Total Payment",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = formatInr(totalAmount),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.height(NeatRootSpacing.md))
                PaymentModeSelectionCart(totalAmount = totalAmount)
                Spacer(modifier = Modifier.height(NeatRootSpacing.lg))
            }
        }
    }
}

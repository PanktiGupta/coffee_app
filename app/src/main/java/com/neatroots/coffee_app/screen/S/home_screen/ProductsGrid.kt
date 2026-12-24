package com.neatroots.coffee_app.screen.S.home_screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.neatroots.coffee_app.models.Product

@Composable
fun ProductsGrid(
    Products: List<Product>,
    navController: NavController,
    modifier: Modifier = Modifier,
    topContent: @Composable () -> Unit = {}
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth()
    ) {
        item {
            topContent()
        }
        items(Products.chunked(2)) { rowItem ->
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                ProductCard(
                    rowItem[0],
                    modifier = Modifier.weight(1f),
                    navController = navController,
                )
                if (rowItem.size == 2) {
                    ProductCard(
                        rowItem[1],
                        modifier = Modifier.weight(1f),
                        navController = navController,
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

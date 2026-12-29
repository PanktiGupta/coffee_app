package com.neatroots.coffee_app.screen.S.detailScreen

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.ui.components.NeatRootTopBar

@Composable
fun DetailScreenTopAppBar(navController: NavController) {
    NeatRootTopBar(
        title = "Details",
        onBackClick = { navController.navigateUp() },
        actions = {
            IconButton(
                onClick = {
                    // TODO: Connect to WishlistRepository in Phase 6
                },
            ) {
                Icon(
                    painter = painterResource(R.drawable.img_6),
                    contentDescription = "Add to wishlist",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        },
    )
}

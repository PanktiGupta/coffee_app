package com.neatroots.coffee_app.screen.S.ui_components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.theme.LightBrown

@Composable
fun MyButtonNavBar(navController: NavController, currentRoute: Routes) {
    val navItems = listOf(
        NavItem("Home", R.drawable.img_4, Routes.HomeScreen),
        NavItem("Cart", R.drawable.img_7, Routes.CartScreen),
        NavItem("Wishlist", R.drawable.img_6, Routes.FavouriteScreen),
        NavItem("Profile", R.drawable.img_8, Routes.ProfileScreen),
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        navItems.forEach { item ->
            val isSelected = item.route == currentRoute
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = item.title,
                        modifier = Modifier.size(24.dp),
                    )
                },
                label = { Text(text = item.title) },
                onClick = {
                    if (!isSelected) {
                        navController.navigate(item.route) {
                            popUpTo(Routes.HomeScreen) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                selected = isSelected,
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LightBrown,
                    selectedTextColor = LightBrown,
                    unselectedIconColor = Color.DarkGray,
                    unselectedTextColor = Color.DarkGray,
                    indicatorColor = LightBrown.copy(alpha = 0.12f),
                ),
            )
        }
    }
}

data class NavItem(
    val title: String,
    val icon: Int,
    val route: Routes,
)

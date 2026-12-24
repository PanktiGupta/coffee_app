package com.neatroots.coffee_app.screen.S.ui_components

import android.provider.CalendarContract
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.theme.LightBrown


//@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MyButtonNavBar(navController: NavController, route: String){
    val navItems = listOf(
        NavItem("HomeScreen",R.drawable.img_4, Routes.HomeScreen),
        NavItem("Cart",R.drawable.img_7, Routes.CartScreen),
        NavItem("Favorites",R.drawable.img_6, Routes.FavouriteScreen),
        NavItem("Profile",R.drawable.img_8, Routes.ProfileScreen)
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.height(100.dp)
    ){
        navItems.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = {
                    Icon(
                    painter = painterResource(item.icon),
                    contentDescription = item.title
                    )
                },

                label = { Text(text = item.title) },
                modifier = Modifier.size(30.dp),
                onClick = {
                    navController.navigate(item.route){
                        popUpTo(navController.graph.startDestinationId){
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                selected = item.title == route,
                alwaysShowLabel = false,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LightBrown,
                    selectedTextColor = LightBrown,
                    unselectedIconColor = Color.DarkGray,
                    unselectedTextColor = Color.DarkGray,
                    indicatorColor = LightBrown.copy(alpha = 0.1f)
                )
            )
        }
    }
}

data class NavItem(
    val title: String,
    val icon: Int,
    val route : Routes
)
package com.neatroots.coffee_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.theme.Coffee_appTheme

private data class BottomNavTab(
    val contentDescription: String,
    val iconRes: Int,
    val route: Routes,
)

private val neatRootTabs = listOf(
    BottomNavTab("Home", R.drawable.img_4, Routes.HomeScreen),
    BottomNavTab("Wishlist", R.drawable.img_6, Routes.FavouriteScreen),
    BottomNavTab("Cart", R.drawable.img_7, Routes.CartScreen),
    BottomNavTab("Profile", R.drawable.img_8, Routes.ProfileScreen),
)

@Composable
fun NeatRootBottomBar(
    navController: NavController,
    currentRoute: Routes,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        tonalElevation = 2.dp,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(68.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            neatRootTabs.forEach { tab ->
                val isSelected = tab.route == currentRoute
                val iconTint = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                }

                Column(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                        ) {
                            // Guard against PreviewActivity where rememberNavController() has no graph set.
                            val hasGraph = runCatching { navController.graph }.isSuccess
                            if (!isSelected && hasGraph) {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.HomeScreen) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        painter = painterResource(tab.iconRes),
                        contentDescription = tab.contentDescription,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 12.dp else 0.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            ),
                    )
                }
            }
        }
    }
}

@Preview(name = "Bottom Bar Light")
@Composable
private fun NeatRootBottomBarLightPreview() {
    Coffee_appTheme(darkTheme = false) {
        NeatRootBottomBar(
            navController = rememberNavController(),
            currentRoute = Routes.HomeScreen,
        )
    }
}

@Preview(name = "Bottom Bar Dark")
@Composable
private fun NeatRootBottomBarDarkPreview() {
    Coffee_appTheme(darkTheme = true) {
        NeatRootBottomBar(
            navController = rememberNavController(),
            currentRoute = Routes.CartScreen,
        )
    }
}

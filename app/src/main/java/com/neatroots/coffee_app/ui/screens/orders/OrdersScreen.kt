package com.neatroots.coffee_app.ui.screens.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.neatroots.coffee_app.domain.model.Order
import com.neatroots.coffee_app.domain.model.OrderStatus
import com.neatroots.coffee_app.models.formatInr
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootBottomBar
import com.neatroots.coffee_app.ui.components.NeatRootCartBadgeButton
import com.neatroots.coffee_app.ui.components.NeatRootEmptyState
import com.neatroots.coffee_app.ui.components.NeatRootTopBar
import com.neatroots.coffee_app.ui.theme.CoffeeSuccess
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    navController: NavController,
    viewModel: OrdersViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NeatRootTopBar(
                title = "My Orders",
                onBackClick = { navController.navigateUp() },
                actions = {
                    NeatRootCartBadgeButton(
                        itemCount = uiState.cartItemCount,
                        onClick = { navController.navigate(Routes.CartScreen) },
                    )
                },
            )
        },
        bottomBar = {
            NeatRootBottomBar(
                navController = navController,
                currentRoute = Routes.OrdersScreen,
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            uiState.orders.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    NeatRootEmptyState(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = "No Orders Yet",
                        message = "Once you place an order, you can view your order history and status updates here.",
                        actionLabel = "Browse Menu",
                        onActionClick = {
                            navController.navigate(Routes.HomeScreen) {
                                popUpTo(Routes.HomeScreen) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        horizontal = NeatRootSpacing.screenHorizontal,
                        vertical = NeatRootSpacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(NeatRootSpacing.sm),
                ) {
                    items(uiState.orders, key = { it.orderId }) { order ->
                        OrderHistoryCard(
                            order = order,
                            onClick = {
                                navController.navigate(
                                    Routes.OrderDetailScreen(orderId = order.orderId, justPlaced = false),
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: Order,
    onClick: () -> Unit,
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val statusColor = when (order.status) {
        OrderStatus.DELIVERED -> CoffeeSuccess
        OrderStatus.CANCELLED -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(NeatRootSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = order.orderId,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Box(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .background(statusColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = order.status.displayNameFor(order.deliveryType),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = statusColor,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = dateFormat.format(Date(order.createdAtEpochMs)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${order.totalItemCount} item${if (order.totalItemCount == 1) "" else "s"} · ${order.deliveryType.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatInr(order.totalInr),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

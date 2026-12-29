package com.neatroots.coffee_app.ui.screens.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.neatroots.coffee_app.domain.model.DeliveryType
import com.neatroots.coffee_app.domain.model.Order
import com.neatroots.coffee_app.domain.model.OrderItem
import com.neatroots.coffee_app.domain.model.OrderStatus
import com.neatroots.coffee_app.domain.usecase.OrderStatusRules
import com.neatroots.coffee_app.models.formatInr
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootEmptyState
import com.neatroots.coffee_app.ui.components.NeatRootPrimaryButton
import com.neatroots.coffee_app.ui.components.NeatRootTopBar
import com.neatroots.coffee_app.ui.theme.CoffeeSuccess
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderDetailScreen(
    orderId: String,
    justPlaced: Boolean,
    navController: NavController,
    viewModel: OrderDetailViewModel = viewModel(
        key = "order_detail_$orderId",
        factory = OrderDetailViewModel.provideFactory(orderId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NeatRootTopBar(
                title = "Order Details",
                onBackClick = { navController.navigateUp() },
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
            uiState.order == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    NeatRootEmptyState(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = "Order Not Found",
                        message = "We couldn't find order $orderId.",
                        actionLabel = "View My Orders",
                        onActionClick = { navController.navigate(Routes.OrdersScreen) },
                    )
                }
            }
            else -> {
                val order = uiState.order!!
                val nextStatus = OrderStatusRules.nextStatus(order.status)
                val canCancel = OrderStatusRules.canCancel(order.status)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        horizontal = NeatRootSpacing.screenHorizontal,
                        vertical = NeatRootSpacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(NeatRootSpacing.md),
                ) {
                    if (justPlaced && order.status == OrderStatus.ORDER_PLACED) {
                        item {
                            ConfirmationBanner(orderId = order.orderId)
                        }
                    }

                    // Meta Info Card
                    item {
                        OrderMetaCard(order = order)
                    }

                    // Status Timeline Card
                    item {
                        OrderStatusTimelineCard(order = order)
                    }

                    // Dev Control Card (explicitly labeled)
                    if (nextStatus != null || canCancel) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(NeatRootSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Development Status Control",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Simulates café status updates locally (no fake live GPS tracking).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (nextStatus != null) {
                                        NeatRootPrimaryButton(
                                            text = "Advance to: ${nextStatus.displayNameFor(order.deliveryType)}",
                                            onClick = viewModel::advanceStatus,
                                        )
                                    }
                                    if (canCancel) {
                                        OutlinedButton(
                                            onClick = viewModel::cancelOrder,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp),
                                            shape = MaterialTheme.shapes.medium,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                        ) {
                                            Text(
                                                text = "Cancel Order",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Order Items
                    item {
                        Text(
                            text = "Items (${order.totalItemCount})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    items(order.items) { item ->
                        OrderLineItemCard(item = item)
                    }

                    // Payment Summary
                    item {
                        OrderPaymentCard(order = order)
                    }

                    item {
                        OutlinedButton(
                            onClick = {
                                navController.navigate(Routes.OrdersScreen) {
                                    popUpTo(Routes.HomeScreen) { inclusive = false }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text("View All Orders")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmationBanner(orderId: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(CoffeeSuccess.copy(alpha = 0.14f))
            .padding(NeatRootSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = CoffeeSuccess,
            modifier = Modifier.size(30.dp),
        )
        Spacer(modifier = Modifier.width(NeatRootSpacing.sm))
        Column {
            Text(
                text = "Order Placed!",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CoffeeSuccess,
            )
            Text(
                text = "Order $orderId has been saved to your history.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun OrderMetaCard(order: Order) {
    val formattedDate = SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.getDefault())
        .format(Date(order.createdAtEpochMs))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(NeatRootSpacing.md),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = order.orderId,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = order.deliveryType.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Text(
                text = if (order.deliveryType == DeliveryType.PICK_UP) "Pickup Point" else "Delivery Address",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = order.deliveryAddress,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Payment: ${order.paymentMethod.displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OrderStatusTimelineCard(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(NeatRootSpacing.md)) {
            Text(
                text = "Order Status",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(NeatRootSpacing.sm))

            if (order.status == OrderStatus.CANCELLED) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.width(NeatRootSpacing.sm))
                    Column {
                        Text(
                            text = "Order Cancelled",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = OrderStatus.CANCELLED.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                val activeSteps = OrderStatus.activeSteps
                val currentIndex = activeSteps.indexOf(order.status).coerceAtLeast(0)

                activeSteps.forEachIndexed { index, step ->
                    val completed = index <= currentIndex
                    val isLast = index == activeSteps.lastIndex
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (completed) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (completed) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                            if (!isLast) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(28.dp)
                                        .background(
                                            if (index < currentIndex) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                        ),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(NeatRootSpacing.sm))
                        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 12.dp)) {
                            Text(
                                text = step.displayNameFor(order.deliveryType),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (index == currentIndex) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (completed) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            Text(
                                text = step.subtitleFor(order.deliveryType),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderLineItemCard(item: OrderItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NeatRootSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(item.productImageRes),
                contentDescription = item.productName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .clip(MaterialTheme.shapes.small),
            )
            Spacer(modifier = Modifier.width(NeatRootSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.quantity}× ${item.productName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.customizationSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = formatInr(item.lineTotalInr),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun OrderPaymentCard(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(NeatRootSpacing.md),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Payment Breakdown",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            DetailRow("Subtotal", formatInr(order.subtotalInr))
            DetailRow("GST (5%)", formatInr(order.taxInr))
            DetailRow(
                "Delivery Fee",
                if (order.deliveryFeeInr == 0.0) "FREE" else formatInr(order.deliveryFeeInr),
                if (order.deliveryFeeInr == 0.0) CoffeeSuccess else MaterialTheme.colorScheme.onSurface,
            )
            if (order.discountInr > 0.0) {
                DetailRow("Discount", "-${formatInr(order.discountInr)}", CoffeeSuccess)
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Total Paid",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = formatInr(order.totalInr),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = valueColor,
        )
    }
}

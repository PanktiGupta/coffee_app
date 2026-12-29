package com.neatroots.coffee_app.ui.screens.checkout

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.DeliveryType
import com.neatroots.coffee_app.domain.model.PaymentMethod
import com.neatroots.coffee_app.models.formatInr
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.LocationPickerSheet
import com.neatroots.coffee_app.ui.components.NeatRootEmptyState
import com.neatroots.coffee_app.ui.components.NeatRootPrimaryButton
import com.neatroots.coffee_app.ui.components.NeatRootTopBar
import com.neatroots.coffee_app.ui.theme.CoffeeSuccess
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing

@Composable
fun CheckoutScreen(
    navController: NavController,
    viewModel: CheckoutViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deliveryLocation by AppContainer.locationTracker.currentLocation.collectAsStateWithLifecycle()
    var showLocationSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.placedOrderId) {
        val orderId = uiState.placedOrderId
        if (orderId != null) {
            navController.navigate(Routes.OrderDetailScreen(orderId = orderId, justPlaced = true)) {
                popUpTo(Routes.HomeScreen) { inclusive = false }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NeatRootTopBar(
                title = "Order",
                onBackClick = { navController.navigateUp() },
            )
        },
        bottomBar = {
            if (uiState.items.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    shadowElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = NeatRootSpacing.md, vertical = NeatRootSpacing.sm),
                    ) {
                        if (uiState.errorMessage != null) {
                            Text(
                                text = uiState.errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                        if (uiState.isSubmitting) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        } else {
                            NeatRootPrimaryButton(
                                text = "Place Order · ${formatInr(uiState.totals.totalInr)}",
                                onClick = viewModel::placeOrder,
                                enabled = !uiState.isSubmitting,
                            )
                        }
                    }
                }
            }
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
            uiState.items.isEmpty() && uiState.placedOrderId == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    NeatRootEmptyState(
                        iconRes = R.drawable.img_7,
                        title = "Nothing to Checkout",
                        message = "Add some freshly brewed coffee to your bag first.",
                        actionLabel = "Browse Menu",
                        onActionClick = {
                            navController.navigate(Routes.HomeScreen) {
                                popUpTo(Routes.HomeScreen) { inclusive = true }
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
                    verticalArrangement = Arrangement.spacedBy(NeatRootSpacing.md),
                ) {
                    // Deliver / Pick Up Toggle
                    item {
                        DeliveryToggleRow(
                            selectedType = uiState.deliveryType,
                            onSelect = viewModel::selectDeliveryType,
                        )
                    }

                    // Address / Pickup Card
                    item {
                        AddressCard(
                            deliveryType = uiState.deliveryType,
                            address = uiState.deliveryAddress,
                            onEditClick = { showLocationSheet = true },
                        )
                    }

                    // Items Header & Rows
                    item {
                        Text(
                            text = "Order Items (${uiState.items.sumOf { it.customization.quantity }})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    items(uiState.items, key = { it.id }) { item ->
                        CheckoutItemRow(item = item)
                    }

                    // Coupon Card
                    item {
                        CouponCard(
                            couponInput = uiState.couponInput,
                            appliedCoupon = uiState.totals.appliedCouponCode,
                            couponMessage = uiState.totals.couponMessage,
                            isError = uiState.totals.isCouponError,
                            onCouponChange = viewModel::onCouponInputChange,
                            onApply = viewModel::applyCoupon,
                            onRemove = viewModel::removeCoupon,
                        )
                    }

                    // Payment Method Card
                    item {
                        PaymentMethodCard(
                            selectedMethod = uiState.paymentMethod,
                            onSelect = viewModel::selectPaymentMethod,
                        )
                    }

                    // Payment Summary Card
                    item {
                        val totals = uiState.totals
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
                                    text = "Payment Summary",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                CheckoutSummaryRow("Subtotal", formatInr(totals.subtotalInr))
                                CheckoutSummaryRow("GST (5%)", formatInr(totals.taxInr))
                                CheckoutSummaryRow(
                                    label = if (uiState.deliveryType == DeliveryType.PICK_UP) {
                                        "Pickup Fee"
                                    } else {
                                        "Delivery Fee"
                                    },
                                    value = if (totals.deliveryFeeInr == 0.0) "FREE" else formatInr(totals.deliveryFeeInr),
                                    valueColor = if (totals.deliveryFeeInr == 0.0) CoffeeSuccess else MaterialTheme.colorScheme.onSurface,
                                )
                                if (totals.discountInr > 0.0) {
                                    CheckoutSummaryRow(
                                        label = "Discount (${totals.appliedCouponCode})",
                                        value = "-${formatInr(totals.discountInr)}",
                                        valueColor = CoffeeSuccess,
                                    )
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
                                        text = "Total Payable",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = formatInr(totals.totalInr),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(NeatRootSpacing.xs)) }
                }
            }
        }
    }

    if (showLocationSheet) {
        LocationPickerSheet(
            locationTracker = AppContainer.locationTracker,
            currentLocation = deliveryLocation,
            onDismiss = { showLocationSheet = false },
        )
    }
}

@Composable
private fun DeliveryToggleRow(
    selectedType: DeliveryType,
    onSelect: (DeliveryType) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
    ) {
        DeliveryType.entries.forEach { type ->
            val selected = selectedType == type
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    )
                    .clickable { onSelect(type) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = type.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun AddressCard(
    deliveryType: DeliveryType,
    address: String,
    onEditClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NeatRootSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (deliveryType == DeliveryType.DELIVER) {
                    Icons.Outlined.LocationOn
                } else {
                    Icons.Outlined.Storefront
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(NeatRootSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (deliveryType == DeliveryType.DELIVER) {
                        "Delivery Address"
                    } else {
                        "Pickup Counter"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (deliveryType == DeliveryType.DELIVER) {
                        address.ifBlank { "Tap Edit to set your location" }
                    } else {
                        "NeatRoot Café Counter Pickup"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (deliveryType == DeliveryType.DELIVER) {
                TextButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
            }
        }
    }
}

@Composable
private fun CheckoutItemRow(item: CartItem) {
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
                    .size(54.dp)
                    .clip(MaterialTheme.shapes.small),
            )
            Spacer(modifier = Modifier.width(NeatRootSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.customization.quantity}× ${item.productName}",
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
            Spacer(modifier = Modifier.width(NeatRootSpacing.xs))
            Text(
                text = formatInr(item.lineTotalInr),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun CouponCard(
    couponInput: String,
    appliedCoupon: String?,
    couponMessage: String?,
    isError: Boolean,
    onCouponChange: (String) -> Unit,
    onApply: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(NeatRootSpacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocalOffer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Coupon Code",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = couponInput,
                    onValueChange = onCouponChange,
                    placeholder = { Text("Try NEAT10, BREW50, FREEDEL") },
                    singleLine = true,
                    enabled = appliedCoupon == null,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(
                    onClick = if (appliedCoupon != null) onRemove else onApply,
                ) {
                    Text(
                        text = if (appliedCoupon != null) "Remove" else "Apply",
                        color = if (appliedCoupon != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
            if (couponMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = couponMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isError) MaterialTheme.colorScheme.error else CoffeeSuccess,
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodCard(
    selectedMethod: PaymentMethod,
    onSelect: (PaymentMethod) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(NeatRootSpacing.md)) {
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
            PaymentMethod.entries.forEach { method ->
                val selected = selectedMethod == method
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(
                            width = 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = MaterialTheme.shapes.medium,
                        )
                        .clickable { onSelect(method) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onSelect(method) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                    Text(
                        text = method.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "No real payment gateway is charged in this development build.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CheckoutSummaryRow(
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

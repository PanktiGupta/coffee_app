package com.neatroots.coffee_app.ui.screens.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.model.CoffeeSize
import com.neatroots.coffee_app.domain.model.MilkOption
import com.neatroots.coffee_app.domain.model.SugarLevel
import com.neatroots.coffee_app.domain.usecase.CalculateCoffeePriceUseCase
import com.neatroots.coffee_app.models.formatInr
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootEmptyState
import com.neatroots.coffee_app.ui.components.NeatRootTopBar
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    productId: Int,
    navController: NavController,
    viewModel: DetailViewModel = viewModel(
        key = "detail_$productId",
        factory = DetailViewModel.provideFactory(productId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            NeatRootTopBar(
                title = "Details",
                onBackClick = { navController.navigateUp() },
                actions = {
                    if (uiState.product != null) {
                        // Use user's heart icon (R.drawable.img_6) consistently.
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.isWishlisted) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                )
                                .clickable { viewModel.toggleWishlist() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.img_6),
                                contentDescription = if (uiState.isWishlisted) {
                                    "Remove from wishlist"
                                } else {
                                    "Add to wishlist"
                                },
                                tint = if (uiState.isWishlisted) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            uiState.product?.let { product ->
                DetailBottomPriceBar(
                    unitPriceInr = uiState.unitPriceInr,
                    totalPriceInr = uiState.totalPriceInr,
                    quantity = uiState.customization.quantity,
                    onAddToCart = {
                        viewModel.addCurrentSelectionToCart {
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = "Added ${uiState.customization.quantity}× ${product.name} to bag",
                                    actionLabel = "View Bag",
                                    duration = SnackbarDuration.Short,
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    navController.navigate(Routes.CartScreen)
                                }
                            }
                        }
                    },
                )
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
            uiState.product == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    NeatRootEmptyState(
                        icon = Icons.Outlined.Coffee,
                        title = "Coffee Not Found",
                        message = uiState.errorMessage ?: "This drink is currently unavailable.",
                        actionLabel = "Go Back",
                        onActionClick = { navController.navigateUp() },
                    )
                }
            }
            else -> {
                val product = uiState.product!!
                val customization = uiState.customization
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    item {
                        DetailBody(
                            product = product,
                            customization = customization,
                            onSelectSize = viewModel::selectSize,
                            onSelectMilk = viewModel::selectMilk,
                            onSelectSugar = viewModel::selectSugar,
                            onToggleExtraShot = viewModel::toggleExtraShot,
                            onToggleExtraCream = viewModel::toggleExtraWhippedCream,
                            onIncreaseQuantity = viewModel::increaseQuantity,
                            onDecreaseQuantity = viewModel::decreaseQuantity,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailBody(
    product: CoffeeProduct,
    customization: CoffeeCustomization,
    onSelectSize: (CoffeeSize) -> Unit,
    onSelectMilk: (MilkOption) -> Unit,
    onSelectSugar: (SugarLevel) -> Unit,
    onToggleExtraShot: () -> Unit,
    onToggleExtraCream: () -> Unit,
    onIncreaseQuantity: () -> Unit,
    onDecreaseQuantity: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(NeatRootSpacing.md),
    ) {
        Image(
            painter = painterResource(product.imageRes),
            contentDescription = product.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(MaterialTheme.shapes.large),
        )

        Spacer(modifier = Modifier.height(NeatRootSpacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = MaterialTheme.shapes.small,
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = product.category.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = when {
                    product.isHotAvailable && product.isIcedAvailable -> "Hot & Iced"
                    product.isIcedAvailable -> "Served Iced"
                    else -> "Served Hot"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))

        Text(
            text = product.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))

        Text(
            text = product.fullDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(NeatRootSpacing.md))

        // Ingredients
        Text(
            text = "Ingredients",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(NeatRootSpacing.xs),
        ) {
            product.ingredients.forEach { ingredient ->
                Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small,
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = ingredient,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(NeatRootSpacing.md))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(NeatRootSpacing.md))

        // Size selector
        Text(
            text = "Size",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.sm),
        ) {
            CoffeeSize.entries.forEach { size ->
                val extraLabel = if (size.extraPriceInr > 0) "+${formatInr(size.extraPriceInr)}" else "Base"
                OptionChoiceCard(
                    title = "${size.shortLabel} · ${size.displayName}",
                    subtitle = extraLabel,
                    selected = customization.size == size,
                    onClick = { onSelectSize(size) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(NeatRootSpacing.md))

        // Milk selector
        Text(
            text = "Milk Choice",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.xs),
        ) {
            MilkOption.entries.forEach { milk ->
                val extraLabel = if (milk.extraPriceInr > 0) "+${formatInr(milk.extraPriceInr)}" else "Free"
                OptionChoiceCard(
                    title = milk.displayName.replace(" Milk", ""),
                    subtitle = extraLabel,
                    selected = customization.milk == milk,
                    onClick = { onSelectMilk(milk) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(NeatRootSpacing.md))

        // Sugar Level
        Text(
            text = "Sugar Level",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.xs),
        ) {
            SugarLevel.entries.forEach { sugar ->
                OptionChoiceCard(
                    title = sugar.displayName.replace(" Sugar", ""),
                    subtitle = null,
                    selected = customization.sugarLevel == sugar,
                    onClick = { onSelectSugar(sugar) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(NeatRootSpacing.md))

        // Add-ons
        Text(
            text = "Add-Ons",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
        AddonToggleRow(
            title = "Extra Espresso Shot",
            priceLabel = "+${formatInr(CalculateCoffeePriceUseCase.EXTRA_SHOT_PRICE_INR)}",
            checked = customization.extraEspressoShot,
            onToggle = onToggleExtraShot,
        )
        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
        AddonToggleRow(
            title = "Extra Whipped Cream",
            priceLabel = "+${formatInr(CalculateCoffeePriceUseCase.EXTRA_WHIPPED_CREAM_PRICE_INR)}",
            checked = customization.extraWhippedCream,
            onToggle = onToggleExtraCream,
        )

        Spacer(modifier = Modifier.height(NeatRootSpacing.md))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(NeatRootSpacing.md))

        // Quantity selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Quantity",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.sm),
            ) {
                IconButton(
                    onClick = onDecreaseQuantity,
                    enabled = customization.quantity > CalculateCoffeePriceUseCase.MIN_QUANTITY,
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = CircleShape,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease quantity",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = customization.quantity.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                IconButton(
                    onClick = onIncreaseQuantity,
                    enabled = customization.quantity < CalculateCoffeePriceUseCase.MAX_QUANTITY,
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = CircleShape,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase quantity",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(NeatRootSpacing.md))
    }
}

@Composable
private fun OptionChoiceCard(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    val textColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(bgColor)
            .border(1.dp, borderColor, MaterialTheme.shapes.medium)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AddonToggleRow(
    title: String,
    priceLabel: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = MaterialTheme.shapes.medium,
            )
            .clickable { onToggle() }
            .padding(horizontal = NeatRootSpacing.sm, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = priceLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

@Composable
private fun DetailBottomPriceBar(
    unitPriceInr: Double,
    totalPriceInr: Double,
    quantity: Int,
    onAddToCart: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = NeatRootSpacing.md, vertical = NeatRootSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = if (quantity > 1) "${formatInr(unitPriceInr)} × $quantity" else "Total Price",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatInr(totalPriceInr),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.width(NeatRootSpacing.lg))
            Button(
                onClick = onAddToCart,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.img_7),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add to Bag",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

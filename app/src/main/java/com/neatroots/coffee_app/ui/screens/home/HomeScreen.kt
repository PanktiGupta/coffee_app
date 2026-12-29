package com.neatroots.coffee_app.ui.screens.home

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.CoffeeCategory
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.CoffeeCard
import com.neatroots.coffee_app.ui.components.LocationPickerSheet
import com.neatroots.coffee_app.ui.components.NeatRootBottomBar
import com.neatroots.coffee_app.ui.components.NeatRootCartBadgeButton
import com.neatroots.coffee_app.ui.components.NeatRootEmptyState
import com.neatroots.coffee_app.ui.theme.EspressoHeaderEnd
import com.neatroots.coffee_app.ui.theme.EspressoHeaderStart
import com.neatroots.coffee_app.ui.theme.EspressoSurfaceHigh
import com.neatroots.coffee_app.ui.theme.LightInk
import com.neatroots.coffee_app.ui.theme.MutedLightInk
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deliveryLocation by AppContainer.locationTracker.currentLocation.collectAsStateWithLifecycle()
    val currentUser by AppContainer.authRepository.observeCurrentUser()
        .collectAsStateWithLifecycle(initialValue = null)
    var showLocationSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val userFirstName = currentUser?.fullName?.substringBefore(" ")?.ifBlank { null } ?: "Coffee Lover"

    val showAddedFeedback: (CoffeeProduct) -> Unit = { product ->
        viewModel.addToCart(product)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Added ${product.name} to bag",
                actionLabel = "View Bag",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                navController.navigate(Routes.CartScreen)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NeatRootBottomBar(
                navController = navController,
                currentRoute = Routes.HomeScreen,
            )
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = NeatRootSpacing.lg),
        ) {
            // Hero Espresso Header
            item {
                HomeEspressoHeader(
                    greeting = "${uiState.greeting}, $userFirstName",
                    location = deliveryLocation.displayAddress,
                    searchQuery = uiState.searchQuery,
                    cartCount = uiState.cartItemCount,
                    onLocationClick = { showLocationSheet = true },
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onFilterClick = {
                        navController.navigate(Routes.ExploreScreen) {
                            popUpTo(Routes.HomeScreen) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onCartClick = { navController.navigate(Routes.CartScreen) },
                )
            }

            // Promo Banner
            item {
                PromoBannerCard(
                    modifier = Modifier
                        .padding(horizontal = NeatRootSpacing.screenHorizontal)
                        .padding(top = NeatRootSpacing.md),
                    onClick = {
                        viewModel.onCategorySelected(CoffeeCategory.COLD_COFFEE)
                    },
                )
                Spacer(modifier = Modifier.height(NeatRootSpacing.md))
            }

            // Category Filter Chips (All + 7 coffee categories)
            item {
                CategoryFilterRow(
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = viewModel::onCategorySelected,
                )
                Spacer(modifier = Modifier.height(NeatRootSpacing.md))
            }

            if (uiState.isFiltering) {
                item {
                    SectionHeader(
                        title = uiState.selectedCategory?.displayName ?: "Search Results",
                        subtitle = "${uiState.filteredProducts.size} coffee${if (uiState.filteredProducts.size == 1) "" else "s"}",
                        actionText = "Clear",
                        onActionClick = viewModel::clearFilters,
                    )
                    Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
                }

                if (uiState.filteredProducts.isEmpty()) {
                    item {
                        NeatRootEmptyState(
                            icon = Icons.Outlined.SearchOff,
                            title = "No Coffees Found",
                            message = "Try another keyword or clear your filters to browse the full menu.",
                            actionLabel = "Clear Filters",
                            onActionClick = viewModel::clearFilters,
                        )
                    }
                } else {
                    items(uiState.filteredProducts.chunked(2)) { rowProducts ->
                        CoffeeGridRow(
                            rowProducts = rowProducts,
                            wishlistedIds = uiState.wishlistedIds,
                            onProductClick = { navController.navigate(Routes.Detailscreen(it.id)) },
                            onAddToCart = showAddedFeedback,
                            onToggleWishlist = { viewModel.toggleWishlist(it.id) },
                        )
                    }
                }
            } else {
                // Curated Home Sections
                item {
                    CoffeeHorizontalSection(
                        title = "Popular Coffees",
                        products = uiState.popularProducts,
                        wishlistedIds = uiState.wishlistedIds,
                        onSeeAllClick = { navController.navigate(Routes.ExploreScreen) },
                        onProductClick = { navController.navigate(Routes.Detailscreen(it.id)) },
                        onAddToCart = showAddedFeedback,
                        onToggleWishlist = { viewModel.toggleWishlist(it.id) },
                    )
                    Spacer(modifier = Modifier.height(NeatRootSpacing.lg))
                }

                item {
                    CoffeeHorizontalSection(
                        title = "Best Sellers",
                        products = uiState.bestSellers,
                        wishlistedIds = uiState.wishlistedIds,
                        onSeeAllClick = { navController.navigate(Routes.ExploreScreen) },
                        onProductClick = { navController.navigate(Routes.Detailscreen(it.id)) },
                        onAddToCart = showAddedFeedback,
                        onToggleWishlist = { viewModel.toggleWishlist(it.id) },
                    )
                    Spacer(modifier = Modifier.height(NeatRootSpacing.lg))
                }

                item {
                    CoffeeHorizontalSection(
                        title = "Recommended For You",
                        products = uiState.recommendedProducts,
                        wishlistedIds = uiState.wishlistedIds,
                        onSeeAllClick = { navController.navigate(Routes.ExploreScreen) },
                        onProductClick = { navController.navigate(Routes.Detailscreen(it.id)) },
                        onAddToCart = showAddedFeedback,
                        onToggleWishlist = { viewModel.toggleWishlist(it.id) },
                    )
                    Spacer(modifier = Modifier.height(NeatRootSpacing.lg))
                }

                item {
                    CoffeeHorizontalSection(
                        title = "New Arrivals",
                        products = uiState.newArrivals,
                        wishlistedIds = uiState.wishlistedIds,
                        onSeeAllClick = { navController.navigate(Routes.ExploreScreen) },
                        onProductClick = { navController.navigate(Routes.Detailscreen(it.id)) },
                        onAddToCart = showAddedFeedback,
                        onToggleWishlist = { viewModel.toggleWishlist(it.id) },
                    )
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
private fun HomeEspressoHeader(
    greeting: String,
    location: String,
    searchQuery: String,
    cartCount: Int,
    onLocationClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onCartClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(EspressoHeaderStart, EspressoHeaderEnd)))
            .statusBarsPadding()
            .padding(
                horizontal = NeatRootSpacing.screenHorizontal,
                vertical = NeatRootSpacing.md,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onLocationClick() },
            ) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.titleMedium,
                    color = LightInk,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLightInk,
                    )
                }
            }
            NeatRootCartBadgeButton(
                itemCount = cartCount,
                onClick = onCartClick,
                tint = LightInk,
            )
        }

        Spacer(modifier = Modifier.height(NeatRootSpacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search espresso, latte, mocha...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLightInk,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = LightInk,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = MutedLightInk,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = EspressoSurfaceHigh,
                    unfocusedContainerColor = EspressoSurfaceHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = LightInk,
                    unfocusedTextColor = LightInk,
                ),
            )
            Spacer(modifier = Modifier.width(NeatRootSpacing.xs))
            IconButton(
                onClick = onFilterClick,
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.medium,
                    ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Open explore filters",
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun PromoBannerCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable { onClick() },
    ) {
        // img_10 already contains the designed "Promo / Buy one get one FREE" artwork.
        Image(
            painter = painterResource(R.drawable.img_10),
            contentDescription = "Buy one get one free promo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun CategoryFilterRow(
    selectedCategory: CoffeeCategory?,
    onCategorySelected: (CoffeeCategory?) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = NeatRootSpacing.screenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.xs),
    ) {
        item {
            CategoryPill(
                text = "All",
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
            )
        }
        items(CoffeeCategory.entries) { category ->
            CategoryPill(
                text = category.displayName,
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@Composable
private fun CategoryPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .height(38.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = NeatRootSpacing.screenHorizontal),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onActionClick() }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun CoffeeHorizontalSection(
    title: String,
    products: List<CoffeeProduct>,
    wishlistedIds: Set<Int>,
    onSeeAllClick: () -> Unit,
    onProductClick: (CoffeeProduct) -> Unit,
    onAddToCart: (CoffeeProduct) -> Unit,
    onToggleWishlist: (CoffeeProduct) -> Unit,
) {
    if (products.isEmpty()) return

    Column {
        SectionHeader(
            title = title,
            actionText = "See all",
            onActionClick = onSeeAllClick,
        )
        Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
        LazyRow(
            contentPadding = PaddingValues(horizontal = NeatRootSpacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.sm),
        ) {
            items(products, key = { "${title}_${it.id}" }) { product ->
                CoffeeCard(
                    product = product,
                    isWishlisted = product.id in wishlistedIds,
                    onClick = { onProductClick(product) },
                    onAddToCart = { onAddToCart(product) },
                    onToggleWishlist = { onToggleWishlist(product) },
                    modifier = Modifier.width(172.dp),
                )
            }
        }
    }
}

@Composable
fun CoffeeGridRow(
    rowProducts: List<CoffeeProduct>,
    wishlistedIds: Set<Int>,
    onProductClick: (CoffeeProduct) -> Unit,
    onAddToCart: (CoffeeProduct) -> Unit,
    onToggleWishlist: (CoffeeProduct) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = NeatRootSpacing.screenHorizontal,
                vertical = 6.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.sm),
    ) {
        val first = rowProducts[0]
        CoffeeCard(
            product = first,
            isWishlisted = first.id in wishlistedIds,
            onClick = { onProductClick(first) },
            onAddToCart = { onAddToCart(first) },
            onToggleWishlist = { onToggleWishlist(first) },
            modifier = Modifier.weight(1f),
        )
        if (rowProducts.size == 2) {
            val second = rowProducts[1]
            CoffeeCard(
                product = second,
                isWishlisted = second.id in wishlistedIds,
                onClick = { onProductClick(second) },
                onAddToCart = { onAddToCart(second) },
                onToggleWishlist = { onToggleWishlist(second) },
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

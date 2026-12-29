package com.neatroots.coffee_app.ui.screens.explore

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.neatroots.coffee_app.domain.model.SortOption
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootBottomBar
import com.neatroots.coffee_app.ui.components.NeatRootCartBadgeButton
import com.neatroots.coffee_app.ui.components.NeatRootEmptyState
import com.neatroots.coffee_app.ui.components.NeatRootTopBar
import com.neatroots.coffee_app.ui.screens.home.CategoryFilterRow
import com.neatroots.coffee_app.ui.screens.home.CoffeeGridRow
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing
import kotlinx.coroutines.launch

@Composable
fun ExploreScreen(
    navController: NavController,
    viewModel: ExploreViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            NeatRootTopBar(
                title = "Explore Menu",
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
                currentRoute = Routes.ExploreScreen,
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("Search by name, category, or ingredient") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NeatRootSpacing.screenHorizontal),
            )

            Spacer(modifier = Modifier.height(NeatRootSpacing.sm))

            CategoryFilterRow(
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = viewModel::onCategorySelected,
            )

            Spacer(modifier = Modifier.height(NeatRootSpacing.xs))

            LazyRow(
                contentPadding = PaddingValues(horizontal = NeatRootSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(NeatRootSpacing.xs),
            ) {
                items(SortOption.entries) { option ->
                    val selected = uiState.selectedSort == option
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.onSortSelected(option) },
                        label = {
                            Text(
                                text = option.displayName,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = NeatRootSpacing.screenHorizontal,
                        vertical = NeatRootSpacing.xs,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${uiState.filteredProducts.size} coffee${if (uiState.filteredProducts.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (uiState.filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    NeatRootEmptyState(
                        icon = Icons.Outlined.SearchOff,
                        title = "No Matches Found",
                        message = "We couldn't find any coffee matching your search or filter.",
                        actionLabel = "Clear Filters",
                        onActionClick = viewModel::clearFilters,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = NeatRootSpacing.lg),
                ) {
                    items(uiState.filteredProducts.chunked(2)) { rowProducts ->
                        CoffeeGridRow(
                            rowProducts = rowProducts,
                            wishlistedIds = uiState.wishlistedIds,
                            onProductClick = { navController.navigate(Routes.Detailscreen(it.id)) },
                            onAddToCart = { product ->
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
                            },
                            onToggleWishlist = { viewModel.toggleWishlist(it.id) },
                        )
                    }
                }
            }
        }
    }
}

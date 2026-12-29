package com.neatroots.coffee_app.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.data.local.ThemeMode
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.AuthResult
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.LocationPickerSheet
import com.neatroots.coffee_app.ui.components.NeatRootBottomBar
import com.neatroots.coffee_app.ui.components.NeatRootCartBadgeButton
import com.neatroots.coffee_app.ui.components.NeatRootPrimaryButton
import com.neatroots.coffee_app.ui.components.NeatRootTopBar
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(navController: NavController) {
    val currentUser by AppContainer.authRepository.observeCurrentUser()
        .collectAsStateWithLifecycle(initialValue = null)
    val themeMode by AppContainer.themePreferences.themeMode.collectAsStateWithLifecycle()
    val deliveryLocation by AppContainer.locationTracker.currentLocation.collectAsStateWithLifecycle()
    val cartCount by AppContainer.cartRepository.observeTotalQuantity()
        .collectAsStateWithLifecycle(initialValue = 0)

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showLocationSheet by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            NeatRootTopBar(
                title = "Profile",
                actions = {
                    NeatRootCartBadgeButton(
                        itemCount = cartCount,
                        onClick = { navController.navigate(Routes.CartScreen) },
                    )
                },
            )
        },
        bottomBar = {
            NeatRootBottomBar(
                navController = navController,
                currentRoute = Routes.ProfileScreen,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NeatRootSpacing.screenHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(NeatRootSpacing.md))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.img_8),
                    contentDescription = "Profile Picture",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                )
            }

            Spacer(modifier = Modifier.height(NeatRootSpacing.sm))

            Text(
                text = currentUser?.fullName ?: "Guest User",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = currentUser?.email ?: "Sign in to save your profile",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!currentUser?.phoneNumber.isNullOrBlank()) {
                Text(
                    text = currentUser!!.phoneNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(NeatRootSpacing.lg))

            // Theme Mode Switcher Card (Light / Dark / System)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(modifier = Modifier.padding(NeatRootSpacing.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(NeatRootSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = themeMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { AppContainer.themePreferences.setThemeMode(mode) },
                                label = { Text(mode.displayName) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(NeatRootSpacing.md))

            if (currentUser != null) {
                ProfileRowItem(
                    icon = Icons.Outlined.Person,
                    title = "Edit Profile",
                    subtitle = "Update your name & phone number",
                    onClick = { showEditProfileDialog = true },
                )
            }

            ProfileRowItem(
                icon = Icons.Outlined.LocationOn,
                title = "Delivery Location",
                subtitle = deliveryLocation.displayAddress,
                onClick = { showLocationSheet = true },
            )

            ProfileRowWithDrawable(
                iconRes = R.drawable.img_6,
                title = "My Wishlist",
                subtitle = "View your saved coffees",
                onClick = {
                    navController.navigate(Routes.FavouriteScreen) {
                        popUpTo(Routes.HomeScreen) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )

            ProfileRowWithDrawable(
                iconRes = R.drawable.img_7,
                title = "My Bag",
                subtitle = if (cartCount == 0) "Empty" else "$cartCount item${if (cartCount == 1) "" else "s"} in bag",
                onClick = { navController.navigate(Routes.CartScreen) },
            )

            ProfileRowItem(
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                title = "My Orders",
                subtitle = "Order history & status updates",
                onClick = { navController.navigate(Routes.OrdersScreen) },
            )

            ProfileRowItem(
                icon = Icons.Outlined.Info,
                title = "About NeatRoot",
                subtitle = "Version 1.0 · Local Development Build",
                onClick = { showAboutDialog = true },
            )

            Spacer(modifier = Modifier.height(NeatRootSpacing.lg))

            if (currentUser != null) {
                OutlinedButton(
                    onClick = {
                        coroutineScope.launch {
                            AppContainer.authRepository.logout()
                            navController.navigate(Routes.LoginScreen) {
                                popUpTo(Routes.HomeScreen) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(NeatRootSpacing.minTouchTarget),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                ) {
                    Text(
                        text = "Log Out",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            } else {
                NeatRootPrimaryButton(
                    text = "Sign In / Create Account",
                    onClick = { navController.navigate(Routes.LoginScreen) },
                )
            }

            Spacer(modifier = Modifier.height(NeatRootSpacing.xl))
        }
    }

    if (showLocationSheet) {
        LocationPickerSheet(
            locationTracker = AppContainer.locationTracker,
            currentLocation = deliveryLocation,
            onDismiss = { showLocationSheet = false },
        )
    }

    if (showEditProfileDialog && currentUser != null) {
        var name by remember { mutableStateOf(currentUser!!.fullName) }
        var phone by remember { mutableStateOf(currentUser!!.phoneNumber) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            when (val result = AppContainer.authRepository.updateProfile(name, phone)) {
                                is AuthResult.Success -> {
                                    showEditProfileDialog = false
                                    snackbarHostState.showSnackbar("Profile updated")
                                }
                                is AuthResult.Error -> {
                                    snackbarHostState.showSnackbar(result.message)
                                }
                                is AuthResult.Message -> Unit
                            }
                        }
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About NeatRoot") },
            text = {
                Text(
                    "NeatRoot is a coffee ordering app built with Kotlin, Jetpack Compose, Material 3, Room Database, and MVVM architecture.\n\n" +
                        "Auth runs in local development mode using salted SHA-256 hashes on this device.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close")
                }
            },
        )
    }
}

@Composable
private fun ProfileRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = NeatRootSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(NeatRootSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun ProfileRowWithDrawable(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = NeatRootSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(NeatRootSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

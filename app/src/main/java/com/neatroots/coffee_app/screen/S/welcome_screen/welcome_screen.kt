package com.neatroots.coffee_app.screen.S.welcome_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.components.NeatRootPrimaryButton
import com.neatroots.coffee_app.ui.theme.EspressoDark
import com.neatroots.coffee_app.ui.theme.LightInk
import com.neatroots.coffee_app.ui.theme.MutedLightInk
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing

@Composable
fun WelcomeScreen(navController: NavController) {
    val currentUser by AppContainer.authRepository.observeCurrentUser()
        .collectAsStateWithLifecycle(initialValue = null)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = EspressoDark),
    ) {
        Image(
            painter = painterResource(R.drawable.img_3),
            modifier = Modifier.fillMaxSize(),
            contentDescription = "Fresh brewed coffee",
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            EspressoDark.copy(alpha = 0.75f),
                            EspressoDark,
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = NeatRootSpacing.xl, vertical = NeatRootSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            Text(
                text = "Fall in love with Coffee in Blissful Delight!",
                style = MaterialTheme.typography.displaySmall,
                color = LightInk,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NeatRootSpacing.sm))
            Text(
                text = "Welcome to NeatRoot, your cozy coffee corner where every cup is crafted with care.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedLightInk,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NeatRootSpacing.xl))
            NeatRootPrimaryButton(
                text = "Get Started",
                onClick = {
                    val target = if (currentUser != null) Routes.HomeScreen else Routes.LoginScreen
                    navController.navigate(target) {
                        popUpTo(Routes.WelcomeScreen) { inclusive = true }
                    }
                },
            )
        }
    }
}

package com.neatroots.coffee_app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neatroots.coffee_app.data.local.ThemeMode
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.navigation.NavGraph
import com.neatroots.coffee_app.ui.theme.Coffee_appTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val themeMode by AppContainer.themePreferences.themeMode.collectAsStateWithLifecycle()
            val useDarkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            var isOnDarkHeader by remember { mutableStateOf(true) }

            // White status icons over dark theme or dark espresso headers; dark icons over Light Mode screens.
            LaunchedEffect(useDarkTheme, isOnDarkHeader) {
                val useLightStatusIcons = useDarkTheme || isOnDarkHeader
                enableEdgeToEdge(
                    statusBarStyle = if (useLightStatusIcons) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
            }

            Coffee_appTheme(darkTheme = useDarkTheme) {
                NavGraph(onDarkHeaderChanged = { isOnDarkHeader = it })
            }
        }
    }
}

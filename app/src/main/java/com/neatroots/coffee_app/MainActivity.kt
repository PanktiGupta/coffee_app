package com.neatroots.coffee_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.neatroots.coffee_app.navigation.NavGraph
import com.neatroots.coffee_app.screen.S.detailScreen.DetailScreen
import com.neatroots.coffee_app.screen.S.home_screen.HomeScreen
import com.neatroots.coffee_app.ui.theme.Coffee_appTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Coffee_appTheme {
                NavGraph()
            }
        }
    }
}

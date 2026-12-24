package com.neatroots.coffee_app.screen.S.welcome_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.theme.LightBrown


//@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WelcomeScreen(navController: NavController) {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(color = Color.Black)

    ){
        Image(
            painter = painterResource(R.drawable.img_3),
            modifier = Modifier.fillMaxSize(),
            contentDescription = "welcome_screen"
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 80.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text( text = "Fall in " +
                    "love with Coffee in Blissful Delight!",
                color = Color.White,
                fontWeight =  FontWeight.Bold,
                fontSize = 28.sp,
                textAlign = TextAlign.Center
                )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Welcome to my Cozy Coffee Cornor " + "where every Cup is Delight...!",
                color = Color.LightGray,
                fontWeight =  FontWeight.SemiBold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {navController.navigate(Routes.HomeScreen)},
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = buttonColors(
                    contentColor = Color.White,
                    containerColor = LightBrown
                )
            ) {
                Text(
                    text = "Get Started"

                    )
            }
        }
    }
}
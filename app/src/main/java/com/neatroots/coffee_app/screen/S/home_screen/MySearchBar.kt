package com.neatroots.coffee_app.screen.S.home_screen

import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.ui.theme.CharcoalGray
import com.neatroots.coffee_app.ui.theme.CoffeeBrown
import com.neatroots.coffee_app.ui.theme.CreamBeige
import com.neatroots.coffee_app.ui.theme.LightBrown
import org.w3c.dom.Text
import java.nio.file.WatchEvent

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MySearchBar() {
    var searchText by remember { mutableStateOf("") }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ){
        TextField(
            value = searchText,
            onValueChange = { searchText = it },
            placeholder = { Text( "Search Coffee", color = androidx.compose.ui.graphics.Color.Gray) },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.img_5),
                    contentDescription = "Search Icon",
                    modifier = Modifier.size(20.dp),
                    tint = androidx.compose.ui.graphics.Color.White
                )
            },
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 0.dp,
                bottomStart = 16.dp,
                bottomEnd = 0.dp
            ),
            singleLine = true,
            modifier = Modifier.weight(1f).height(56.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CreamBeige,
                unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFF2A2A2A),
                focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                disabledContainerColor = CoffeeBrown,
                cursorColor = androidx.compose.ui.graphics.Color.LightGray,
                focusedTextColor = androidx.compose.ui.graphics.Color.White

            )
        )
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
            onClick = {},
            modifier = Modifier
                .size(56.dp)
                .background(
                color = CoffeeBrown,
                shape = RoundedCornerShape(topStart = 0.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 16.dp)
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.img_9),
                contentDescription = "Filter Icon",
                tint = androidx.compose.ui.graphics.Color.White
            )
        }
    }
}

package com.neatroots.coffee_app.screen.S.home_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.ui.theme.Coffee_appTheme
import com.neatroots.coffee_app.ui.theme.EspressoSurfaceHigh
import com.neatroots.coffee_app.ui.theme.LightInk
import com.neatroots.coffee_app.ui.theme.MutedLightInk

@Preview(showBackground = true)
@Composable
fun MySearchBar() {
    Coffee_appTheme {
        var searchText by remember { mutableStateOf("") }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = {
                    Text(
                        text = "Search coffee",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLightInk,
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.img_5),
                        contentDescription = "Search",
                        modifier = Modifier.size(20.dp),
                        tint = LightInk,
                    )
                },
                shape = MaterialTheme.shapes.medium,
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = EspressoSurfaceHigh,
                    unfocusedContainerColor = EspressoSurfaceHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = LightInk,
                    unfocusedTextColor = LightInk,
                    focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                    unfocusedLeadingIconColor = MutedLightInk,
                    focusedPlaceholderColor = MutedLightInk,
                    unfocusedPlaceholderColor = MutedLightInk,
                ),
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.medium,
                    ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.img_9),
                    contentDescription = "Filter",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

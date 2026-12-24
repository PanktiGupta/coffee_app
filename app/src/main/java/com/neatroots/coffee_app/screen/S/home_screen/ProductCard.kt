package com.neatroots.coffee_app.screen.S.home_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.neatroots.coffee_app.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.neatroots.coffee_app.models.Product
import com.neatroots.coffee_app.navigation.Routes
import com.neatroots.coffee_app.ui.theme.CoffeeBrown
import com.neatroots.coffee_app.ui.theme.IvoryWhite
import com.neatroots.coffee_app.ui.theme.LightBrown

//@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProductCard(
    product: Product,
    modifier: Modifier = Modifier,
    navController: NavController
){
    Card(
        modifier = modifier.fillMaxWidth().padding(8.dp).clickable(
            onClick = { navController.navigate(Routes.Detailscreen(productId = product.id)) }
        ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                Image(painter = painterResource(product.imageRes),
                    contentDescription = "Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp))
                    )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(
                        color = Color.LightGray.copy(0.8f),
                            shape = RoundedCornerShape(8.dp)
                    )
                        .padding(8.dp,4.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.img_6),
                        contentDescription = "Add to favourite",
                        tint = LightBrown,
                        modifier = Modifier.size(30.dp)
                        )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = product.name , style = MaterialTheme.typography.titleMedium.copy(
                color = Color.Black,
                fontWeight = FontWeight.SemiBold
            ))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = product.discription,
                style = MaterialTheme.typography.bodySmall.copy(
                color = Color.Gray,
                fontWeight = FontWeight.Normal
            ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$${product.price}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CoffeeBrown
                    )
                )
                IconButton(onClick = {},
                    modifier = Modifier.background(
                        color = LightBrown
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(painter = painterResource(R.drawable.img_7),
                        contentDescription = "Add to Cart",
                        tint = IvoryWhite
                        )
                }
            }
        }
    }
}

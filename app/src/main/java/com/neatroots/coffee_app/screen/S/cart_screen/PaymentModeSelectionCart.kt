package com.neatroots.coffee_app.screen.S.cart_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neatroots.coffee_app.R
import com.neatroots.coffee_app.ui.theme.LightBrown

@Composable
fun PaymentModeSelectionCart(totalAmount: Double){
    var expanded by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf("Online") }
    val paymentMode = listOf("Cash on delivery","Online","Credit Card","Debit Card")
    Card(
        modifier = Modifier.fillMaxWidth().size(130.dp)
    ) {
        Column(
            modifier = Modifier.padding(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(
                            if (selectedMode == "Online") R.drawable.img_19
                            else R.drawable.img_21
                        ),
                        contentDescription = "Payment mode",
                        modifier = Modifier.size(20.dp),
                        tint = LightBrown
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Column() {
                        Text(
                            text = selectedMode,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        if(selectedMode == "Online"){
                            Text(
                                "$ $totalAmount",
                                style = MaterialTheme.typography.bodyLarge,
                                color = LightBrown,
                                fontWeight = FontWeight.Bold
                            )
                        }else{
                            Text(
                                "$ ${totalAmount + 1}" ,
                                style = MaterialTheme.typography.bodyLarge,
                                color = LightBrown,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                }
                Box{
                    Icon(
                        painter = painterResource(R.drawable.img_11),
                        contentDescription = "Change Payment mode",
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { expanded = true },
                        //tint = LightBrown
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        paymentMode.forEach { mode ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = mode,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                },
                                onClick = {
                                    selectedMode = mode
                                    expanded = false
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(
                                            if ( mode == "Online") R.drawable.img_19
                                            else R.drawable.img_21
                                        ),
                                        contentDescription = null,
                                        tint = LightBrown,
                                        modifier = Modifier.size(24.dp))
                                },
                                modifier = Modifier
                                    .padding(3.dp)
                                    .background(
                                        color = if (selectedMode == mode) LightBrown.copy(1.5f)
                                        else Color.Transparent
                                    )
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .size(35.dp),
                shape = RoundedCornerShape(10.dp),
                colors = buttonColors(
                    contentColor = Color.White,
                    containerColor = LightBrown
                )
            ) {
                Text(
                    text = "Place Order",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
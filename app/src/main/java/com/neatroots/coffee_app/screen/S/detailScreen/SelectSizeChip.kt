package com.neatroots.coffee_app.screen.S.detailScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neatroots.coffee_app.ui.theme.CharcoalGray
import com.neatroots.coffee_app.ui.theme.LightBrown

@Composable
fun SelectSizeChip(txt: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                color = if (selected) LightBrown else Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                1.dp,
                color = if (selected) Color(0xFFC67C4E) else Color(0xFFE1E1E1),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = txt,
            fontSize = 16.sp,
            color = if (selected) Color.White else CharcoalGray,
            fontWeight = FontWeight.SemiBold
        )
    }
}

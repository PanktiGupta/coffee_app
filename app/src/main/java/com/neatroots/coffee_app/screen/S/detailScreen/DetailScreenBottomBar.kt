package com.neatroots.coffee_app.screen.S.detailScreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neatroots.coffee_app.models.formatInr
import com.neatroots.coffee_app.screen.S.ui_components.AppMassageDialog
import com.neatroots.coffee_app.ui.components.NeatRootPrimaryButton
import com.neatroots.coffee_app.ui.theme.NeatRootSpacing

@Composable
fun DetailScreenBottomBar(price: Double) {
    var showDialog by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NeatRootSpacing.md, vertical = NeatRootSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Price",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatInr(price),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.width(NeatRootSpacing.xl))
            NeatRootPrimaryButton(
                text = "Add to Cart",
                onClick = { showDialog = true },
                modifier = Modifier.weight(1f),
            )
        }
    }

    AppMassageDialog(
        show = showDialog,
        tittle = "Added to Cart",
        massage = "Item added to your cart.",
        onDismiss = { showDialog = false },
    )
}

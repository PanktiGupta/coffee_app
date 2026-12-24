package com.neatroots.coffee_app.screen.S.ui_components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun AppMassageDialog(
    show: Boolean,
    tittle : String,
    massage : String,
    onDismiss : () -> Unit
){
    if(show){
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(text = tittle) },
            text = { Text( text = massage)},
            confirmButton = { TextButton(onClick = onDismiss)  {
                Text("OK")
            }}
        )
    }
}
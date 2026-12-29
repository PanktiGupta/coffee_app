package com.neatroots.coffee_app.models

import java.text.NumberFormat
import java.util.Locale

data class Product(
    val id: Int,
    val name: String,
    val discription: String,
    val price: Double,
    val imageRes: Int,
)

private val inrFormat: NumberFormat by lazy {
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
}

fun formatInr(amount: Double): String = inrFormat.format(amount)

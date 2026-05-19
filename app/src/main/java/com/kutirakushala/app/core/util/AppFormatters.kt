package com.kutirakushala.app.core.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import java.util.UUID

object AppFormatters {
    private val indianCurrencyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        currency = Currency.getInstance("INR")
        maximumFractionDigits = 0
    }

    fun formatCurrency(amount: Double): String = indianCurrencyFormatter.format(amount)

    fun formatCapacity(value: Int): String = "$value units"

    fun newId(): String = UUID.randomUUID().toString()
}

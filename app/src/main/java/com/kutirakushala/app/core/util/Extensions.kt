package com.kutirakushala.app.core.util

import android.content.Context
import android.content.Intent
import android.net.Uri

fun Context.openDialer(phone: String) {
    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
}

fun Context.openWhatsApp(phone: String, message: String) {
    val url = "https://wa.me/${phone.filter(Char::isDigit)}?text=${Uri.encode(message)}"
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

fun String.csvToList(): List<String> = split("|").filter { it.isNotBlank() }

fun List<String>.toCsv(): String = joinToString("|")

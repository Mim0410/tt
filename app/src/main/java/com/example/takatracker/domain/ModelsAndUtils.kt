package com.example.takatracker.domain

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// ── Categories ───────────────────────────────────────────────────────────────
object Categories {
    val list = listOf(
        "Food & Drink",
        "Transport",
        "Shopping",
        "Health",
        "Bills",
        "Entertainment",
        "Education",
        "Travel",
        "Home",
        "Sport",
        "Other"
    )
}

// ── Transaction Type ──────────────────────────────────────────────────────────
object TransactionType {
    const val INCOME = "INCOME"
    const val EXPENSE = "EXPENSE"
}

// ── Currency Formatter ────────────────────────────────────────────────────────
fun Double.toBDT(): String {
    val format = NumberFormat.getNumberInstance(Locale.US)
    format.maximumFractionDigits = 2
    format.minimumFractionDigits = 0
    return "৳ ${format.format(this)}"
}

// ── Date Formatter ────────────────────────────────────────────────────────────
fun Long.toFormattedDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.toShortDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(this))
}

// ── Category Icon Emoji ───────────────────────────────────────────────────────
fun getCategoryEmoji(category: String): String {
    return when (category) {
        "Food & Drink" -> "🍔"
        "Transport" -> "🚗"
        "Shopping" -> "🛍️"
        "Health" -> "💊"
        "Bills" -> "💡"
        "Entertainment" -> "🎬"
        "Education" -> "📚"
        "Travel" -> "✈️"
        "Home" -> "🏠"
        "Sport" -> "⚽"
        else -> "💰"
    }
}
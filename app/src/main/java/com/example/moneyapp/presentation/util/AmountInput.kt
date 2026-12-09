package com.example.moneyapp.presentation.util

/** Keeps digits and one decimal separator. Returns null if the input should be rejected. */
fun sanitizeAmountInput(input: String): String? {
    val sanitized = input.filter { it.isDigit() || it == '.' || it == ',' }
    return if (sanitized.count { it == '.' || it == ',' } > 1) null else sanitized
}
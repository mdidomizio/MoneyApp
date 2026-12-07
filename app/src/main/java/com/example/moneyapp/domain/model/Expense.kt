package com.example.moneyapp.domain.model

import java.math.BigDecimal
import java.time.LocalDate

const val HOME_CURRENCY = "EUR"

enum class Category { GROCERIES, RESTAURANT, TRANSPORT, SHOPPING, HEALTH, OTHER }

/** What the user enters, before conversion. */
data class ExpenseDraft(
    val merchant: String,
    val date: LocalDate,
    val category: Category,
    val amount: Money,
)

/** A booked expense. The conversion is frozen at the moment it was saved. */
data class Expense(
    val id: Long,
    val merchant: String,
    val date: LocalDate,
    val category: Category,
    val original: Money,
    val converted: Money,
    val rate: BigDecimal,
    val rateDate: LocalDate,
)

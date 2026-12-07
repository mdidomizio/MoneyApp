package com.example.moneyapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val merchant: String,
    val date: String,             // ISO date of the purchase
    val category: String,         // Category.name, never the ordinal
    val amount: String,           // BigDecimal.toPlainString()
    val currency: String,
    val convertedAmount: String,
    val convertedCurrency: String,
    val rate: String,
    val rateDate: String,
)
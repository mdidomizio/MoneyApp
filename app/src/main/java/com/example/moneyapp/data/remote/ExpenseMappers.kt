package com.example.moneyapp.data.remote

import com.example.moneyapp.data.local.ExpenseEntity
import com.example.moneyapp.domain.model.Category
import com.example.moneyapp.domain.model.Expense
import com.example.moneyapp.domain.model.Money
import java.math.BigDecimal
import java.time.LocalDate

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    merchant = merchant,
    date = date.toString(),
    category = category.name,
    amount = original.amount.toPlainString(),
    currency = original.currency,
    convertedAmount = converted.amount.toPlainString(),
    convertedCurrency = converted.currency,
    rate = rate.toPlainString(),
    rateDate = rateDate.toString(),
)

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    merchant = merchant,
    date = LocalDate.parse(date),
    category = Category.valueOf(category),
    original = Money(BigDecimal(amount), currency),
    converted = Money(BigDecimal(convertedAmount), convertedCurrency),
    rate = BigDecimal(rate),
    rateDate = LocalDate.parse(rateDate),
)
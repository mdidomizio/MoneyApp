package com.example.moneyapp.domain

import com.example.moneyapp.domain.model.Expense
import com.example.moneyapp.domain.model.ExpenseDraft
import com.example.moneyapp.domain.util.DataError
import kotlinx.coroutines.flow.Flow
import com.example.moneyapp.domain.util.Result

interface ExpenseRepository {
    fun observeExpenses(): Flow<List<Expense>>
    suspend fun addExpense(draft: ExpenseDraft): Result<Expense, DataError>
    suspend fun deleteExpense(id: Long)
}
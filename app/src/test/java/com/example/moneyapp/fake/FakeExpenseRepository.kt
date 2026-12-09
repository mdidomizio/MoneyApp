package com.example.moneyapp.fake

import com.example.moneyapp.domain.ExpenseRepository
import com.example.moneyapp.domain.model.Expense
import com.example.moneyapp.domain.model.ExpenseDraft
import com.example.moneyapp.domain.util.DataError
import com.example.moneyapp.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal

class FakeExpenseRepository : ExpenseRepository {
    val expenses = MutableStateFlow<List<Expense>>(emptyList())
    val drafts = mutableListOf<ExpenseDraft>()
    var addError: DataError? = null

    override fun observeExpenses(): Flow<List<Expense>> = expenses

    override suspend fun addExpense(draft: ExpenseDraft): Result<Expense, DataError> {
        drafts += draft
        addError?.let { return Result.Error(it) }
        val expense = Expense(
            id = drafts.size.toLong(),
            merchant = draft.merchant,
            date = draft.date,
            category = draft.category,
            original = draft.amount,
            converted = draft.amount,
            rate = BigDecimal.ONE,
            rateDate = draft.date,
        )
        expenses.update { it + expense }
        return Result.Success(expense)
    }

    override suspend fun deleteExpense(id: Long) {
        expenses.update { list -> list.filterNot { it.id == id } }
    }
}
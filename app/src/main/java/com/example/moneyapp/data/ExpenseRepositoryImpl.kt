package com.example.moneyapp.data

import com.example.moneyapp.data.local.ExpenseDao
import com.example.moneyapp.data.remote.toDomain
import com.example.moneyapp.data.remote.toEntity
import com.example.moneyapp.domain.ExpenseRepository
import com.example.moneyapp.domain.RatesRepository
import com.example.moneyapp.domain.model.ExchangeRate
import com.example.moneyapp.domain.model.Expense
import com.example.moneyapp.domain.model.ExpenseDraft
import com.example.moneyapp.domain.model.HOME_CURRENCY
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import javax.inject.Inject
import com.example.moneyapp.domain.util.Result
import com.example.moneyapp.domain.util.DataError

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val ratesRepository: RatesRepository,
) : ExpenseRepository {

    override fun observeExpenses(): Flow<List<Expense>> =
        expenseDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun addExpense(draft: ExpenseDraft): Result<Expense, DataError> {
        val rate = if (draft.amount.currency == HOME_CURRENCY) {
            ExchangeRate(HOME_CURRENCY, HOME_CURRENCY, BigDecimal.ONE, draft.date)
        } else {
            when (val result = ratesRepository.getRateOn(draft.amount.currency, HOME_CURRENCY, draft.date)) {
                is Result.Success -> result.data
                is Result.Error -> return result
            }
        }

        val expense = Expense(
            id = 0,
            merchant = draft.merchant.trim(),
            date = draft.date,
            category = draft.category,
            original = draft.amount,
            converted = draft.amount.convertWith(rate).rounded(),
            rate = rate.rate,
            rateDate = rate.date,
        )
        val id = expenseDao.insert(expense.toEntity())
        return Result.Success(expense.copy(id = id))
    }

    override suspend fun deleteExpense(id: Long) = expenseDao.delete(id)
}
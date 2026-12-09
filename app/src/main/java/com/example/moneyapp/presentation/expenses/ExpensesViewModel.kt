package com.example.moneyapp.presentation.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyapp.domain.ExpenseRepository
import com.example.moneyapp.domain.model.Expense
import com.example.moneyapp.domain.model.HOME_CURRENCY
import com.example.moneyapp.domain.model.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject
import java.time.Clock
import java.time.YearMonth

data class ExpensesUiState(
    val expenses: List<Expense> = emptyList(),
    val monthTotal: Money = Money(BigDecimal.ZERO, HOME_CURRENCY),
)

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val clock: Clock,
) : ViewModel() {

    val uiState: StateFlow<ExpensesUiState> = repository.observeExpenses()
        .map { expenses ->
            ExpensesUiState(expenses = expenses, monthTotal = totalForCurrentMonth(expenses))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpensesUiState())

    fun onDelete(id: Long) {
        viewModelScope.launch { repository.deleteExpense(id) }
    }

    private fun totalForCurrentMonth(expenses: List<Expense>): Money {
        val month = YearMonth.now(clock)
        val total = expenses
            .filter { YearMonth.from(it.date) == month }
            .fold(BigDecimal.ZERO) { sum, expense -> sum + expense.converted.amount }
        return Money(total, HOME_CURRENCY)
    }
}
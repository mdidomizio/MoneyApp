package com.example.moneyapp.presentation.expenses

import com.example.moneyapp.MainDispatcherRule
import com.example.moneyapp.domain.model.Category
import com.example.moneyapp.domain.model.Expense
import com.example.moneyapp.domain.model.Money
import com.example.moneyapp.fake.FakeExpenseRepository
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class ExpensesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC)

    private fun expense(id: Long, amount: String, date: String) = Expense(
        id = id,
        merchant = "Shop",
        date = LocalDate.parse(date),
        category = Category.OTHER,
        original = Money(BigDecimal(amount), "EUR"),
        converted = Money(BigDecimal(amount), "EUR"),
        rate = BigDecimal.ONE,
        rateDate = LocalDate.parse(date),
    )

    @Test
    fun `month total sums only this month's expenses`() = runTest {
        val repository = FakeExpenseRepository()
        val viewModel = ExpensesViewModel(repository, clock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        repository.expenses.value = listOf(
            expense(1, "12.50", "2026-12-01"),
            expense(2, "7.25", "2026-12-14"),
            expense(3, "100.00", "2026-11-30"),
        )

        assertEquals(0, BigDecimal("19.75").compareTo(viewModel.uiState.value.monthTotal.amount))
    }
}
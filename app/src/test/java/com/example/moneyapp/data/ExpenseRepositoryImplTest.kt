package com.example.moneyapp.data

import com.example.moneyapp.domain.model.Category
import com.example.moneyapp.domain.model.Expense
import com.example.moneyapp.domain.model.ExpenseDraft
import com.example.moneyapp.domain.model.Money
import com.example.moneyapp.domain.util.DataError
import com.example.moneyapp.fake.FakeExpenseDao
import com.example.moneyapp.fake.FakeRatesRepository
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import com.example.moneyapp.domain.util.Result

class ExpenseRepositoryImplTest {

    private val rates = FakeRatesRepository()
    private val dao = FakeExpenseDao()
    private val repository = ExpenseRepositoryImpl(dao, rates)

    private fun draft(amount: String, currency: String, date: LocalDate = LocalDate.of(2026, 12, 5)) =
        ExpenseDraft("Bäckerei", date, Category.GROCERIES, Money(BigDecimal(amount), currency))

    @Test
    fun `converts with the rate of the purchase date`() = runTest {
        val purchaseDate = LocalDate.of(2026, 12, 5)

        repository.addExpense(draft("10.00", "USD", purchaseDate))

        assertEquals(listOf(purchaseDate), rates.requestedRateDates)
    }

    @Test
    fun `stores the converted amount rounded and the rate's own date`() = runTest {
        val result = repository.addExpense(draft("10.00", "USD"))

        val expense = (result as Result.Success<Expense>).data
        assertEquals(Money(BigDecimal("9.51"), "EUR"), expense.converted)
        assertEquals(LocalDate.of(2026, 12, 4), expense.rateDate)
        assertEquals(1, dao.all.size)
    }

    @Test
    fun `an expense in the home currency needs no rate`() = runTest {
        val result = repository.addExpense(draft("12.50", "EUR"))

        val expense = (result as Result.Success<Expense>).data
        assertEquals(0, BigDecimal("12.50").compareTo(expense.converted.amount))
        assertTrue(rates.requestedRateDates.isEmpty())
    }

    @Test
    fun `nothing is saved when the rate is unavailable`() = runTest {
        rates.rateOnResult = Result.Error(DataError.NO_INTERNET)

        val result = repository.addExpense(draft("10.00", "USD"))

        assertEquals(Result.Error(DataError.NO_INTERNET), result)
        assertTrue(dao.all.isEmpty())
    }
}
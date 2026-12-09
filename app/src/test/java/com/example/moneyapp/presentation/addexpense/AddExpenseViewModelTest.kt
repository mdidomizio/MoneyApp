package com.example.moneyapp.presentation.addexpense

import com.example.moneyapp.MainDispatcherRule
import com.example.moneyapp.domain.util.DataError
import com.example.moneyapp.fake.FakeExpenseRepository
import com.example.moneyapp.fake.FakeRatesRepository
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class AddExpenseViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC)
    private val repository = FakeExpenseRepository()
    private fun viewModel() = AddExpenseViewModel(repository, FakeRatesRepository(), clock)

    @Test
    fun `save is disabled without a merchant or a positive amount`() {
        val viewModel = viewModel()
        assertFalse(viewModel.uiState.value.canSave)

        viewModel.onAction(AddExpenseAction.OnMerchantChanged("Bakery"))
        viewModel.onAction(AddExpenseAction.OnAmountChanged("0"))
        assertFalse(viewModel.uiState.value.canSave)

        viewModel.onAction(AddExpenseAction.OnAmountChanged("4,20"))
        assertTrue(viewModel.uiState.value.canSave)
    }

    @Test
    fun `saving a valid expense sends Saved`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(AddExpenseAction.OnMerchantChanged("Bakery"))
        viewModel.onAction(AddExpenseAction.OnAmountChanged("4,20"))

        viewModel.onAction(AddExpenseAction.OnSaveClicked)

        assertEquals(AddExpenseEvent.Saved, viewModel.events.first())
        assertEquals(BigDecimal("4.20"), repository.drafts.single().amount.amount)
        assertEquals(LocalDate.of(2026, 12, 15), repository.drafts.single().date)
    }

    @Test
    fun `a failed save shows the error and keeps the form`() {
        repository.addError = DataError.NO_INTERNET
        val viewModel = viewModel()
        viewModel.onAction(AddExpenseAction.OnMerchantChanged("Bakery"))
        viewModel.onAction(AddExpenseAction.OnAmountChanged("4,20"))

        viewModel.onAction(AddExpenseAction.OnSaveClicked)

        assertEquals(DataError.NO_INTERNET, viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.canSave)
    }
}
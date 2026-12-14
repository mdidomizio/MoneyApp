package com.example.moneyapp.presentation.addexpense

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyapp.domain.ExpenseRepository
import com.example.moneyapp.domain.RatesRepository
import com.example.moneyapp.domain.model.Category
import com.example.moneyapp.domain.model.Currency
import com.example.moneyapp.domain.model.ExpenseDraft
import com.example.moneyapp.domain.model.HOME_CURRENCY
import com.example.moneyapp.domain.model.Money
import com.example.moneyapp.domain.util.DataError
import com.example.moneyapp.domain.util.Result
import com.example.moneyapp.presentation.util.sanitizeAmountInput
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.Clock
import java.time.LocalDate

data class AddExpenseUiState(
    val merchant: String = "",
    val amountInput: String = "",
    val currency: String = HOME_CURRENCY,
    val date: LocalDate,
    val category: Category = Category.OTHER,
    val currencies: List<Currency> = emptyList(),
    val isSaving: Boolean = false,
    val error: DataError? = null,
    val isReview: Boolean = false
) {
    val amount: BigDecimal?
        get() = amountInput.replace(',', '.').toBigDecimalOrNull()

    val canSave: Boolean
        get() = merchant.isNotBlank() && amount?.signum() == 1 && !isSaving
}

sealed interface AddExpenseAction {
    data class OnMerchantChanged(val value: String) : AddExpenseAction
    data class OnAmountChanged(val value: String) : AddExpenseAction
    data class OnCurrencySelected(val code: String) : AddExpenseAction
    data class OnDateSelected(val date: LocalDate) : AddExpenseAction
    data class OnCategorySelected(val category: Category) : AddExpenseAction
    data object OnSaveClicked : AddExpenseAction
}

sealed interface AddExpenseEvent {
    data object Saved : AddExpenseEvent
}

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val ratesRepository: RatesRepository,
    clock: Clock,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState(savedStateHandle, LocalDate.now(clock)))

    private fun initialState(
        handle: SavedStateHandle,
        today: LocalDate
    ): AddExpenseUiState {
        val merchant = handle.get<String>("merchant")
        val amount = handle.get<String>("amount")
        val currency = handle.get<String>("currency")
        val date = handle.get<String>("date")?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val category = handle.get<String>("category")?.let { runCatching { Category.valueOf(it) }.getOrNull() }

        return AddExpenseUiState(
            merchant = merchant.orEmpty(),
            amountInput = amount.orEmpty(),
            currency = currency ?: HOME_CURRENCY,
            date = date ?: today,
            category = category ?: Category.OTHER,
            isReview = listOf(merchant, amount, currency, date, category).any{ it != null },
        )
    }

    val uiState = _uiState.asStateFlow()

    private val _events = Channel<AddExpenseEvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            when (val result = ratesRepository.getCurrencies()) {
                is Result.Success -> _uiState.update { it.copy(currencies = result.data) }
                is Result.Error -> Unit
            }
        }
    }

    fun onAction(action: AddExpenseAction) {
        when (action) {
            is AddExpenseAction.OnMerchantChanged -> _uiState.update { it.copy(merchant = action.value) }
            is AddExpenseAction.OnAmountChanged -> {
                val sanitized = sanitizeAmountInput(action.value) ?: return
                _uiState.update { it.copy(amountInput = sanitized) }
            }
            is AddExpenseAction.OnCurrencySelected -> _uiState.update { it.copy(currency = action.code) }
            is AddExpenseAction.OnDateSelected -> _uiState.update { it.copy(date = action.date) }
            is AddExpenseAction.OnCategorySelected -> _uiState.update { it.copy(category = action.category) }
            AddExpenseAction.OnSaveClicked -> save()
        }
    }

    private fun save() {
        val state = uiState.value
        val amount = state.amount ?: return
        if (!state.canSave) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            val draft = ExpenseDraft(
                state.merchant,
                state.date,
                state.category,
                Money(amount, state.currency)
            )
            when (val result = expenseRepository.addExpense(draft)) {
                is Result.Success -> _events.send(AddExpenseEvent.Saved)
                is Result.Error -> _uiState.update { it.copy(isSaving = false, error = result.error) }
            }
        }
    }
}
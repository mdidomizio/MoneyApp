package com.example.moneyapp.presentation.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyapp.domain.ReceiptTextExtractor
import com.example.moneyapp.domain.ScanError
import com.example.moneyapp.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data object Processing : ScanUiState
    data class Success(val text: String) : ScanUiState
    data class Error(val error: ScanError) : ScanUiState
}

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val extractor: ReceiptTextExtractor,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun onImageSelected(imageUri: String) {
        viewModelScope.launch {
            _uiState.value = ScanUiState.Processing
            _uiState.value = when (val result = extractor.extractText(imageUri)) {
                is Result.Success -> ScanUiState.Success(result.data)
                is Result.Error -> ScanUiState.Error(result.error)
            }
        }
    }
}
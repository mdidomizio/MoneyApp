package com.example.moneyapp.presentation.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyapp.domain.ReceiptTextExtractor
import com.example.moneyapp.domain.ScanError
import com.example.moneyapp.domain.receipt.ParsedReceipt
import com.example.moneyapp.domain.receipt.ReceiptParser
import com.example.moneyapp.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data object Processing : ScanUiState
    data class Success(val text: String, val receipt: ParsedReceipt?) : ScanUiState
    data class Error(val error: ScanError) : ScanUiState
}

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val extractor: ReceiptTextExtractor,
    private val parser: ReceiptParser
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun onImageSelected(imageUri: String) {
        viewModelScope.launch {
            _uiState.value = ScanUiState.Processing
            _uiState.value = when (val ocr = extractor.extractText(imageUri)) {
                is Result.Success -> {
                    val receipt = when (val parsed = parser.parse(ocr.data)) {
                        is Result.Success -> parsed.data
                        is Result.Error -> null
                    }
                    ScanUiState.Success(text = ocr.data, receipt = receipt)
                }
                is Result.Error -> ScanUiState.Error(ocr.error)
            }
        }
    }
}
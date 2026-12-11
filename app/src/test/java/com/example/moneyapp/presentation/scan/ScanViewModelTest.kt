package com.example.moneyapp.presentation.scan

import com.example.moneyapp.MainDispatcherRule
import com.example.moneyapp.domain.ScanError
import com.example.moneyapp.domain.util.Result
import com.example.moneyapp.fake.FakeReceiptTextExtractor
import junit.framework.TestCase.assertEquals
import org.junit.Rule
import org.junit.Test

class ScanViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `starts idle`() {
        val viewModel = ScanViewModel(FakeReceiptTextExtractor())
        assertEquals(ScanUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun `recognised text is shown`() {
        val extractor = FakeReceiptTextExtractor()
        val viewModel = ScanViewModel(extractor)

        viewModel.onImageSelected("content://test/receipt.jpg")

        assertEquals(ScanUiState.Success(extractor.successText()), viewModel.uiState.value)
        assertEquals(listOf("content://test/receipt.jpg"), extractor.requestedUris)
    }

    @Test
    fun `a photo without text shows the matching error`() {
        val extractor = FakeReceiptTextExtractor().apply { result = Result.Error(ScanError.NO_TEXT_FOUND) }
        val viewModel = ScanViewModel(extractor)

        viewModel.onImageSelected("content://test/blank.jpg")

        assertEquals(ScanUiState.Error(ScanError.NO_TEXT_FOUND), viewModel.uiState.value)
    }

    private fun FakeReceiptTextExtractor.successText() = (result as Result.Success<String>).data
}
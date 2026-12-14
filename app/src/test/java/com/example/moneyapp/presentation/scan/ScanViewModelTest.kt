package com.example.moneyapp.presentation.scan

import com.example.moneyapp.MainDispatcherRule
import com.example.moneyapp.domain.ScanError
import com.example.moneyapp.domain.receipt.ParseError
import com.example.moneyapp.domain.receipt.ParsedReceipt
import com.example.moneyapp.domain.util.Result
import com.example.moneyapp.fake.FakeReceiptParser
import com.example.moneyapp.fake.FakeReceiptTextExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class ScanViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `starts idle`() {
        val viewModel = ScanViewModel(FakeReceiptTextExtractor(), FakeReceiptParser())
        assertEquals(ScanUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun `recognised text is shown`() {
        val extractor = FakeReceiptTextExtractor()
        val parser = FakeReceiptParser()
        val viewModel = ScanViewModel(extractor, parser)

        viewModel.onImageSelected("content://test/receipt.jpg")

        assertEquals(ScanUiState.Success(extractor.successText(), parser.successReceipt()), viewModel.uiState.value)
        assertEquals(listOf("content://test/receipt.jpg"), extractor.requestedUris)
    }

    @Test
    fun `a photo without text shows the matching error`() {
        val extractor = FakeReceiptTextExtractor().apply { result = Result.Error(ScanError.NO_TEXT_FOUND) }
        val parser = FakeReceiptParser()
        val viewModel = ScanViewModel(extractor, parser)

        viewModel.onImageSelected("content://test/blank.jpg")

        assertEquals(ScanUiState.Error(ScanError.NO_TEXT_FOUND), viewModel.uiState.value)
    }

    @Test
    fun `the recognised text is parsed into a draft`() {
        val extractor = FakeReceiptTextExtractor()
        val parser = FakeReceiptParser()
        val viewModel = ScanViewModel(extractor, parser)

        viewModel.onImageSelected("content://test/receipt.jpg")

        val state = viewModel.uiState.value as ScanUiState.Success
        assertEquals(BigDecimal("4.00"), state.receipt?.total)
        assertEquals(listOf(state.text), parser.receivedTexts)
    }

    @Test
    fun `when nothing is parsed, the text is still shown`() {
        val parser = FakeReceiptParser().apply { result = Result.Error(ParseError.NOTHING_FOUND) }
        val viewModel = ScanViewModel(FakeReceiptTextExtractor(), parser)

        viewModel.onImageSelected("content://test/receipt.jpg")

        val state = viewModel.uiState.value as ScanUiState.Success
        assertNull(state.receipt)
    }

    private fun FakeReceiptTextExtractor.successText() = (result as Result.Success<String>).data
    private fun FakeReceiptParser.successReceipt() =  (result as Result.Success<ParsedReceipt>).data
}
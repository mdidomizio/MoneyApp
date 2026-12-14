package com.example.moneyapp.fake

import com.example.moneyapp.domain.receipt.ParseError
import com.example.moneyapp.domain.receipt.ParsedReceipt
import com.example.moneyapp.domain.receipt.ReceiptParser
import com.example.moneyapp.domain.util.Result
import java.math.BigDecimal

class FakeReceiptParser : ReceiptParser {
    override val id = "fake"
    var available = true
    var result: com.example.moneyapp.domain.util.Result<ParsedReceipt, ParseError> = Result.Success(
        ParsedReceipt(merchant = "Bakery", total = BigDecimal("4.00"), currency = "EUR"),
    )
    val receivedTexts = mutableListOf<String>()

    override suspend fun isAvailable() = available

    override suspend fun parse(ocrText: String): Result<ParsedReceipt, ParseError> {
        receivedTexts += ocrText
        return result
    }
}
package com.example.moneyapp.data.receipet

import com.example.moneyapp.domain.receipt.ParseError
import com.example.moneyapp.domain.receipt.ParsedReceipt
import com.example.moneyapp.domain.receipt.ReceiptParser
import com.example.moneyapp.domain.util.Result
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class RuleBasedReceiptParser @Inject constructor(
    private val clock: Clock,
) : ReceiptParser {

    override val id = "rules"

    override suspend fun isAvailable() = true

    override suspend fun parse(ocrText: String): Result<ParsedReceipt, ParseError> {
        val lines = ocrText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val receipt = ParsedReceipt(
            merchant = ReceiptRules.findMerchant(lines),
            date = ReceiptRules.findDate(ocrText, LocalDate.now(clock)),
            total = ReceiptRules.findTotal(lines),
            currency = ReceiptRules.findCurrency(ocrText),
            category = null,
        )
        return if (receipt.total == null && receipt.date == null && receipt.merchant == null) {
            Result.Error(ParseError.NOTHING_FOUND)
        } else {
            Result.Success(receipt)
        }
    }
}
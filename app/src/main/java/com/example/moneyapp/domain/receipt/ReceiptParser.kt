package com.example.moneyapp.domain.receipt

import com.example.moneyapp.domain.model.Category
import com.example.moneyapp.domain.util.Result
import java.math.BigDecimal
import java.time.LocalDate

interface ReceiptParser {
    val id: String
    suspend fun isAvailable(): Boolean
    suspend fun parse(ocrText: String): Result<ParsedReceipt, ParseError>
}

enum class ParseError {
    NOTHING_FOUND,   // the text contains nothing usable
    INVALID_OUTPUT,  // an AI parser returned something unusable (Milestone 4)
    UNAVAILABLE,     // the parser can't run on this device right now (Milestones 4 and 5)
    QUOTA_EXCEEDED,  // the cloud free tier is used up (Milestone 4)
    NETWORK          // the cloud request failed (Milestone 4)
}

data class ParsedReceipt(
    val merchant: String? = null,
    val date: LocalDate? = null,
    val total: BigDecimal? = null,
    val currency: String? = null,
    val category: Category? = null,
)
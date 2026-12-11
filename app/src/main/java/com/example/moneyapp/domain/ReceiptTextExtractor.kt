package com.example.moneyapp.domain

import com.example.moneyapp.domain.util.Result

enum class ScanError { IMAGE_UNREADABLE, NO_TEXT_FOUND, UNKNOWN }

interface ReceiptTextExtractor {
    suspend fun extractText(imageUri: String): Result<String, ScanError>
}
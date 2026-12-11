package com.example.moneyapp.fake

import com.example.moneyapp.domain.ReceiptTextExtractor
import com.example.moneyapp.domain.ScanError
import com.example.moneyapp.domain.util.Result

class FakeReceiptTextExtractor : ReceiptTextExtractor {
    var result: Result<String, ScanError> = Result.Success("BÄCKEREI MÜLLER\nBrezel 1,20\nSUMME EUR 1,20")
    val requestedUris = mutableListOf<String>()

    override suspend fun extractText(imageUri: String): Result<String, ScanError> {
        requestedUris += imageUri
        return result
    }
}
package com.example.moneyapp.data

import android.content.Context
import androidx.core.net.toUri
import com.example.moneyapp.domain.ReceiptTextExtractor
import com.example.moneyapp.domain.ScanError
import com.example.moneyapp.domain.util.Result
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.io.IOException
import javax.inject.Inject

class MlKitReceiptTextExtractor @Inject constructor(
    @ApplicationContext private val context: Context,
) : ReceiptTextExtractor {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun extractText(imageUri: String): Result<String, ScanError> {
        val image = try {
            InputImage.fromFilePath(context, imageUri.toUri())
        } catch (e: IOException) {
            return Result.Error(ScanError.IMAGE_UNREADABLE)
        }

        return try {
            val text = recognizer.process(image).await().text
            if (text.isBlank()) Result.Error(ScanError.NO_TEXT_FOUND) else Result.Success(text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(ScanError.UNKNOWN)
        }
    }
}
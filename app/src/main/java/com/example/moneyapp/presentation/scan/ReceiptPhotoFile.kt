package com.example.moneyapp.presentation.scan

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

fun Context.createReceiptPhotoUri(): Uri {
    val directory = File(cacheDir, "receipts").apply { mkdirs() }
    val file = File(directory, "receipt.jpg")
    return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
}
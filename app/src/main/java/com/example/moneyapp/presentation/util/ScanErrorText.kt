package com.example.moneyapp.presentation.util

import androidx.annotation.StringRes
import com.example.moneyapp.R
import com.example.moneyapp.domain.ScanError

@StringRes
fun ScanError.toMessageRes(): Int = when (this) {
    ScanError.IMAGE_UNREADABLE -> R.string.scan_error_unreadable
    ScanError.NO_TEXT_FOUND -> R.string.scan_error_no_text
    ScanError.UNKNOWN -> R.string.scan_error_unknown
}
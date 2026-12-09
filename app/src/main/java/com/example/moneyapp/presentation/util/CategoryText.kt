package com.example.moneyapp.presentation.util

import androidx.annotation.StringRes
import com.example.moneyapp.R
import com.example.moneyapp.domain.model.Category

@StringRes
fun Category.labelRes(): Int = when (this) {
    Category.GROCERIES -> R.string.category_groceries
    Category.RESTAURANT -> R.string.category_restaurant
    Category.TRANSPORT -> R.string.category_transport
    Category.SHOPPING -> R.string.category_shopping
    Category.HEALTH -> R.string.category_health
    Category.OTHER -> R.string.category_other
}
package com.example.moneyapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedRateEntity::class,
        CachedCurrencyEntity::class,
        ExpenseEntity::class
               ],
    version = 3,
    exportSchema = true
)
abstract class MoneyDataBase : RoomDatabase() {
    abstract fun rateDao(): RateDao
    abstract fun currencyDao(): CurrencyDao
    abstract fun expenseDao(): ExpenseDao
}
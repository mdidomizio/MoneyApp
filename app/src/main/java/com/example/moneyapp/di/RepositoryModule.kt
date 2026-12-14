package com.example.moneyapp.di

import com.example.moneyapp.data.AndroidConnectivityObserver
import com.example.moneyapp.data.ExpenseRepositoryImpl
import com.example.moneyapp.data.MlKitReceiptTextExtractor
import com.example.moneyapp.data.RateRepositoryImpl
import com.example.moneyapp.data.receipet.RuleBasedReceiptParser
import com.example.moneyapp.domain.ConnectivityObserver
import com.example.moneyapp.domain.ExpenseRepository
import com.example.moneyapp.domain.RatesRepository
import com.example.moneyapp.domain.ReceiptTextExtractor
import com.example.moneyapp.domain.receipt.ReceiptParser
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRateRepository(
        impl: RateRepositoryImpl
    ): RatesRepository

    @Binds
    @Singleton
    abstract fun bindConnectivityObserver(
        impl: AndroidConnectivityObserver
    ): ConnectivityObserver

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindReceiptTextExtractor(impl: MlKitReceiptTextExtractor): ReceiptTextExtractor

    @Binds
    @Singleton
    abstract fun bindReceiptParser(impl: RuleBasedReceiptParser): ReceiptParser
}
package com.example.moneyapp.fake

import com.example.moneyapp.domain.RatesRepository
import com.example.moneyapp.domain.model.Currency
import com.example.moneyapp.domain.model.ExchangeRate
import com.example.moneyapp.domain.model.LatestRate
import com.example.moneyapp.domain.model.RateSource
import com.example.moneyapp.domain.util.DataError
import com.example.moneyapp.domain.util.Result
import java.math.BigDecimal
import java.time.LocalDate

class FakeRatesRepository : RatesRepository {

    var rateResult: Result<LatestRate, DataError> =
        Result.Success(
            data = LatestRate(
                rate = ExchangeRate(
                    "EUR",
                    "USD",
                    BigDecimal("1.1568"),
                    LocalDate.of(2026, 9, 29)
                ),
                source = RateSource.Network
            )
        )

    val requestedPairs = mutableListOf<Pair<String, String>>()
    var rateOnResult: Result<ExchangeRate, DataError> =
        Result.Success(ExchangeRate("USD", "EUR", BigDecimal("0.9512"), LocalDate.of(2026, 12, 4)))
    val requestedRateDates = mutableListOf<LocalDate>()

    override suspend fun getCurrencies(): Result<List<Currency>, DataError> =
        Result.Success(emptyList())

    override suspend fun getLatestRate(base: String, quote: String): Result<LatestRate, DataError> {
        requestedPairs += base to quote
        return rateResult
    }

    override suspend fun getRateOn(
        base: String,
        quote: String,
        date: LocalDate
    ): Result<ExchangeRate, DataError> {
        requestedRateDates += date
        return rateOnResult
    }

    override suspend fun getRateHistory(
        base: String,
        quote: String,
        from: LocalDate,
    ): Result<List<ExchangeRate>, DataError> = Result.Success(emptyList())

    override suspend fun syncRates(): Result<Unit, DataError> = Result.Success(Unit)

}
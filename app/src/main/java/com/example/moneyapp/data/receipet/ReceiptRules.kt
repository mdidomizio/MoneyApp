package com.example.moneyapp.data.receipet

import java.math.BigDecimal
import java.time.LocalDate

internal object ReceiptRules {
    /** An amount with exactly two decimals: 1,20 · 12.50 · 1.234,56 · 1,234.56 */
    private val amountRegex = Regex("""(?<![\d.,])\d+(?:[.,]\d{3})*[.,]\d{2}(?![.,]?\d)""")

    private val totalKeywords =
        Regex("""(?iu)\b(summe|gesamt|zu zahlen|total|totale|importo|amount due)\b""")

    private val paymentKeywords =
        Regex("""(?iu)\b(bar|gegeben|rückgeld|cash|change|tendered|contanti|resto)\b""")

    private val isoDate = Regex("""(?<!\d)(\d{4})-(\d{2})-(\d{2})(?!\d)""")
    private val europeanDate = Regex("""(?<!\d)(\d{1,2})[./-](\d{1,2})[./-](\d{4}|\d{2})(?!\d)""")

    private val currencyTokens = listOf(
        Regex("""(?iu)\beuro?\b|€""") to "EUR",
        Regex("""(?iu)\bchf\b""") to "CHF",
        Regex("""(?iu)\bgbp\b|£""") to "GBP",
        Regex("""(?iu)\busd\b|\$""") to "USD",
    )

    fun parseAmount(raw: String): BigDecimal? {
        val separatorIndex = raw.length - 3
        val integerPart = raw.substring(0, separatorIndex).filter(Char::isDigit)
        val fraction = raw.substring(separatorIndex + 1)
        return "$integerPart.$fraction".toBigDecimalOrNull()
    }

    fun findTotal(lines: List<String>): BigDecimal? {
        // 1. An amount on a line that says "total"
        lines.filter { totalKeywords.containsMatchIn(it) }
            .firstNotNullOfOrNull { line -> amountRegex.findAll(line).lastOrNull()?.let { parseAmount(it.value) } }
            ?.let { return it }

        // 2. Otherwise the largest amount, ignoring cash and change lines
        return lines
            .filterNot { paymentKeywords.containsMatchIn(it) }
            .flatMap { line -> amountRegex.findAll(line).mapNotNull { parseAmount(it.value) }.toList() }
            .maxOrNull()
    }
    fun findDate(text: String, today: LocalDate): LocalDate? {
        val iso = isoDate.findAll(text).map { match ->
            val (year, month, day) = match.destructured
            safeDate(year.toInt(), month.toInt(), day.toInt())
        }
        val european = europeanDate.findAll(text).map { match ->
            val (day, month, year) = match.destructured
            val fullYear = year.toInt().let { if (it < 100) 2000 + it else it }
            safeDate(fullYear, month.toInt(), day.toInt())
        }
        return (iso + european).filterNotNull().firstOrNull { !it.isAfter(today) }
    }

    fun findCurrency(text: String): String? =
        currencyTokens.firstOrNull { (regex, _) -> regex.containsMatchIn(text) }?.second

    fun findMerchant(lines: List<String>): String? =
        lines.firstOrNull { line ->
            line.count(Char::isLetter) >= 3 &&
                    line.split(Regex("""\s+""")).size <= 5 &&
                    !amountRegex.containsMatchIn(line)
        }?.take(40)

    private fun safeDate(year: Int, month: Int, day: Int): LocalDate? =
        runCatching { LocalDate.of(year, month, day) }.getOrNull()

}
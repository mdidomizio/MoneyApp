package com.example.moneyapp.data.receipt

import com.example.moneyapp.data.receipet.RuleBasedReceiptParser
import com.example.moneyapp.domain.receipt.ParseError
import com.example.moneyapp.domain.receipt.ParsedReceipt
import com.example.moneyapp.domain.util.Result
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset


class RuleBasedReceiptParserTest {

    private val clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC)
    private val parser = RuleBasedReceiptParser(clock)

    @Test
    fun `reads a complete German receipt`() = runTest {
        val text = """
            BÄCKEREI MÜLLER
            Hauptstr. 1, Berlin
            Brezel          1,20
            Kaffee          2,80
            SUMME EUR       4,00
            Bar            10,00
            05.12.2026 08:14
        """.trimIndent()

        val receipt = (parser.parse(text) as Result.Success<ParsedReceipt>).data

        assertEquals("BÄCKEREI MÜLLER", receipt.merchant)
        assertEquals(BigDecimal("4.00"), receipt.total)
        assertEquals("EUR", receipt.currency)
        assertEquals(LocalDate.of(2026, 12, 5), receipt.date)
    }

    @Test
    fun `text without anything usable is an error`() = runTest {
        assertEquals(Result.Error(ParseError.NOTHING_FOUND), parser.parse("..."))
    }

    @Test
    fun `text without a total is not treated as a receipt`() = runTest {
        val text = """
        It was the best of times, it was the worst of times,
        it was the age of wisdom, it was the age of foolishness.
    """.trimIndent()

        assertEquals(Result.Error(ParseError.NOTHING_FOUND), parser.parse(text))
    }
}
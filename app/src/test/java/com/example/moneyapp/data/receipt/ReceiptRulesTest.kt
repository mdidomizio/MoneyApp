package com.example.moneyapp.data.receipt

import com.example.moneyapp.data.receipet.ReceiptRules
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class ReceiptRulesTest {

    private val today = LocalDate.of(2026, 12, 15)

    @Test
    fun `parses German, Italian and English amount formats`() {
        assertEquals(BigDecimal("1234.56"), ReceiptRules.parseAmount("1.234,56"))
        assertEquals(BigDecimal("1234.56"), ReceiptRules.parseAmount("1,234.56"))
        assertEquals(BigDecimal("12.50"), ReceiptRules.parseAmount("12,50"))
    }

    @Test
    fun `finds the total on the keyword line`() {
        val lines = listOf("Brezel 1,20", "Kaffee 2,80", "SUMME EUR 4,00", "Bar 10,00", "Rückgeld 6,00")
        assertEquals(BigDecimal("4.00"), ReceiptRules.findTotal(lines))
    }

    @Test
    fun `falls back to the largest amount but ignores cash lines`() {
        // ML Kit put the prices in a separate block, so the keyword line has no amount
        val lines = listOf("PANE", "LATTE", "TOTALE", "1,20", "1,49", "2,69", "CONTANTI 5,00", "RESTO 2,31")
        assertEquals(BigDecimal("2.69"), ReceiptRules.findTotal(lines))
    }

    @Test
    fun `does not treat a subtotal as the total`() {
        val lines = listOf("Subtotal 8.00", "Tax 0.64", "Total 8.64")
        assertEquals(BigDecimal("8.64"), ReceiptRules.findTotal(lines))
    }

    @Test
    fun `reads European and ISO dates`() {
        assertEquals(LocalDate.of(2026, 12, 5), ReceiptRules.findDate("05.12.2026 14:35", today))
        assertEquals(LocalDate.of(2026, 12, 5), ReceiptRules.findDate("05/12/26", today))
        assertEquals(LocalDate.of(2026, 12, 5), ReceiptRules.findDate("2026-12-05", today))
    }

    @Test
    fun `skips dates in the future`() {
        val text = "Datum 05.12.2026\nUmtausch bis 05.01.2027"
        assertEquals(LocalDate.of(2026, 12, 5), ReceiptRules.findDate(text, today))
    }

    @Test
    fun `a date is not mistaken for an amount`() {
        assertNull(ReceiptRules.findTotal(listOf("12.12.2026")))
    }

    @Test
    fun `recognises currencies, including uppercase EURO`() {
        assertEquals("EUR", ReceiptRules.findCurrency("TOTALE EURO 2,69"))
        assertEquals("CHF", ReceiptRules.findCurrency("Total CHF 12.50"))
        assertNull(ReceiptRules.findCurrency("Total 12.50"))
    }

    @Test
    fun `the merchant is the first line with letters and no price`() {
        val lines = listOf("***", "BÄCKEREI MÜLLER", "Hauptstr. 1", "Brezel 1,20")
        assertEquals("BÄCKEREI MÜLLER", ReceiptRules.findMerchant(lines))
    }
}
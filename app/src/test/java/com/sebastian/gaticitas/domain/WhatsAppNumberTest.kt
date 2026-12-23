package com.sebastian.gaticitas.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WhatsAppNumberTest {
    @Test
    fun `local mobile gets the country code`() {
        assertEquals("573001234567", whatsAppNumber("300 123-4567"))
    }

    @Test
    fun `number that already has the country code is kept`() {
        assertEquals("573001234567", whatsAppNumber("57 300 1234567"))
    }

    @Test
    fun `plus prefix keeps a foreign number`() {
        assertEquals("34612345678", whatsAppNumber("+34 612 345 678"))
    }

    @Test
    fun `numbers that cannot be completed give null`() {
        assertNull(whatsAppNumber("6041234567"))
        assertNull(whatsAppNumber("1234567"))
        assertNull(whatsAppNumber(""))
        assertNull(whatsAppNumber("+12"))
    }
}

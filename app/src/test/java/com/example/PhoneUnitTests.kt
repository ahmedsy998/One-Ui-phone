package com.example

import com.example.data.device.PhoneIntentHelper
import com.example.data.model.CallerBackgroundCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneUnitTests {

    @Test
    fun `background catalog contains 16 unique themes`() {
        val all = CallerBackgroundCatalog.all
        assertEquals(16, all.size)
        assertEquals(16, all.map { it.id }.toSet().size)
        assertEquals(16, all.map { it.titleRes }.toSet().size)
    }

    @Test
    fun `phone number normalization handles international format`() {
        assertEquals("+966501234567", PhoneIntentHelper.normalizePhoneNumber("+966 50-123-4567"))
        assertEquals("0501234567", PhoneIntentHelper.normalizePhoneNumber("(050) 123 4567"))
    }

    @Test
    fun `phonesMatch equates local and international suffixes`() {
        assertTrue(PhoneIntentHelper.phonesMatch("+966501234567", "0501234567"))
        assertFalse(PhoneIntentHelper.phonesMatch("0501234567", "0559998888"))
    }

    @Test
    fun `isValidDialableNumber rejects empty and alpha strings`() {
        assertFalse(PhoneIntentHelper.isValidDialableNumber(""))
        assertFalse(PhoneIntentHelper.isValidDialableNumber("abc"))
        assertTrue(PhoneIntentHelper.isValidDialableNumber("*100#"))
        assertTrue(PhoneIntentHelper.isValidDialableNumber("+201001234567"))
    }
}

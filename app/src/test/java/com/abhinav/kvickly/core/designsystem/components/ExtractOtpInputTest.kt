package com.abhinav.kvickly.core.designsystem.components

import org.junit.Assert.assertEquals
import org.junit.Test

class ExtractOtpInputTest {
    @Test
    fun extractsSixDigitsOnDirectPaste() {
        assertEquals("123456", extractOtpInput("", "123456", 6))
    }

    @Test
    fun extractsSixDigitCodeFromSmsMessage() {
        assertEquals("654321", extractOtpInput("", "Your Kvickly code is 654321 valid for 5 mins", 6))
    }

    @Test
    fun extractsSpacedSixDigits() {
        assertEquals("123456", extractOtpInput("", "123 456", 6))
    }

    @Test
    fun extractsNewlyPastedCodeAfterExistingDigits() {
        assertEquals("654321", extractOtpInput("12", "12654321", 6))
    }

    @Test
    fun handlesSingleCharacterTypingAndBackspace() {
        assertEquals("123", extractOtpInput("12", "123", 6))
        assertEquals("12", extractOtpInput("123", "12", 6))
        assertEquals("123456", extractOtpInput("123456", "1234567", 6))
    }
}

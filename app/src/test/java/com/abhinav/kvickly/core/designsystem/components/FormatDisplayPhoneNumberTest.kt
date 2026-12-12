package com.abhinav.kvickly.core.designsystem.components

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatDisplayPhoneNumberTest {
    @Test
    fun stripsPlusNinetyOneAndSpacesBeforeClamping() {
        assertEquals("9876543210", formatDisplayPhoneNumber("+91 98765 43210", "+91", 10))
    }

    @Test
    fun stripsLeadingZeroBeforeClamping() {
        assertEquals("9876543210", formatDisplayPhoneNumber("09876543210", "+91", 10))
    }

    @Test
    fun stripsDoubleZeroNinetyOnePrefixBeforeClamping() {
        assertEquals("9876543210", formatDisplayPhoneNumber("0091-98765-43210", "+91", 10))
    }

    @Test
    fun keepsPartialLeadingZeroWhileTyping() {
        assertEquals("0987", formatDisplayPhoneNumber("0987", "+91", 10))
    }
}

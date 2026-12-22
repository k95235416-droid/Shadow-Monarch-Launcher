package com.shadowmonarch.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsernameValidatorTest {
    @Test
    fun accepts_valid_java_username() {
        assertNull(UsernameValidator.validate("SungJinWoo"))
        assertNull(UsernameValidator.validate("Player_123"))
    }

    @Test
    fun rejects_short_and_long_names() {
        assertEquals("Use 3 to 16 characters.", UsernameValidator.validate("Hi"))
        assertEquals("Use 3 to 16 characters.", UsernameValidator.validate("A".repeat(17)))
    }

    @Test
    fun rejects_invalid_characters() {
        assertEquals(
            "Use only letters, numbers, and underscores.",
            UsernameValidator.validate("Shadow-Monarch")
        )
        assertEquals(
            "Use only letters, numbers, and underscores.",
            UsernameValidator.validate("Shadow Monarch")
        )
    }

    @Test
    fun trims_leading_and_trailing_whitespace() {
        assertNull(UsernameValidator.validate("  Player_1  "))
    }
}

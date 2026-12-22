package com.shadowmonarch.launcher.domain

object UsernameValidator {
    private val javaUsername = Regex("^[A-Za-z0-9_]{3,16}$")

    fun validate(username: String): String? {
        val trimmed = username.trim()
        if (trimmed.length !in 3..16) return "Use 3 to 16 characters."
        if (!javaUsername.matches(trimmed)) return "Use only letters, numbers, and underscores."
        return null
    }
}

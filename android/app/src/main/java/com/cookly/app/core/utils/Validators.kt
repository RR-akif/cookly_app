package com.cookly.app.core.utils

object Validators {
    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return if (trimmed.isEmpty() || !emailRegex.matches(trimmed)) {
            "Please enter a valid email address."
        } else {
            null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.length < 8 -> "Password must be at least 8 characters."
            !password.any { it.isDigit() } -> "Use at least 8 characters with a number."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirm: String): String? {
        return if (confirm.isEmpty() || password != confirm) {
            "Passwords do not match."
        } else {
            null
        }
    }

    fun greetingForHour(hour: Int): String {
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}

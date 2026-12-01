package org.dheryl.dheryl3470week12.viewmodels

/** Client-side checks that run BEFORE we call the server. Each returns an error message or null. */
object AuthValidator {

    const val MIN_PASSWORD_LENGTH = 6

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun email(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !emailRegex.matches(email.trim()) -> "Enter a valid email address"
        else -> null
    }

    fun password(password: String): String? = when {
        password.isEmpty() -> "Password is required"
        password.length < MIN_PASSWORD_LENGTH ->
            "Password must be at least $MIN_PASSWORD_LENGTH characters"
        else -> null
    }

    fun confirm(password: String, confirm: String): String? =
        if (password != confirm) "Passwords do not match" else null
}

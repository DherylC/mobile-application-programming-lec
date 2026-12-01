package org.dheryl.dheryl3470week12.viewmodels

/**
 * Everything the auth screens need to draw themselves.
 * The password is NOT part of the state: it is passed as an argument and never saved.
 */
data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null
)

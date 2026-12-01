package org.dheryl.dheryl3470week12.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.dheryl.dheryl3470week12.data.remote.toMessage
import org.dheryl.dheryl3470week12.data.repositories.AuthRepository


class AuthViewModel(
    private val repo: AuthRepository
) : ViewModel() {


    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()


    fun signIn(email: String, password: String) {
        val emailError = AuthValidator.email(email)
        val passwordError = if (password.isEmpty()) "Password is required" else null
        if (emailError != null || passwordError != null) {
            _ui.update {
                it.copy(emailError = emailError, passwordError = passwordError, error = null)
            }
            return
        }
        launchAuth { repo.signIn(email.trim(), password) }
    }


    fun signUp(email: String, password: String, confirm: String) {
        val emailError = AuthValidator.email(email)
        val passwordError = AuthValidator.password(password)
        val confirmError = AuthValidator.confirm(password, confirm)
        if (emailError != null || passwordError != null || confirmError != null) {
            _ui.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError,
                    error = null
                )
            }
            return
        }
        launchAuth {
            val hasSession = repo.signUp(email.trim(), password)
            if (!hasSession) {
                _ui.update {
                    it.copy(info = "Account created. Check your email to confirm it, then sign in.")
                }
            }
        }
    }


    fun signOut() {
        launchAuth { repo.signOut() }
    }


    /** Called when the user edits a field, so an old error does not stay on screen. */
    fun clearMessages() {
        _ui.update {
            it.copy(
                error = null, info = null,
                emailError = null, passwordError = null, confirmError = null
            )
        }
    }


    private fun launchAuth(block: suspend () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null, info = null) }
            try {
                block()
            } catch (e: CancellationException) {
                throw e // never swallow coroutine cancellation
            } catch (e: Exception) {
                // Log only the type: never log tokens, passwords, or full responses
                Log.w("AuthViewModel", "Auth call failed: ${e::class.simpleName}")
                _ui.update { it.copy(error = e.toMessage()) }
            }
            _ui.update { it.copy(loading = false) }
        }
    }
}

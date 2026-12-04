package com.sid.spendani.ui.auth

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.sid.spendani.R
import com.sid.spendani.data.AuthRepository
import com.sid.spendani.data.AuthState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    @StringRes val errorRes: Int? = null,
    @StringRes val infoRes: Int? = null,
)

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    val authState: StateFlow<AuthState> =
        repo.state.stateIn(viewModelScope, SharingStarted.Eagerly, AuthState.Loading)

    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    fun submit(email: String, password: String, createAccount: Boolean) {
        if (!isValidEmail(email)) {
            _ui.value = AuthUiState(errorRes = R.string.auth_err_email)
            return
        }
        if (password.length < 6) {
            _ui.value = AuthUiState(errorRes = R.string.auth_err_password_short)
            return
        }
        launchAuth { if (createAccount) repo.signUp(email, password) else repo.signIn(email, password) }
    }

    fun resetPassword(email: String) {
        if (!isValidEmail(email)) {
            _ui.value = AuthUiState(errorRes = R.string.auth_err_email)
            return
        }
        launchAuth(success = AuthUiState(infoRes = R.string.auth_reset_sent)) { repo.sendPasswordReset(email) }
    }

    fun signOut() = repo.signOut()

    fun clearMessages() {
        _ui.value = AuthUiState(loading = _ui.value.loading)
    }

    private fun launchAuth(success: AuthUiState = AuthUiState(), block: suspend () -> Unit) {
        if (_ui.value.loading) return
        _ui.value = AuthUiState(loading = true)
        viewModelScope.launch {
            try {
                block()
                _ui.value = success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _ui.value = AuthUiState(errorRes = mapAuthError(e))
            }
        }
    }

    private fun isValidEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    @StringRes
    private fun mapAuthError(e: Exception): Int = when (e) {
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> R.string.auth_err_credentials
        is FirebaseAuthUserCollisionException -> R.string.auth_err_exists
        is FirebaseAuthWeakPasswordException -> R.string.auth_err_weak
        is FirebaseNetworkException -> R.string.auth_err_network
        else -> R.string.auth_err_generic
    }
}

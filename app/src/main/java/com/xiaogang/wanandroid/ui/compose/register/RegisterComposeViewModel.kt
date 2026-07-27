package com.xiaogang.wanandroid.ui.compose.register

import com.xiaogang.wanandroid.R
import com.xiaogang.wanandroid.common.bus.Bus
import com.xiaogang.wanandroid.common.bus.USER_LOGIN_STATE_CHANGED
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RegisterUiState(
    val isSending: Boolean = false,
    val confirmPasswordError: Int? = null,
    val passwordError: Int? = null,
    val accountError: Int? = null,
    val confirmPassword: String = "",
    val password: String = "",
    val account: String = "",
)

sealed interface SignupSignal {
    data object RegisterSuccess : SignupSignal
}

class RegisterComposeViewModel : ComposeBaseViewModel() {
    private val repository = RegisterRepository()

    private val _screenState = MutableStateFlow(RegisterUiState())
    val screenState = _screenState.asStateFlow()

    private val _signupSignals = MutableSharedFlow<SignupSignal>()
    val registerEvents = _signupSignals.asSharedFlow()

    fun updateAccountValue(value: String) {
        _screenState.update { it.copy(account = value.take(20), accountError = null) }
    }

    fun updatePasswordValue(value: String) {
        _screenState.update { it.copy(password = value.take(20), passwordError = null, confirmPasswordError = null) }
    }

    fun updateConfirmPasswordValue(value: String) {
        _screenState.update { it.copy(confirmPassword = value.take(20), confirmPasswordError = null) }
    }

    fun sendRequest() {
        val state = _screenState.value
        when {
            state.account.isEmpty() -> {
                _screenState.update { it.copy(accountError = R.string.error_account_empty) }
                return
            }
            state.account.length < 3 -> {
                _screenState.update { it.copy(accountError = R.string.error_account_short) }
                return
            }
            state.password.isEmpty() -> {
                _screenState.update { it.copy(passwordError = R.string.error_password_empty) }
                return
            }
            state.password.length < 6 -> {
                _screenState.update { it.copy(passwordError = R.string.error_password_short) }
                return
            }
            state.confirmPassword.isEmpty() -> {
                _screenState.update { it.copy(confirmPasswordError = R.string.error_confirm_password_empty) }
                return
            }
            state.password != state.confirmPassword -> {
                _screenState.update { it.copy(confirmPasswordError = R.string.error_password_mismatch) }
                return
            }
        }

        _screenState.update { it.copy(isSending = true) }
        launchFlow(
            block = {
                val userInfo = repository.register(state.account, state.password, state.confirmPassword)
                UserInfoStore.setUserInfo(userInfo)
                Bus.post(USER_LOGIN_STATE_CHANGED, true)
                _screenState.update { it.copy(isSending = false) }
                _signupSignals.emit(SignupSignal.RegisterSuccess)
            },
            error = {
                _screenState.update { it.copy(isSending = false) }
            },
        )
    }
}

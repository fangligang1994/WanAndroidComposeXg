package com.xiaogang.wanandroid.ui.compose.login

import com.xiaogang.wanandroid.common.bus.Bus
import com.xiaogang.wanandroid.common.bus.USER_LOGIN_STATE_CHANGED
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val isSending: Boolean = false,
    val passwordError: String? = null,
    val accountError: String? = null,
    val password: String = "",
    val account: String = "",
)

sealed interface AuthSignal {
    data object LoginSuccess : AuthSignal
}

class LoginComposeViewModel : ComposeBaseViewModel() {
    private val loginRepository = LoginRepository()

    private val _screenState = MutableStateFlow(LoginUiState())
    val screenState = _screenState.asStateFlow()

    private val _authSignals = MutableSharedFlow<AuthSignal>()
    val loginEvents = _authSignals.asSharedFlow()

    fun updateAccountValue(value: String) {
        _screenState.update { it.copy(account = value, accountError = null) }
    }

    fun updatePasswordValue(value: String) {
        _screenState.update { it.copy(password = value, passwordError = null) }
    }

    fun sendRequest() {
        val state = _screenState.value
        when {
            state.account.isEmpty() -> {
                _screenState.update { it.copy(accountError = "账号不能为空") }
                return
            }
            state.password.isEmpty() -> {
                _screenState.update { it.copy(passwordError = "密码不能为空") }
                return
            }
        }

        _screenState.update { it.copy(isSending = true) }
        launchFlow(
            block = {
                val userInfo = loginRepository.login(state.account, state.password)
                UserInfoStore.setUserInfo(userInfo)
                Bus.post(USER_LOGIN_STATE_CHANGED, true)
                _screenState.update { it.copy(isSending = false) }
                _authSignals.emit(AuthSignal.LoginSuccess)
            },
            error = {
                _screenState.update { it.copy(isSending = false) }
            },
        )
    }
}

package com.xiaogang.wanandroid.ui.compose.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.JsonEncodingException
import com.xiaogang.wanandroid.R
import com.xiaogang.wanandroid.model.api.ApiException
import com.xiaogang.wanandroid.model.api.RetrofitClient
import com.xiaogang.wanandroid.model.store.UserInfoStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

sealed interface ComposeUiSignal {
    data object LoginInvalid : ComposeUiSignal
    data class ToastResource(val resId: Int) : ComposeUiSignal
    data class Toast(val message: String) : ComposeUiSignal
}

open class ComposeBaseViewModel : ViewModel() {
    private val _signals = MutableSharedFlow<ComposeUiSignal>()
    val events = _signals.asSharedFlow()

    private suspend fun handleError(e: Exception, showError: Boolean) {
        when (e) {
            is ApiException -> {
                when (e.code) {
                    -1001 -> {
                        UserInfoStore.clearUserInfo()
                        RetrofitClient.clearCookie()
                        _signals.emit(ComposeUiSignal.LoginInvalid)
                    }
                    else -> if (showError) _signals.emit(ComposeUiSignal.Toast(e.message))
                }
            }
            is ConnectException,
            is SocketTimeoutException,
            is UnknownHostException,
            is HttpException,
            is SSLHandshakeException -> if (showError) {
                _signals.emit(ComposeUiSignal.ToastResource(R.string.error_network_request))
            }
            is JsonDataException,
            is JsonEncodingException -> if (showError) {
                _signals.emit(ComposeUiSignal.ToastResource(R.string.error_data_parse))
            }
            else -> if (showError) {
                _signals.emit(ComposeUiSignal.Toast(e.message.orEmpty()))
            }
        }
    }

    protected fun launchFlow(
        block: suspend CoroutineScope.() -> Unit,
        error: (suspend (Exception) -> Unit)? = null,
        showError: Boolean = true,
    ): Job {
        return viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                handleError(e, showError)
                error?.invoke(e)
            }
        }
    }

    protected suspend fun sendToast(message: String) {
        _signals.emit(ComposeUiSignal.Toast(message))
    }

    protected suspend fun sendToast(messageRes: Int) {
        _signals.emit(ComposeUiSignal.ToastResource(messageRes))
    }
}

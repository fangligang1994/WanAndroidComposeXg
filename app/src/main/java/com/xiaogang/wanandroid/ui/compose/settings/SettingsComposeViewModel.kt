package com.xiaogang.wanandroid.ui.compose.settings

import android.content.Context
import com.xiaogang.wanandroid.common.bus.Bus
import com.xiaogang.wanandroid.common.bus.USER_LOGIN_STATE_CHANGED
import com.xiaogang.wanandroid.model.api.RetrofitClient
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.model.store.isLogin
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel
import com.xiaogang.wanandroid.util.clearCache
import com.xiaogang.wanandroid.util.fetchCacheSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val isLogin: Boolean = false,
    val cacheSize: String = "",
)

class SettingsComposeViewModel : ComposeBaseViewModel() {
    private val _screenState = MutableStateFlow(SettingsUiState())
    val screenState = _screenState.asStateFlow()

    fun reloadData(context: Context) {
        _screenState.update {
            SettingsUiState(
                cacheSize = fetchCacheSize(context),
                isLogin = isLogin(),
            )
        }
    }

    fun clearCacheAndRefresh(context: Context) {
        clearCache(context)
        _screenState.update { it.copy(cacheSize = fetchCacheSize(context)) }
    }

    fun logout() {
        UserInfoStore.clearUserInfo()
        RetrofitClient.clearCookie()
        Bus.post(USER_LOGIN_STATE_CHANGED, false)
        _screenState.update { it.copy(isLogin = false) }
    }
}

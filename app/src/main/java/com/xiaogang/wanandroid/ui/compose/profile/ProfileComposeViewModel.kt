package com.xiaogang.wanandroid.ui.compose.profile

import com.xiaogang.wanandroid.model.bean.UserInfo
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.model.store.isLogin
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val userInfo: UserInfo? = null,
    val isLogin: Boolean = false,
)

class ProfileComposeViewModel : ComposeBaseViewModel() {
    private val _screenState = MutableStateFlow(ProfileUiState())
    val screenState: StateFlow<ProfileUiState> = _screenState.asStateFlow()

    init {
        reloadLoginState()
    }

    fun reloadLoginState() {
        _screenState.update {
            ProfileUiState(
                isLogin = isLogin(),
                userInfo = UserInfoStore.fetchUserInfo(),
            )
        }
    }
}

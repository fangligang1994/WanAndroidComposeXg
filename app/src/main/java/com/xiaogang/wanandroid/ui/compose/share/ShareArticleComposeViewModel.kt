package com.xiaogang.wanandroid.ui.compose.share

import com.xiaogang.wanandroid.R
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ShareArticleUiState(
    val isSending: Boolean = false,
    val sharePeople: String = "",
)

sealed interface ShareSignal {
    data class Toast(val resId: Int) : ShareSignal
}

class ShareArticleComposeViewModel : ComposeBaseViewModel() {
    private val repository = ShareRepository()

    private val _screenState = MutableStateFlow(ShareArticleUiState())
    val screenState = _screenState.asStateFlow()

    private val _shareSignals = MutableSharedFlow<ShareSignal>()
    val shareEvents = _shareSignals.asSharedFlow()

    init {
        val userInfo = UserInfoStore.fetchUserInfo()
        val sharePeople = when {
            userInfo == null -> ""
            userInfo.nickname.isNotEmpty() -> userInfo.nickname
            else -> userInfo.username
        }
        _screenState.update { it.copy(sharePeople = sharePeople) }
    }

    fun shareArticle(title: String, link: String) {
        launchFlow(
            block = {
                _screenState.update { it.copy(isSending = true) }
                repository.shareArticle(title, link)
                _screenState.update { it.copy(isSending = false) }
                _shareSignals.emit(ShareSignal.Toast(R.string.toast_share_success))
            },
            error = {
                _screenState.update { it.copy(isSending = false) }
            },
        )
    }
}

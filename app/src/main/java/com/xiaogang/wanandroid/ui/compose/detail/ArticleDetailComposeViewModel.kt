package com.xiaogang.wanandroid.ui.compose.detail

import com.xiaogang.wanandroid.model.room.RoomHelper
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel
import com.xiaogang.wanandroid.ui.compose.navigation.AppRoute
import com.xiaogang.wanandroid.ui.compose.navigation.toArticle

class ArticleDetailComposeViewModel : ComposeBaseViewModel() {
    fun saveReadHistory(route: AppRoute.ArticleDetail) {
        if (route.id <= 0L || route.link.isBlank()) return
        launchFlow(
            block = { RoomHelper.addReadHistory(route.toArticle()) },
            showError = false,
        )
    }
}

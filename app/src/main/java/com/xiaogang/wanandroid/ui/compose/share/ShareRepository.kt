package com.xiaogang.wanandroid.ui.compose.share

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class ShareRepository {
    suspend fun shareArticle(title: String, link: String) =
        RetrofitClient.apiService.shareArticle(title, link).apiData()
}
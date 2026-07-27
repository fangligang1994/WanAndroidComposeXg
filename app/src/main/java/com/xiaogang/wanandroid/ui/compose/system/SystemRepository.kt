package com.xiaogang.wanandroid.ui.compose.system

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class SystemRepository {
    suspend fun fetchArticleCategories() = RetrofitClient.apiService.fetchArticleCategories().apiData()
}
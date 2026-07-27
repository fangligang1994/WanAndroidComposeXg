package com.xiaogang.wanandroid.ui.compose.home

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class WechatRepository {
    suspend fun fetchWechatArticleList(page: Int, id: Int) =
        RetrofitClient.apiService.fetchWechatArticleList(page, id).apiData()
    suspend fun fetchWechatCategories() = RetrofitClient.apiService.fetchWechatCategories().apiData()
}

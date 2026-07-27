package com.xiaogang.wanandroid.ui.compose.system

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class SystemPagerRepository {

    suspend fun fetchArticleListByCid(page: Int, cid: Int) =
        RetrofitClient.apiService.fetchArticleListByCid(page, cid).apiData()
}
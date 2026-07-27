package com.xiaogang.wanandroid.ui.compose.home

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class ProjectRepository {
    suspend fun fetchProjectListByCid(page: Int, cid: Int) =
        RetrofitClient.apiService.fetchProjectListByCid(page, cid).apiData()
    suspend fun fetchProjectCategories() = RetrofitClient.apiService.fetchProjectCategories().apiData()
}

package com.xiaogang.wanandroid.ui.compose.login

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class LoginRepository {
    suspend fun login(username: String, password: String) =
        RetrofitClient.apiService.login(username, password).apiData()
}
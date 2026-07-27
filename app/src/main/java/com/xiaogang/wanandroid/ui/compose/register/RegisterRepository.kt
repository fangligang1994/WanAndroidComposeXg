package com.xiaogang.wanandroid.ui.compose.register

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class RegisterRepository {
    suspend fun register(username: String, password: String, repassword: String) =
        RetrofitClient.apiService.register(username, password, repassword).apiData()
}
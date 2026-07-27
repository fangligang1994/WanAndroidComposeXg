package com.xiaogang.wanandroid.model.store

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 是否登录，有cookie/token，且用户信息存在
 */
fun isLogin() = UserInfoStore.fetchUserInfo() != null && RetrofitClient.hasCookie()

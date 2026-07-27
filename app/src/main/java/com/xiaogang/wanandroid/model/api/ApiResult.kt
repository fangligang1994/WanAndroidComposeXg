package com.xiaogang.wanandroid.model.api

import androidx.annotation.Keep

/**
 *
 * 
 */
@Keep
data class ApiResult<T>(
    private val data: T?,
    val errorMsg: String,
    val errorCode: Int,
) {
    fun apiData(): T {
        if (errorCode == 0 && data != null) {
            return data
        } else {
            throw ApiException(errorCode, errorMsg)
        }
    }
}

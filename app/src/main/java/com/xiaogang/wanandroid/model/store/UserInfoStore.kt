package com.xiaogang.wanandroid.model.store

import com.xiaogang.wanandroid.App
import com.xiaogang.wanandroid.common.core.MoshiHelper
import com.xiaogang.wanandroid.common.core.clearSpValue
import com.xiaogang.wanandroid.common.core.getSpValue
import com.xiaogang.wanandroid.common.core.putSpValue
import com.xiaogang.wanandroid.model.bean.UserInfo

/**
 * 
 * 用户信息存储
 */
object UserInfoStore {

    private const val SP_USER_INFO = "sp_user_info"
    private const val KEY_USER_INFO = "userInfo"

    /**
     * 获取本地sp存储的用户信息
     */
    fun fetchUserInfo(): UserInfo? {
        val userInfoStr = getSpValue(SP_USER_INFO, App.instance, KEY_USER_INFO, "")
        return if (userInfoStr.isNotEmpty()) {
            MoshiHelper.fromJson<UserInfo>(userInfoStr)
        } else {
            null
        }
    }

    /**
     * 设置用户信息、保存本地sp
     */
    fun setUserInfo(userInfo: UserInfo) =
        putSpValue(SP_USER_INFO, App.instance, KEY_USER_INFO, MoshiHelper.toJson(userInfo))

    /**
     * 清除用户信息
     */
    fun clearUserInfo() {
        clearSpValue(SP_USER_INFO, App.instance)
    }

    fun removeCollectId(collectId: Long) {
        fetchUserInfo()?.let {
            if (collectId in it.collectIds) {
                it.collectIds.remove(collectId)
                setUserInfo(it)
            }
        }
    }

    fun addCollectId(collectId: Long) {
        fetchUserInfo()?.let {
            if (collectId !in it.collectIds) {
                it.collectIds.add(collectId)
                setUserInfo(it)
            }
        }
    }
}
package com.xiaogang.wanandroid.model.bean

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

/**
 * 
 */
@Keep
@Parcelize
data class Category(
    val children: MutableList<Category>,
    val visible: Int,
    val userControlSetTop: Boolean,
    val parentChapterId: Int,
    val order: Int,
    val name: String,
    val id: Int,
    val courseId: Int,
) : Parcelable

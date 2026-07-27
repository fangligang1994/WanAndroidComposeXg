package com.xiaogang.wanandroid.model.bean

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.room.Entity
import kotlinx.parcelize.Parcelize

/**
 * 
 */
@Keep
@Parcelize
@Entity(primaryKeys = ["articleId", "name", "url"])
data class Tag(
    var url: String = "",
    var name: String = "",
    var articleId: Long = 0,
) : Parcelable

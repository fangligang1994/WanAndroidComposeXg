package com.xiaogang.wanandroid.model.bean

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * 
 */
@Keep
@Parcelize
@Entity
data class Article(
    // 历史记录sqlite数据库专用字段，阅读时间
    var readTime: Long = 0L,
    var top: Boolean = false,
    var zan: Int = 0,
    var visible: Int = 0,
    var userId: Int = 0,
    var type: Int = 0,
    var title: String? = "",
    @Ignore
    var tags: MutableList<Tag> = mutableListOf(),
    var superChapterName: String? = "",
    var superChapterId: Int = 0,
    var shareUser: String? = "",
    var shareDate: Long? = 0,
    var selfVisible: Int = 0,
    var publishTime: Long = 0,
    var projectLink: String? = "",
    var prefix: String? = "",
    var originId: Long = 0,
    var origin: String? = "",
    var niceShareDate: String? = "",
    var niceDate: String? = "",
    var link: String? = "",
    @PrimaryKey
    var id: Long = 0,
    var fresh: Boolean = false,
    var envelopePic: String? = "",
    var desc: String? = "",
    var courseId: Int = 0,
    var collect: Boolean = false,
    var chapterName: String? = "",
    var chapterId: Int = 0,
    var author: String? = "",
    var audit: Int = 0,
    var apkLink: String? = "",
) : Parcelable

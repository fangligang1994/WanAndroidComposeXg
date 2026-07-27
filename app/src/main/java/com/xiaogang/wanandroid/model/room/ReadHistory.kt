package com.xiaogang.wanandroid.model.room

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Relation
import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.model.bean.Tag

/**
 * 
 */
@Entity
data class ReadHistory(
    @Relation(
        parentColumn = "id",
        entityColumn = "articleId",
    )
    var tags: MutableList<Tag>,
    @Embedded
    var article: Article,
)
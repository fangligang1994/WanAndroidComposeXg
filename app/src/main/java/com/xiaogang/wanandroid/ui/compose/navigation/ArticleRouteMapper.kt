package com.xiaogang.wanandroid.ui.compose.navigation

import com.xiaogang.wanandroid.common.core.MoshiHelper
import com.xiaogang.wanandroid.model.bean.Article

fun Article.toArticleDetailRoute() = AppRoute.ArticleDetail(
    id = id,
    title = title.orEmpty(),
    link = link.orEmpty(),
    articleJson = MoshiHelper.toJson(this),
)

fun AppRoute.ArticleDetail.toArticle(): Article {
    return MoshiHelper.fromJson<Article>(articleJson) ?: Article(
        id = id,
        title = title,
        link = link,
    )
}

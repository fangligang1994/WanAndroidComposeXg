package com.xiaogang.wanandroid.ui.compose.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute : NavKey {
    @Serializable
    data class ArticleDetail(
        val articleJson: String = "",
        val link: String,
        val title: String,
        val id: Long,
    ) : AppRoute

    @Serializable
    data class Search(
        val initialKeywords: String = "",
    ) : AppRoute

    @Serializable
    data object History : AppRoute

    @Serializable
    data object Collection : AppRoute

    @Serializable
    data object SharedArticles : AppRoute

    @Serializable
    data object PointsRank : AppRoute

    @Serializable
    data object ShareArticle : AppRoute

    @Serializable
    data object Settings : AppRoute

    @Serializable
    data object Register : AppRoute

    @Serializable
    data object Login : AppRoute

    @Serializable
    data object Profile : AppRoute

    @Serializable
    data object Navigation : AppRoute

    @Serializable
    data object Discovery : AppRoute

    @Serializable
    data object System : AppRoute

    @Serializable
    data object Home : AppRoute
}

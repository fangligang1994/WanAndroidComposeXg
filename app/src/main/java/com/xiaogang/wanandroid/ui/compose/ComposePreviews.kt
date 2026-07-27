package com.xiaogang.wanandroid.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.ui.compose.home.PopularContent
import com.xiaogang.wanandroid.ui.compose.home.PopularUiState
import com.xiaogang.wanandroid.ui.compose.login.LoginContent
import com.xiaogang.wanandroid.ui.compose.login.LoginUiState
import com.xiaogang.wanandroid.ui.compose.theme.AppColors
import com.xiaogang.wanandroid.ui.compose.theme.ProvideAppTheme

@Preview(showBackground = true)
@Composable
private fun PopularContentPreview() {
    ProvideAppTheme {
        PopularContent(
            state = PopularUiState(
                articles = listOf(
                    Article(
                        id = 1L,
                        author = "xuexuexue",
                        superChapterName = "项目基础功能",
                        chapterName = "完整项目",
                        title = "随心音乐，让心跟着跳动起来",
                        desc = "一款或许可以激励你写代码的 IntelliJ IDEA 插件。",
                        niceDate = "2019-10-20",
                        top = true,
                    )
                )
            ),
            onReload = {},
            onLoadMore = {},
            onArticleClick = {},
            handleCollectAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentPreview() {
    ProvideAppTheme {
        LoginContent(
            state = LoginUiState(),
            onBack = {},
            updateAccountValue = {},
            updatePasswordValue = {},
            onSubmit = {},
            onRegister = {},
        )
    }
}

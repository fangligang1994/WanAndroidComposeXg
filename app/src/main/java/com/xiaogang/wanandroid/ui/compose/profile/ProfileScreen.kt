package com.xiaogang.wanandroid.ui.compose.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaogang.wanandroid.R
import com.xiaogang.wanandroid.common.bus.Bus
import com.xiaogang.wanandroid.common.bus.USER_LOGIN_STATE_CHANGED
import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.model.store.isLogin
import com.xiaogang.wanandroid.ui.compose.navigation.Navigator
import com.xiaogang.wanandroid.ui.compose.navigation.AppRoute
import com.xiaogang.wanandroid.ui.compose.navigation.toArticleDetailRoute
import com.xiaogang.wanandroid.ui.compose.theme.AppColors

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onLoginRequired: () -> Unit,
    onOpenArticle: (Article) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPointsRank: () -> Unit,
    onOpenSharedArticles: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.colors.backgroundSecondary),
    ) {
        ProfileToolbar()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 64.dp),
        ) {
            ProfileHeader(
                state = state,
                onClick = { requireLogin(onLoginRequired) { } },
                modifier = Modifier.padding(top = 8.dp),
            )
            ProfileSection(modifier = Modifier.padding(top = 8.dp)) {
                ProfileMenuItem(
                    iconRes = R.drawable.ic_bar_chart,
                    title = stringResource(R.string.menu_points_rank),
                    onClick = onOpenPointsRank,
                )
            }
            ProfileSection(modifier = Modifier.padding(top = 8.dp)) {
                ProfileMenuItem(
                    iconRes = R.drawable.ic_plus_ring,
                    title = stringResource(R.string.menu_shares),
                    onClick = { requireLogin(onLoginRequired, onOpenSharedArticles) },
                )
                MenuDivider()
                ProfileMenuItem(
                    iconRes = R.drawable.ic_star_line,
                    title = stringResource(R.string.menu_favorites),
                    onClick = { requireLogin(onLoginRequired, onOpenCollection) },
                )
                MenuDivider()
                ProfileMenuItem(
                    iconRes = R.drawable.ic_time_back,
                    title = stringResource(R.string.menu_history),
                    onClick = onOpenHistory,
                )
            }
            ProfileSection(modifier = Modifier.padding(top = 8.dp)) {
                val aboutAuthor = stringResource(R.string.menu_about_me)
                ProfileMenuItem(
                    iconRes = R.drawable.ic_info_circle,
                    title = aboutAuthor,
                    onClick = {
                        onOpenArticle(
                            Article(
                                title = aboutAuthor,
                                link = "https://github.com/fangligang1994",
                            ),
                        )
                    },
                )
                MenuDivider()
                ProfileMenuItem(
                    iconRes = R.drawable.ic_gear,
                    title = stringResource(R.string.menu_settings),
                    onClick = onOpenSettings,
                )
            }
        }
    }
}

@Composable
private fun ProfileToolbar(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(AppColors.colors.backgroundPrimary),
    ) {
        Text(
            text = stringResource(R.string.mine),
            color = AppColors.colors.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Center),
        )
        ToolbarBottomShadow(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ProfileHeader(
    state: ProfileUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(1.dp)
            .background(AppColors.colors.backgroundPrimary)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_portrait),
            contentDescription = null,
            tint = AppColors.colors.textThird,
            modifier = Modifier.size(48.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp),
        ) {
            if (state.isLogin && state.userInfo != null) {
                Text(
                    text = state.userInfo.nickname,
                    color = AppColors.colors.textPrimary,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ID: ${state.userInfo.id}",
                    color = AppColors.colors.textSecondary,
                    fontSize = 12.sp,
                )
            } else {
                Text(
                    text = stringResource(R.string.action_login_register),
                    color = AppColors.colors.textPrimary,
                    fontSize = 16.sp,
                )
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_arrow_next),
            contentDescription = null,
            tint = AppColors.colors.textThird,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun ProfileSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(1.dp)
            .background(AppColors.colors.backgroundPrimary),
        content = content,
    )
}

@Composable
private fun ProfileMenuItem(
    iconRes: Int,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = AppColors.colors.textPrimary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = title,
            color = AppColors.colors.textPrimary,
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Composable
private fun MenuDivider(
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(AppColors.colors.backgroundSecondary),
    )
}

@Composable
private fun ToolbarBottomShadow(
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.05f),
                    Color.Transparent,
                ),
            ),
        )
    }
}

private fun requireLogin(
    onLoginRequired: () -> Unit,
    block: () -> Unit,
) {
    if (isLogin()) block() else onLoginRequired()
}

private fun Navigator.openArticle(article: Article) {
    navigate(article.toArticleDetailRoute())
}

@Composable
fun ProfileScreen(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    viewModel: ProfileComposeViewModel = viewModel(),
) {
    val state by viewModel.screenState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.reloadLoginState()
            }
        }
        val loginObserver = Observer<Boolean> {
            viewModel.reloadLoginState()
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        Bus.observe(USER_LOGIN_STATE_CHANGED, lifecycleOwner, loginObserver)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
        }
    }

    ProfileContent(
        state = state,
        onLoginRequired = { navigator.navigate(AppRoute.Login) },
        onOpenArticle = { article -> navigator.openArticle(article) },
        onOpenSettings = { navigator.navigate(AppRoute.Settings) },
        onOpenPointsRank = { navigator.navigate(AppRoute.PointsRank) },
        onOpenSharedArticles = { navigator.navigate(AppRoute.SharedArticles) },
        onOpenCollection = { navigator.navigate(AppRoute.Collection) },
        onOpenHistory = { navigator.navigate(AppRoute.History) },
        modifier = modifier,
    )
}

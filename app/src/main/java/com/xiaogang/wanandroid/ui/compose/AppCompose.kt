package com.xiaogang.wanandroid.ui.compose

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import com.xiaogang.wanandroid.R
import com.xiaogang.wanandroid.ui.compose.detail.ArticleDetailScreen
import com.xiaogang.wanandroid.ui.compose.discovery.DiscoveryScreen
import com.xiaogang.wanandroid.ui.compose.home.HomeChromeState
import com.xiaogang.wanandroid.ui.compose.home.HomeScreen
import com.xiaogang.wanandroid.ui.compose.login.LoginScreen
import com.xiaogang.wanandroid.ui.compose.navigation.NavigationState
import com.xiaogang.wanandroid.ui.compose.navigation.Navigator
import com.xiaogang.wanandroid.ui.compose.navigation.AppRoute
import com.xiaogang.wanandroid.ui.compose.navigationpage.NavigationScreen
import com.xiaogang.wanandroid.ui.compose.points.PointsRankScreen
import com.xiaogang.wanandroid.ui.compose.personal.CollectionScreen
import com.xiaogang.wanandroid.ui.compose.personal.HistoryScreen
import com.xiaogang.wanandroid.ui.compose.personal.SharedArticlesScreen
import com.xiaogang.wanandroid.ui.compose.profile.ProfileScreen
import com.xiaogang.wanandroid.ui.compose.register.RegisterScreen
import com.xiaogang.wanandroid.ui.compose.search.SearchScreen
import com.xiaogang.wanandroid.ui.compose.share.ShareArticleScreen
import com.xiaogang.wanandroid.ui.compose.settings.SettingsScreen
import com.xiaogang.wanandroid.ui.compose.systembars.ComposeSystemBarsEffect
import com.xiaogang.wanandroid.ui.compose.system.SystemScreen
import com.xiaogang.wanandroid.ui.compose.theme.AppColors
import com.xiaogang.wanandroid.ui.compose.theme.ProvideAppTheme

private val TopLevelRoutes = listOf(
    TopLevelItem(route = AppRoute.Home, labelRes = R.string.home, iconRes = R.drawable.ic_house),
    TopLevelItem(route = AppRoute.System, labelRes = R.string.system, iconRes = R.drawable.ic_sliders),
    TopLevelItem(route = AppRoute.Discovery, labelRes = R.string.discovery, iconRes = R.drawable.ic_stack),
    TopLevelItem(route = AppRoute.Navigation, labelRes = R.string.navigation, iconRes = R.drawable.ic_compass),
    TopLevelItem(route = AppRoute.Profile, labelRes = R.string.mine, iconRes = R.drawable.ic_user),
)

private data class TopLevelItem(
    val iconRes: Int,
    val labelRes: Int,
    val route: AppRoute,
)

private const val TopLevelRouteMetadataKey = "topLevelRoute"
private val TopLevelRouteMetadata = mapOf(TopLevelRouteMetadataKey to true)

@Composable
fun AppCompose(
    modifier: Modifier = Modifier,
    onExit: () -> Unit = {},
) {
    ProvideAppTheme(darkTheme = false) {
        ComposeSystemBarsEffect(darkTheme = false)
        var navigationVersion by remember { mutableIntStateOf(0) }
        var homeReselectVersion by remember { mutableIntStateOf(0) }
        var navigationReselectVersion by remember { mutableIntStateOf(0) }
        val homeChromeState = remember { HomeChromeState() }
        val systemChromeState = remember { HomeChromeState() }
        val discoveryChromeState = remember { HomeChromeState() }
        val navigationChromeState = remember { HomeChromeState() }
        val navigationState = remember {
            NavigationState(
                startRoute = AppRoute.Home,
                topLevelRoutes = TopLevelRoutes.map { it.route }.toSet(),
            )
        }
        val navigator = remember(navigationState) {
            Navigator(navigationState) { navigationVersion++ }
        }
        val backStack = remember(navigationVersion) { navigator.backStack }
        val currentRoute = backStack.lastOrNull()
        val isTopLevelRoute = TopLevelRoutes.any { it.route == currentRoute }
        val showBottomBar = isTopLevelRoute && when (currentRoute) {
            AppRoute.Home -> homeChromeState.bottomBarVisible
            AppRoute.System -> systemChromeState.bottomBarVisible
            AppRoute.Discovery -> discoveryChromeState.bottomBarVisible
            AppRoute.Navigation -> navigationChromeState.bottomBarVisible
            else -> true
        }

        BackHandler {
            if (!navigator.goBack()) onExit()
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(AppColors.colors.backgroundSecondary),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding(),
            ) {
                NavDisplay(
                    backStack = backStack,
                    onBack = { navigator.goBack() },
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = entryProvider {
                        entry<AppRoute.Home>(metadata = TopLevelRouteMetadata) {
                            HomeScreen(
                                navigator = navigator,
                                chromeState = homeChromeState,
                                reselectVersion = homeReselectVersion,
                            )
                        }
                        entry<AppRoute.System>(metadata = TopLevelRouteMetadata) {
                            SystemScreen(
                                navigator = navigator,
                                chromeState = systemChromeState,
                            )
                        }
                        entry<AppRoute.Discovery>(metadata = TopLevelRouteMetadata) {
                            DiscoveryScreen(
                                navigator = navigator,
                                chromeState = discoveryChromeState,
                            )
                        }
                        entry<AppRoute.Navigation>(metadata = TopLevelRouteMetadata) {
                            NavigationScreen(
                                navigator = navigator,
                                chromeState = navigationChromeState,
                                reselectVersion = navigationReselectVersion,
                            )
                        }
                        entry<AppRoute.Profile>(metadata = TopLevelRouteMetadata) {
                            ProfileScreen(navigator = navigator)
                        }
                        entry<AppRoute.Login> {
                            LoginScreen(navigator = navigator)
                        }
                        entry<AppRoute.Register> {
                            RegisterScreen(navigator = navigator)
                        }
                        entry<AppRoute.Settings> {
                            SettingsScreen(navigator = navigator)
                        }

                        entry<AppRoute.ShareArticle> {
                            ShareArticleScreen(navigator = navigator)
                        }
                        entry<AppRoute.PointsRank> {
                            PointsRankScreen(navigator = navigator)
                        }
                        entry<AppRoute.SharedArticles> {
                            SharedArticlesScreen(navigator = navigator)
                        }
                        entry<AppRoute.Collection> {
                            CollectionScreen(navigator = navigator)
                        }
                        entry<AppRoute.History> {
                            HistoryScreen(navigator = navigator)
                        }
                        entry<AppRoute.Search> { route ->
                            SearchScreen(
                                navigator = navigator,
                                initialKeywords = route.initialKeywords,
                            )
                        }
                        entry<AppRoute.ArticleDetail> { route ->
                            ArticleDetailScreen(route = route, navigator = navigator)
                        }
                    },
                    transitionSpec = {
                        if (isTopLevelRouteTransition()) {
                            topLevelRouteTransform()
                        } else {
                            forwardRouteTransform()
                        }
                    },
                    popTransitionSpec = {
                        if (isTopLevelRouteTransition()) {
                            topLevelRouteTransform()
                        } else {
                            popRouteTransform()
                        }
                    },
                    predictivePopTransitionSpec = {
                        if (isTopLevelRouteTransition()) {
                            topLevelRouteTransform()
                        } else {
                            popRouteTransform()
                        }
                    },
                )

                AppBottomNavigation(
                    visible = showBottomBar,
                    currentRoute = navigator.currentTopLevelRoute,
                    onItemClick = { route ->
                        if (route == navigator.currentTopLevelRoute) {
                            if (route == AppRoute.Home) homeReselectVersion++
                            if (route == AppRoute.Navigation) navigationReselectVersion++
                        } else {
                            navigator.switchTopLevel(route)
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            StatusBarTitlePlaceholder(
                modifier = Modifier.align(Alignment.TopCenter),
            )
            NavigationBarTabPlaceholder(
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun StatusBarTitlePlaceholder(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(AppColors.colors.backgroundPrimary),
    )
}

@Composable
private fun NavigationBarTabPlaceholder(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsBottomHeight(WindowInsets.navigationBars)
            .background(AppColors.colors.backgroundPrimary),
    )
}

private fun androidx.compose.animation.AnimatedContentTransitionScope<Scene<AppRoute>>.isTopLevelRouteTransition(): Boolean {
    return initialState.isTopLevelRouteScene() && targetState.isTopLevelRouteScene()
}

private fun Scene<AppRoute>.isTopLevelRouteScene(): Boolean {
    return metadata[TopLevelRouteMetadataKey] == true
}

private fun topLevelRouteTransform(): ContentTransform {
    return fadeIn(
        animationSpec = tween(140, easing = FastOutSlowInEasing),
    ) togetherWith fadeOut(
        animationSpec = tween(100, easing = FastOutLinearInEasing),
    )
}

private fun forwardRouteTransform(): ContentTransform {
    return slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(280, easing = LinearOutSlowInEasing),
    ) togetherWith slideOutHorizontally(
        targetOffsetX = { -it / 4 },
        animationSpec = tween(220, easing = FastOutLinearInEasing),
    )
}

private fun popRouteTransform(): ContentTransform {
    return slideInHorizontally(
        initialOffsetX = { -it / 4 },
        animationSpec = tween(280, easing = LinearOutSlowInEasing),
    ) togetherWith slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(240, easing = FastOutLinearInEasing),
    )
}

@Composable
private fun AppBottomNavigation(
    visible: Boolean,
    currentRoute: AppRoute?,
    onItemClick: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barHeight = 56.dp
    val shadowHeight = 4.dp
    val offsetY by animateDpAsState(
        targetValue = if (visible) 0.dp else barHeight + shadowHeight,
        animationSpec = tween(
            durationMillis = if (visible) 225 else 175,
            easing = FastOutSlowInEasing,
        ),
        label = "LegacyBottomNavigationOffset",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight + shadowHeight)
            .clipToBounds(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = offsetY)
                .height(barHeight + shadowHeight),
        ) {
            MainTabTopShadow()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .background(AppColors.colors.backgroundPrimary),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopLevelRoutes.forEach { item ->
                    val selected = currentRoute == item.route
                    val contentColor = if (selected) AppColors.colors.textPrimary else AppColors.colors.textThird
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onItemClick(item.route) },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            painter = painterResource(item.iconRes),
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(24.dp),
                        )
                        Box(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(item.labelRes),
                            color = contentColor,
                            fontSize = 12.sp,
                            lineHeight = 12.sp,
                        )
                        Box(modifier = Modifier.height(1.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabTopShadow(
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp),
    ) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.02f),
                    Color.Black.copy(alpha = 0.05f),
                ),
            ),
        )
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.colors.backgroundSecondary),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$title Compose 迁移中",
            color = AppColors.colors.textSecondary,
            fontSize = 14.sp,
        )
    }
}

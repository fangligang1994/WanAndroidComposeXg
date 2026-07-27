package com.xiaogang.wanandroid.ui.compose.personal

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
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
import com.xiaogang.wanandroid.common.bus.USER_COLLECT_UPDATED
import com.xiaogang.wanandroid.common.bus.USER_LOGIN_STATE_CHANGED
import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.ui.compose.components.ArticleCard
import com.xiaogang.wanandroid.ui.compose.components.ReloadContent
import com.xiaogang.wanandroid.ui.compose.components.ToolbarBottomShadow
import com.xiaogang.wanandroid.ui.compose.home.HomeLoadMoreStatus
import com.xiaogang.wanandroid.ui.compose.navigation.Navigator
import com.xiaogang.wanandroid.ui.compose.navigation.AppRoute
import com.xiaogang.wanandroid.ui.compose.navigation.toArticleDetailRoute
import com.xiaogang.wanandroid.ui.compose.theme.AppColors

@Composable
private fun PersonalArticleRoute(
    title: String,
    navigator: Navigator,
    viewModel: BasePersonalArticleViewModel,
    modifier: Modifier = Modifier,
    showAdd: Boolean = false,
    onAddClick: () -> Unit = {},
    pullRefreshEnabled: Boolean = true,
    deleteMessage: String? = null,
    observeCollectionUpdates: Boolean = false,
) {
    val state by viewModel.screenState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var pendingDeleteArticle by remember { mutableStateOf<Article?>(null) }

    LaunchedEffect(viewModel, navigator) {
        viewModel.personalSignals.collect { event ->
            when (event) {
                PersonalSignal.OpenLoginForCollect -> navigator.navigate(AppRoute.Login)
            }
        }
    }

    DisposableEffect(lifecycleOwner, viewModel, observeCollectionUpdates) {
        val loginObserver = Observer<Boolean> {
            viewModel.updateListCollectState()
        }
        val collectObserver = Observer<Pair<Long, Boolean>> {
            if (observeCollectionUpdates && viewModel is CollectionComposeViewModel) {
                viewModel.updateCollectState(it.first, it.second)
            } else {
                viewModel.updateItemCollectState(it)
            }
        }
        Bus.observe(USER_LOGIN_STATE_CHANGED, lifecycleOwner, loginObserver)
        Bus.observe(USER_COLLECT_UPDATED, lifecycleOwner, collectObserver)
        onDispose { }
    }

    PersonalArticleContent(
        title = title,
        state = state,
        onBackClick = { navigator.goBack() },
        onAddClick = onAddClick,
        showAdd = showAdd,
        onReload = viewModel::reloadData,
        onLoadMore = viewModel::fetchMore,
        onArticleClick = { navigator.openArticle(it) },
        handleCollectAction = viewModel::handleCollectAction,
        onArticleLongClick = if (deleteMessage == null) {
            null
        } else {
            { article -> pendingDeleteArticle = article }
        },
        pullRefreshEnabled = pullRefreshEnabled,
        modifier = modifier,
    )

    val deleteArticle = pendingDeleteArticle
    if (deleteArticle != null && deleteMessage != null) {
        ConfirmDeleteDialog(
            message = deleteMessage,
            onConfirm = {
                viewModel.deleteArticle(deleteArticle)
                pendingDeleteArticle = null
            },
            onDismiss = { pendingDeleteArticle = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun PersonalArticleContent(
    title: String,
    state: PersonalArticleUiState,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    showAdd: Boolean,
    onReload: () -> Unit,
    onLoadMore: () -> Unit,
    onArticleClick: (Article) -> Unit,
    handleCollectAction: (Article) -> Unit,
    onArticleLongClick: ((Article) -> Unit)?,
    pullRefreshEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.colors.backgroundSecondary),
    ) {
        PersonalToolbar(
            title = title,
            onBackClick = onBackClick,
            showAdd = showAdd,
            onAddClick = onAddClick,
        )
        when {
            state.showReload -> ReloadContent(onReload = onReload, modifier = Modifier.weight(1f))
            state.showEmpty -> EmptyPersonalContent(modifier = Modifier.weight(1f))
            else -> {
                val shouldLoadMore by remember(state.articles.size, state.loadMoreStatus) {
                    derivedStateOf {
                        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                        state.loadMoreStatus == HomeLoadMoreStatus.Complete &&
                            lastVisible != null &&
                            lastVisible >= state.articles.lastIndex - 2
                    }
                }
                LaunchedEffect(shouldLoadMore) {
                    if (shouldLoadMore) onLoadMore()
                }

                val refreshState = rememberPullToRefreshState()
                PullToRefreshBox(
                    isRefreshing = pullRefreshEnabled && state.isRefreshing,
                    onRefresh = { if (pullRefreshEnabled) onReload() },
                    state = refreshState,
                    indicator = {
                        if (pullRefreshEnabled) {
                            PullToRefreshDefaults.Indicator(
                                state = refreshState,
                                isRefreshing = state.isRefreshing,
                                color = AppColors.colors.textPrimary,
                                containerColor = AppColors.colors.backgroundPrimary,
                                modifier = Modifier.align(Alignment.TopCenter),
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(AppColors.colors.backgroundSecondary),
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AppColors.colors.backgroundSecondary),
                        state = listState,
                    ) {
                        items(
                            count = state.articles.size,
                            key = { state.articles[it].id },
                        ) { index ->
                            val article = state.articles[index]
                            Box(
                                modifier = Modifier.combinedClickable(
                                    onClick = { onArticleClick(article) },
                                    onLongClick = { onArticleLongClick?.invoke(article) },
                                ),
                            ) {
                                ArticleCard(
                                    article = article,
                                    onClick = { onArticleClick(article) },
                                    handleCollectAction = { handleCollectAction(article) },
                                )
                            }
                        }
                        if (state.loadMoreStatus.visible) {
                            item {
                                PersonalLoadMoreFooter(
                                    status = state.loadMoreStatus,
                                    onRetry = onLoadMore,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalToolbar(
    title: String,
    onBackClick: () -> Unit,
    showAdd: Boolean,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .shadow(2.dp)
            .background(AppColors.colors.backgroundPrimary),
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 4.dp, end = 4.dp)
                .size(48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = null,
                tint = AppColors.colors.textPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = title,
            color = AppColors.colors.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Center),
        )
        if (showAdd) {
            IconButton(
                onClick = onAddClick,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 5.dp)
                    .size(48.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = null,
                    tint = AppColors.colors.textPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        ToolbarBottomShadow(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun EmptyPersonalContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.colors.backgroundPrimary),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_info_circle),
            contentDescription = null,
            tint = AppColors.colors.textThird,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = stringResource(R.string.no_data),
            color = AppColors.colors.textThird,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
private fun PersonalLoadMoreFooter(
    status: HomeLoadMoreStatus,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(bottom = 8.dp)
            .clickable(enabled = status == HomeLoadMoreStatus.Error, onClick = onRetry),
        contentAlignment = Alignment.Center,
    ) {
        when (status) {
            HomeLoadMoreStatus.Loading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = AppColors.colors.textPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.loading),
                        color = AppColors.colors.textPrimary,
                        fontSize = 12.sp,
                    )
                }
            }
            HomeLoadMoreStatus.Error -> {
                Text(
                    text = stringResource(R.string.error_load_failed),
                    color = AppColors.colors.textPrimary,
                    fontSize = 14.sp,
                )
            }
            HomeLoadMoreStatus.End -> {
                Text(
                    text = stringResource(R.string.list_no_more),
                    color = AppColors.colors.textThird,
                    fontSize = 14.sp,
                )
            }
            HomeLoadMoreStatus.Complete -> Unit
        }
    }
}

@Composable
private fun ConfirmDeleteDialog(
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Text(
                text = message,
                color = AppColors.colors.textPrimary,
                fontSize = 14.sp,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}

private fun Navigator.openArticle(article: Article) {
    navigate(article.toArticleDetailRoute())
}

@Composable
fun SharedArticlesScreen(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    viewModel: SharedArticlesComposeViewModel = viewModel(),
) {
    PersonalArticleRoute(
        title = stringResource(R.string.menu_shares),
        navigator = navigator,
        viewModel = viewModel,
        modifier = modifier,
        showAdd = true,
        onAddClick = { navigator.navigate(AppRoute.ShareArticle) },
        deleteMessage = stringResource(R.string.dialog_confirm_delete_share),
    )
}

@Composable
fun CollectionScreen(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    viewModel: CollectionComposeViewModel = viewModel(),
) {
    PersonalArticleRoute(
        title = stringResource(R.string.menu_favorites),
        navigator = navigator,
        viewModel = viewModel,
        modifier = modifier,
        observeCollectionUpdates = true,
    )
}

@Composable
fun HistoryScreen(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    viewModel: HistoryComposeViewModel = viewModel(),
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.reloadData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
        }
    }
    PersonalArticleRoute(
        title = stringResource(R.string.menu_history),
        navigator = navigator,
        viewModel = viewModel,
        modifier = modifier,
        pullRefreshEnabled = false,
        deleteMessage = stringResource(R.string.dialog_confirm_delete_history),
    )
}

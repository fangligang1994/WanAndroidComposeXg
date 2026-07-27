package com.xiaogang.wanandroid.ui.compose.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaogang.wanandroid.BuildConfig
import com.xiaogang.wanandroid.R
import com.xiaogang.wanandroid.ui.compose.components.ToolbarBottomShadow
import com.xiaogang.wanandroid.ui.compose.navigation.Navigator
import com.xiaogang.wanandroid.ui.compose.navigation.AppRoute
import com.xiaogang.wanandroid.ui.compose.theme.AppColors

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onBackClick: () -> Unit,
    onClearCacheClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.colors.backgroundSecondary),
    ) {
        SettingsToolbar(onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            SettingsSection(modifier = Modifier.padding(top = 8.dp)) {
                SettingsRow(
                    title = stringResource(R.string.clear_cache),
                    value = state.cacheSize,
                    onClick = onClearCacheClick,
                )
            }
            SettingsSection(modifier = Modifier.padding(top = 8.dp)) {
                SettingsRow(
                    title = stringResource(R.string.version),
                    value = BuildConfig.VERSION_NAME,
                    onClick = {},
                )
            }
            if (state.isLogin) {
                Text(
                    text = stringResource(R.string.logout),
                    color = AppColors.colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 8.dp)
                        .shadow(1.dp)
                        .background(AppColors.colors.backgroundPrimary)
                        .clickable(onClick = onLogoutClick)
                        .height(46.dp)
                        .wrapContentHeight(Alignment.CenterVertically),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SettingsToolbar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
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
            text = stringResource(R.string.system_settings),
            color = AppColors.colors.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Center),
        )
        ToolbarBottomShadow(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun SettingsSection(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(1.dp)
            .background(AppColors.colors.backgroundPrimary),
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    title: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = AppColors.colors.textPrimary,
            fontSize = 14.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            color = AppColors.colors.textPrimary,
            fontSize = 13.sp,
            modifier = Modifier.padding(end = 6.dp),
        )
    }
}

@Composable
private fun ConfirmDialog(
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

@Composable
fun SettingsScreen(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    viewModel: SettingsComposeViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.screenState.collectAsStateWithLifecycle()
    var showClearCacheDialog by rememberSaveable { mutableStateOf(false) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(context, viewModel) {
        viewModel.reloadData(context)
    }

    SettingsContent(
        state = state,
        onBackClick = { navigator.goBack() },
        onClearCacheClick = { showClearCacheDialog = true },
        onLogoutClick = { showLogoutDialog = true },
        modifier = modifier,
    )

    if (showClearCacheDialog) {
        ConfirmDialog(
            message = stringResource(R.string.dialog_confirm_clear_cache),
            onConfirm = {
                viewModel.clearCacheAndRefresh(context)
                showClearCacheDialog = false
            },
            onDismiss = { showClearCacheDialog = false },
        )
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            message = stringResource(R.string.dialog_confirm_logout),
            onConfirm = {
                viewModel.logout()
                showLogoutDialog = false
                navigator.replace(AppRoute.Login)
            },
            onDismiss = { showLogoutDialog = false },
        )
    }
}

package com.xiaogang.wanandroid.ui.compose.register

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaogang.wanandroid.R
import com.xiaogang.wanandroid.ui.compose.navigation.Navigator
import com.xiaogang.wanandroid.ui.compose.theme.AppColors

@Composable
private fun RegisterContent(
    state: RegisterUiState,
    onBack: () -> Unit,
    updateAccountValue: (String) -> Unit,
    updatePasswordValue: (String) -> Unit,
    updateConfirmPasswordValue: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.colors.backgroundPrimary),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(AppColors.colors.backgroundPrimary),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(48.dp)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = null,
                    tint = AppColors.colors.textPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = stringResource(R.string.register),
                color = AppColors.colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.size(52.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_bug),
                contentDescription = null,
                tint = AppColors.colors.textPrimary,
                modifier = Modifier
                    .padding(top = 48.dp)
                    .size(72.dp),
            )
            Text(
                text = stringResource(R.string.app_brand),
                color = AppColors.colors.textPrimary,
                fontFamily = FontFamily.Serif,
                fontSize = 20.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            OutlinedTextField(
                value = state.account,
                onValueChange = updateAccountValue,
                label = { Text(stringResource(R.string.account)) },
                isError = state.accountError != null,
                supportingText = state.accountError?.let { resId -> { Text(stringResource(resId)) } },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 48.dp, end = 16.dp),
            )
            OutlinedTextField(
                value = state.password,
                onValueChange = updatePasswordValue,
                label = { Text(stringResource(R.string.password)) },
                isError = state.passwordError != null,
                supportingText = state.passwordError?.let { resId -> { Text(stringResource(resId)) } },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp),
            )
            OutlinedTextField(
                value = state.confirmPassword,
                onValueChange = updateConfirmPasswordValue,
                label = { Text(stringResource(R.string.confirm_password)) },
                isError = state.confirmPasswordError != null,
                supportingText = state.confirmPasswordError?.let { resId -> { Text(stringResource(resId)) } },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp),
            )
            Button(
                onClick = onSubmit,
                enabled = !state.isSending,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.colors.backgroundThird,
                    contentColor = AppColors.colors.textPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 48.dp, end = 16.dp)
                    .height(38.dp),
            ) {
                if (state.isSending) {
                    CircularProgressIndicator(
                        color = AppColors.colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Text(
                        text = stringResource(R.string.register),
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    viewModel: RegisterComposeViewModel = viewModel(),
) {
    val state by viewModel.screenState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel, navigator) {
        viewModel.registerEvents.collect { event ->
            when (event) {
                SignupSignal.RegisterSuccess -> {
                    navigator.goBack()
                    navigator.goBack()
                }
            }
        }
    }

    RegisterContent(
        state = state,
        onBack = { navigator.goBack() },
        updateAccountValue = viewModel::updateAccountValue,
        updatePasswordValue = viewModel::updatePasswordValue,
        updateConfirmPasswordValue = viewModel::updateConfirmPasswordValue,
        onSubmit = viewModel::sendRequest,
        modifier = modifier,
    )
}

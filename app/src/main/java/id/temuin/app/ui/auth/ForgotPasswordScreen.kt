package id.temuin.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTextField
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBannerShape
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuRequiredBadgeBg
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun ForgotPasswordScreen(
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToOtpRecovery: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    LaunchedEffect(uiState.isSent) {
        if (uiState.isSent) {
            onNavigateToOtpRecovery(uiState.email.trim())
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.forgot_password_topbar_title),
                onBackClick = onNavigateBack,
                backgroundColor = TemuWhite,
                centerTitle = true
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        ForgotPasswordContent(
            uiState = uiState,
            onEmailChange = viewModel::onEmailChange,
            onSendClick = viewModel::sendResetCode,
            onBackClick = onNavigateBack,
            onHelpClick = viewModel::showComingSoonSnackbar,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun ForgotPasswordContent(
    uiState: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onBackClick: () -> Unit,
    onHelpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TemuBgLight)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Ilustrasi Ikon Gembok-Putar + Badge Perisai Oranye
        Box(
            modifier = Modifier.size(TemuDimens.AuthHeroOuterSize),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.AuthHeroOuterSize)
                    .clip(CircleShape)
                    .background(TemuReputationBg),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.AuthHeroInnerSize)
                        .clip(CircleShape)
                        .background(TemuWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LockReset,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(TemuDimens.AuthHeroIconSize)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(TemuDimens.AuthHeroBadgeSize)
                    .clip(CircleShape)
                    .background(TemuOrange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = TemuWhite,
                    modifier = Modifier.size(TemuDimens.AuthHeroBadgeIconSize)
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        Text(
            text = stringResource(id = R.string.forgot_password_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

        Text(
            text = stringResource(id = R.string.forgot_password_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TemuTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing28))

        // Kartu Putih Form Pemulihan Sandi
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = TemuDialogShape,
            color = TemuWhite,
            shadowElevation = TemuDimens.ElevationLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(TemuDimens.Spacing20)
            ) {
                TemuTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = stringResource(id = R.string.forgot_password_label_email),
                    badge = stringResource(id = R.string.login_badge_required),
                    badgeContainerColor = TemuRequiredBadgeBg,
                    badgeTextColor = TemuBadgeLostText,
                    placeholder = stringResource(id = R.string.forgot_password_placeholder_email),
                    errorMessage = uiState.emailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AlternateEmail,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium),
                            tint = TemuTextMuted
                        )
                    }
                )

                if (uiState.error != null) {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                    Text(
                        text = uiState.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuBadgeLostText,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                InfoBanner(
                    title = stringResource(id = R.string.forgot_password_banner_title),
                    description = stringResource(id = R.string.forgot_password_banner_desc),
                    icon = Icons.Filled.Shield,
                    iconContentDescription = stringResource(id = R.string.cd_verified_security),
                    iconContainerColor = TemuReputationBg
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                TemuButton(
                    text = stringResource(id = R.string.forgot_password_btn_submit),
                    onClick = onSendClick,
                    isLoading = uiState.isLoading,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(id = R.string.cd_arrow_forward),
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Tautan kembali ke Masuk
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.forgot_password_remember_text) + " ",
                style = MaterialTheme.typography.bodyMedium,
                color = TemuTextSecondary
            )
            Text(
                text = stringResource(id = R.string.forgot_password_login_link),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = TemuBlue,
                modifier = Modifier.clickable(onClick = onBackClick)
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Kartu Bantuan Darurat Relawan Komunitas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = TemuInputBg, shape = TemuBannerShape)
                .padding(TemuDimens.Spacing16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.Spacing40)
                    .clip(CircleShape)
                    .background(TemuWhite),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.SupportAgent,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.forgot_password_emergency_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                Text(
                    text = stringResource(id = R.string.forgot_password_emergency_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary
                )
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

            Surface(
                modifier = Modifier.clickable(onClick = onHelpClick),
                shape = TemuInputShape,
                color = TemuWhite,
                shadowElevation = TemuDimens.ElevationLow
            ) {
                Text(
                    text = stringResource(id = R.string.forgot_password_emergency_btn),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TemuBlue,
                    modifier = Modifier.padding(
                        horizontal = TemuDimens.Spacing14,
                        vertical = TemuDimens.Spacing8
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
    }
}

@Preview(name = "ForgotPasswordScreen - Default", showBackground = true, heightDp = 780)
@Composable
private fun ForgotPasswordContentDefaultPreview() {
    TemuinTheme {
        Column {
            TemuTopBar(
                title = stringResource(id = R.string.forgot_password_topbar_title),
                onBackClick = {},
                backgroundColor = TemuWhite,
                centerTitle = true
            )
            ForgotPasswordContent(
                uiState = ForgotPasswordUiState(),
                onEmailChange = {},
                onSendClick = {},
                onBackClick = {},
                onHelpClick = {}
            )
        }
    }
}

@Preview(name = "ForgotPasswordScreen - Error", showBackground = true, heightDp = 780)
@Composable
private fun ForgotPasswordContentErrorPreview() {
    TemuinTheme {
        ForgotPasswordContent(
            uiState = ForgotPasswordUiState(
                email = "aris@",
                emailError = "Format email tidak valid"
            ),
            onEmailChange = {},
            onSendClick = {},
            onBackClick = {},
            onHelpClick = {}
        )
    }
}

@Preview(name = "ForgotPasswordScreen - Loading", showBackground = true, heightDp = 780)
@Composable
private fun ForgotPasswordContentLoadingPreview() {
    TemuinTheme {
        ForgotPasswordContent(
            uiState = ForgotPasswordUiState(
                email = "aris.m@mahasiswa.ui.ac.id",
                isLoading = true
            ),
            onEmailChange = {},
            onSendClick = {},
            onBackClick = {},
            onHelpClick = {}
        )
    }
}

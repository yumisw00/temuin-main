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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.OtpInput
import id.temuin.app.ui.components.OtpResendTimer
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import kotlinx.coroutines.launch

@Composable
fun OtpRegisterScreen(
    modifier: Modifier = Modifier,
    viewModel: OtpRegisterViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToPermissions: () -> Unit = {},
    onNavigateToHome: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val needsPermissions by viewModel.needsPermissionOnboarding.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val comingSoonMessage = stringResource(id = R.string.feature_coming_soon)

    LaunchedEffect(uiState.isVerified) {
        if (uiState.isVerified) {
            if (needsPermissions) {
                onNavigateToPermissions()
            } else {
                onNavigateToHome()
            }
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.otp_register_topbar_title),
                onBackClick = onNavigateBack,
                backgroundColor = TemuWhite,
                actions = {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(comingSoonMessage)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = stringResource(id = R.string.cd_help),
                            tint = TemuTextSecondary,
                            modifier = Modifier.size(TemuDimens.IconSizeLarge)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        OtpRegisterContent(
            uiState = uiState,
            onOtpChange = viewModel::onOtpChange,
            onVerifyClick = viewModel::verifyOtp,
            onResendClick = viewModel::resendCode,
            onBackClick = onNavigateBack,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun OtpRegisterContent(
    uiState: OtpRegisterUiState,
    onOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TemuBgLight)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = TemuDimens.Spacing20)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // Kartu Putih Utama Formulir OTP
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = TemuDialogShape,
            color = TemuWhite,
            shadowElevation = TemuDimens.ElevationLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = TemuDimens.Spacing20,
                        vertical = TemuDimens.Spacing28
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Kotak Ikon Perisai Biru + Badge Centang Hijau di kanan atas
                Box(
                    modifier = Modifier.size(TemuDimens.AuthHeroOuterSize),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.AuthHeroSquareSize)
                            .clip(TemuCardShape)
                            .background(TemuInputBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = stringResource(id = R.string.cd_verified_security),
                            tint = TemuBlue,
                            modifier = Modifier.size(TemuDimens.AuthHeroIconSize)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(TemuDimens.AuthHeroBadgeSize)
                            .clip(CircleShape)
                            .background(TemuSuccess),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = TemuWhite,
                            modifier = Modifier.size(TemuDimens.AuthHeroBadgeIconSize)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                Text(
                    text = stringResource(id = R.string.otp_register_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                Text(
                    text = stringResource(id = R.string.otp_register_subtitle, uiState.email),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing28))

                OtpInput(
                    value = uiState.otp,
                    onValueChange = onOtpChange,
                    isError = uiState.isOtpError,
                    enabled = !uiState.isLoading,
                    onDone = onVerifyClick
                )

                if (uiState.error != null) {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                    Text(
                        text = uiState.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuBadgeLostText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                OtpResendTimer(
                    remainingSeconds = uiState.remainingSeconds,
                    onResendClick = onResendClick,
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                Text(
                    text = stringResource(id = R.string.otp_register_spam_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                TemuButton(
                    text = stringResource(id = R.string.otp_register_btn_verify),
                    onClick = onVerifyClick,
                    isLoading = uiState.isLoading,
                    enabled = uiState.otp.length == 6,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(id = R.string.cd_arrow_forward),
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                Row(
                    modifier = Modifier.clickable(onClick = onBackClick),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(TemuDimens.IconSizeSmall)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                    Text(
                        text = stringResource(id = R.string.otp_register_change_email),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TemuBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // Banner Keamanan Komunitas temu.in
        InfoBanner(
            title = stringResource(id = R.string.otp_register_security_title),
            description = stringResource(id = R.string.otp_register_security_desc),
            icon = Icons.Filled.Security,
            iconContentDescription = stringResource(id = R.string.cd_verified_security),
            iconTint = TemuBlue,
            iconContainerColor = TemuBlueLight,
            iconContainerShape = CircleShape,
            containerColor = TemuReputationBg
        )

        Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
    }
}

@Preview(name = "OtpRegisterScreen - Default", showBackground = true, heightDp = 760)
@Composable
private fun OtpRegisterContentDefaultPreview() {
    TemuinTheme {
        Column {
            TemuTopBar(
                title = stringResource(id = R.string.otp_register_topbar_title),
                onBackClick = {},
                backgroundColor = TemuWhite,
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = null,
                            tint = TemuTextSecondary
                        )
                    }
                }
            )
            OtpRegisterContent(
                uiState = OtpRegisterUiState(
                    email = "aris.m@mahasiswa.ui.ac.id",
                    remainingSeconds = 44
                ),
                onOtpChange = {},
                onVerifyClick = {},
                onResendClick = {},
                onBackClick = {}
            )
        }
    }
}

@Preview(name = "OtpRegisterScreen - Filled", showBackground = true, heightDp = 760)
@Composable
private fun OtpRegisterContentFilledPreview() {
    TemuinTheme {
        OtpRegisterContent(
            uiState = OtpRegisterUiState(
                email = "aris.m@mahasiswa.ui.ac.id",
                otp = "492015",
                remainingSeconds = 20
            ),
            onOtpChange = {},
            onVerifyClick = {},
            onResendClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "OtpRegisterScreen - Error", showBackground = true, heightDp = 760)
@Composable
private fun OtpRegisterContentErrorPreview() {
    TemuinTheme {
        OtpRegisterContent(
            uiState = OtpRegisterUiState(
                email = "aris.m@mahasiswa.ui.ac.id",
                otp = "",
                isOtpError = true,
                error = "Kode verifikasi salah atau sudah kedaluwarsa. Silakan minta kode baru.",
                remainingSeconds = 0
            ),
            onOtpChange = {},
            onVerifyClick = {},
            onResendClick = {},
            onBackClick = {}
        )
    }
}

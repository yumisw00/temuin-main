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
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.MarkEmailRead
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.OtpInput
import id.temuin.app.ui.components.OtpResendTimer
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBadgeProcessingBg
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import kotlinx.coroutines.launch

@Composable
fun OtpRecoveryScreen(
    modifier: Modifier = Modifier,
    viewModel: OtpRecoveryViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToNewPassword: () -> Unit = {},
    onCancelRecovery: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val comingSoonMessage = stringResource(id = R.string.feature_coming_soon)

    val handleBack: () -> Unit = {
        viewModel.cancelRecoveryFlow()
        onNavigateBack()
    }

    LaunchedEffect(uiState.isVerified) {
        if (uiState.isVerified) {
            onNavigateToNewPassword()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.otp_recovery_topbar_title),
                onBackClick = handleBack,
                backgroundColor = TemuWhite,
                centerTitle = true
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        OtpRecoveryContent(
            uiState = uiState,
            onOtpChange = viewModel::onOtpChange,
            onVerifyClick = viewModel::verifyOtp,
            onResendClick = viewModel::resendCode,
            onBackClick = handleBack,
            onHelpClick = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(comingSoonMessage)
                }
            },
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun OtpRecoveryContent(
    uiState: OtpRecoveryUiState,
    onOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    onBackClick: () -> Unit,
    onHelpClick: () -> Unit = {},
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

        // Ilustrasi Lingkaran Amplop-Centang + Badge Perisai Hijau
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
                        .background(TemuBlueLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MarkEmailRead,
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
                    .background(TemuBadgeFoundText),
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
            text = stringResource(id = R.string.otp_recovery_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

        Text(
            text = stringResource(id = R.string.otp_recovery_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TemuTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

        // Chip Pil Email + Aksi "Ubah"
        Surface(
            shape = TemuChipShape,
            color = TemuInputBg
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = TemuDimens.Spacing14,
                    vertical = TemuDimens.Spacing8
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.MarkEmailRead,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                Text(
                    text = uiState.email,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TemuTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                Box(
                    modifier = Modifier
                        .size(TemuDimens.Spacing4)
                        .clip(CircleShape)
                        .background(TemuTextMuted)
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                Text(
                    text = stringResource(id = R.string.otp_recovery_change_email),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuBlue,
                    modifier = Modifier.clickable(onClick = onBackClick)
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing28))

        OtpInput(
            value = uiState.otp,
            onValueChange = onOtpChange,
            isError = uiState.isOtpError,
            enabled = !uiState.isLoading,
            boxColor = TemuWhite,
            activeBoxColor = TemuInputBg,
            boxElevation = TemuDimens.ElevationLow,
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
            enabled = !uiState.isLoading,
            showDisabledResendBelow = true,
            labelText = stringResource(id = R.string.otp_recovery_resend_label),
            resendText = stringResource(id = R.string.otp_recovery_resend_now),
            clockIconTint = TemuTextSecondary
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing28))

        TemuButton(
            text = stringResource(id = R.string.otp_recovery_btn_verify),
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

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Banner "Jaga Kerahasiaan Akun" dengan ikon perisai oranye
        InfoBanner(
            title = stringResource(id = R.string.otp_recovery_security_title),
            description = stringResource(id = R.string.otp_recovery_security_desc),
            icon = Icons.Filled.Security,
            iconContentDescription = stringResource(id = R.string.cd_verified_security),
            iconTint = TemuOrange,
            iconContainerColor = TemuBadgeProcessingBg,
            iconContainerShape = CircleShape
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Tautan Bantuan Pemulihan
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            Text(
                text = stringResource(id = R.string.otp_recovery_help_text),
                style = MaterialTheme.typography.bodySmall,
                color = TemuTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(id = R.string.otp_recovery_help_link),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = TemuBlue,
                textDecoration = TextDecoration.Underline,
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable(onClick = onHelpClick)
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
    }
}

@Preview(name = "OtpRecoveryScreen - Default", showBackground = true, heightDp = 780)
@Composable
private fun OtpRecoveryContentDefaultPreview() {
    TemuinTheme {
        Column {
            TemuTopBar(
                title = stringResource(id = R.string.otp_recovery_topbar_title),
                onBackClick = {},
                backgroundColor = TemuWhite,
                centerTitle = true
            )
            OtpRecoveryContent(
                uiState = OtpRecoveryUiState(
                    email = "aris.m@mahasiswa.ui.ac.id",
                    remainingSeconds = 43
                ),
                onOtpChange = {},
                onVerifyClick = {},
                onResendClick = {},
                onBackClick = {}
            )
        }
    }
}

@Preview(name = "OtpRecoveryScreen - Filled", showBackground = true, heightDp = 780)
@Composable
private fun OtpRecoveryContentFilledPreview() {
    TemuinTheme {
        OtpRecoveryContent(
            uiState = OtpRecoveryUiState(
                email = "aris.m@mahasiswa.ui.ac.id",
                otp = "842915",
                remainingSeconds = 20
            ),
            onOtpChange = {},
            onVerifyClick = {},
            onResendClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "OtpRecoveryScreen - Error", showBackground = true, heightDp = 780)
@Composable
private fun OtpRecoveryContentErrorPreview() {
    TemuinTheme {
        OtpRecoveryContent(
            uiState = OtpRecoveryUiState(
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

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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuPasswordField
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBannerShape
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun NewPasswordScreen(
    modifier: Modifier = Modifier,
    viewModel: NewPasswordViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val handleBack: () -> Unit = {
        viewModel.cancelRecoveryFlow()
        onNavigateBack()
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onNavigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.new_password_topbar_title),
                onBackClick = handleBack,
                backgroundColor = TemuWhite,
                centerTitle = true
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        NewPasswordContent(
            uiState = uiState,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
            onPasswordVisibilityToggle = viewModel::onPasswordVisibilityToggle,
            onConfirmPasswordVisibilityToggle = viewModel::onConfirmPasswordVisibilityToggle,
            onSubmitClick = viewModel::submitNewPassword,
            onBackClick = handleBack,
            onHelpClick = viewModel::showComingSoonSnackbar,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun NewPasswordContent(
    uiState: NewPasswordUiState,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onPasswordVisibilityToggle: () -> Unit,
    onConfirmPasswordVisibilityToggle: () -> Unit,
    onSubmitClick: () -> Unit,
    onBackClick: () -> Unit,
    onHelpClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val bannerAnnotatedDesc = buildAnnotatedString {
        append(stringResource(id = R.string.new_password_banner_desc_prefix))
        withStyle(
            SpanStyle(
                color = TemuTextPrimary,
                fontWeight = FontWeight.Bold
            )
        ) {
            append(stringResource(id = R.string.app_name))
        }
        append(stringResource(id = R.string.new_password_banner_desc_suffix))
    }

    val (strengthTextRes, strengthColor, activeSegments) = when (uiState.strength) {
        PasswordStrength.EMPTY -> Triple(R.string.new_password_strength_empty, TemuTextMuted, 0)
        PasswordStrength.WEAK -> Triple(R.string.new_password_strength_weak, TemuBadgeLostText, 1)
        PasswordStrength.MEDIUM -> Triple(R.string.new_password_strength_medium, TemuOrange, 2)
        PasswordStrength.STRONG -> Triple(R.string.new_password_strength_strong, TemuSuccess, 3)
    }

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

        // Ilustrasi Lingkaran 9-Titik Biru + Badge Perisai Oranye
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
                        imageVector = Icons.Filled.Apps,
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
            text = stringResource(id = R.string.new_password_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

        Text(
            text = stringResource(id = R.string.new_password_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TemuTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Kartu Putih Form Kata Sandi Baru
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
                TemuPasswordField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    passwordVisible = uiState.passwordVisible,
                    onPasswordVisibilityToggle = onPasswordVisibilityToggle,
                    label = stringResource(id = R.string.new_password_label),
                    placeholder = stringResource(id = R.string.new_password_placeholder),
                    errorMessage = uiState.passwordError,
                    imeAction = ImeAction.Next,
                    leadingIconVector = Icons.Outlined.Lock,
                    leadingIconTint = TemuTextMuted
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                TemuPasswordField(
                    value = uiState.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    passwordVisible = uiState.confirmPasswordVisible,
                    onPasswordVisibilityToggle = onConfirmPasswordVisibilityToggle,
                    label = stringResource(id = R.string.new_password_confirm_label),
                    placeholder = stringResource(id = R.string.new_password_confirm_placeholder),
                    errorMessage = uiState.confirmPasswordError,
                    imeAction = ImeAction.Done,
                    leadingIconVector = Icons.Outlined.LockReset,
                    leadingIconTint = TemuTextMuted,
                    onImeAction = {
                        if (uiState.isFormValid) onSubmitClick()
                    }
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                // Indikator Kekuatan Kata Sandi (3 segmen)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.new_password_strength_label),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TemuTextSecondary
                    )
                    Text(
                        text = stringResource(id = strengthTextRes),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = strengthColor
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                ) {
                    for (segmentIndex in 1..3) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(TemuDimens.StrengthBarHeight)
                                .clip(TemuChipShape)
                                .background(
                                    if (segmentIndex <= activeSegments) strengthColor else TemuBorder
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                // Checklist 4 Kriteria Kata Sandi
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = TemuInputBg, shape = TemuBannerShape)
                        .padding(TemuDimens.Spacing14),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
                ) {
                    PasswordCriterionRow(
                        text = stringResource(id = R.string.new_password_rule_min_length),
                        isMet = uiState.hasMinLength
                    )
                    PasswordCriterionRow(
                        text = stringResource(id = R.string.new_password_rule_upper_lower),
                        isMet = uiState.hasUpperAndLower
                    )
                    PasswordCriterionRow(
                        text = stringResource(id = R.string.new_password_rule_number_symbol),
                        isMet = uiState.hasNumberOrSymbol
                    )
                    PasswordCriterionRow(
                        text = stringResource(id = R.string.new_password_rule_match),
                        isMet = uiState.passwordsMatch
                    )
                }

                if (uiState.error != null) {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                    Text(
                        text = uiState.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuBadgeLostText,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                TemuButton(
                    text = stringResource(id = R.string.new_password_btn_submit),
                    onClick = onSubmitClick,
                    enabled = uiState.isFormValid && !uiState.isLoading,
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

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // Banner Info Tanpa Judul dengan ikon (i) biru & temu.in tebal
        InfoBanner(
            title = null,
            description = stringResource(id = R.string.new_password_banner_desc),
            icon = Icons.Outlined.Info,
            iconContentDescription = null,
            iconTint = TemuBlue,
            annotatedDescription = bannerAnnotatedDesc
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // Baris Tautan Bantuan Bawah
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.HelpOutline,
                contentDescription = null,
                tint = TemuTextMuted,
                modifier = Modifier.size(TemuDimens.IconSizeSmall)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
            Text(
                text = stringResource(id = R.string.new_password_help_text) + " ",
                style = MaterialTheme.typography.bodySmall,
                color = TemuTextSecondary
            )
            Text(
                text = stringResource(id = R.string.new_password_help_link),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = TemuBlue,
                modifier = Modifier.clickable(onClick = onHelpClick)
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
    }
}

@Composable
private fun PasswordCriterionRow(
    text: String,
    isMet: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
    ) {
        Icon(
            imageVector = if (isMet) {
                Icons.Filled.CheckCircle
            } else {
                Icons.Outlined.RadioButtonUnchecked
            },
            contentDescription = null,
            tint = if (isMet) TemuSuccess else TemuTextMuted,
            modifier = Modifier.size(TemuDimens.IconSizeSmall)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (isMet) TemuTextPrimary else TemuTextMuted
        )
    }
}

@Preview(name = "NewPasswordScreen - Default", showBackground = true, heightDp = 860)
@Composable
private fun NewPasswordContentDefaultPreview() {
    TemuinTheme {
        Column {
            TemuTopBar(
                title = stringResource(id = R.string.new_password_topbar_title),
                onBackClick = {},
                backgroundColor = TemuWhite,
                centerTitle = true
            )
            NewPasswordContent(
                uiState = NewPasswordUiState(),
                onPasswordChange = {},
                onConfirmPasswordChange = {},
                onPasswordVisibilityToggle = {},
                onConfirmPasswordVisibilityToggle = {},
                onSubmitClick = {},
                onBackClick = {}
            )
        }
    }
}

@Preview(name = "NewPasswordScreen - Valid", showBackground = true, heightDp = 860)
@Composable
private fun NewPasswordContentValidPreview() {
    TemuinTheme {
        NewPasswordContent(
            uiState = NewPasswordUiState(
                password = "NewPassword123!",
                confirmPassword = "NewPassword123!",
                hasMinLength = true,
                hasUpperAndLower = true,
                hasNumberOrSymbol = true,
                passwordsMatch = true,
                strength = PasswordStrength.STRONG
            ),
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onPasswordVisibilityToggle = {},
            onConfirmPasswordVisibilityToggle = {},
            onSubmitClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "NewPasswordScreen - Error", showBackground = true, heightDp = 860)
@Composable
private fun NewPasswordContentErrorPreview() {
    TemuinTheme {
        NewPasswordContent(
            uiState = NewPasswordUiState(
                password = "abc",
                passwordError = "Kata sandi minimal 8 karakter",
                confirmPassword = "xyz",
                confirmPasswordError = "Kata sandi tidak sama",
                strength = PasswordStrength.WEAK
            ),
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onPasswordVisibilityToggle = {},
            onConfirmPasswordVisibilityToggle = {},
            onSubmitClick = {},
            onBackClick = {}
        )
    }
}

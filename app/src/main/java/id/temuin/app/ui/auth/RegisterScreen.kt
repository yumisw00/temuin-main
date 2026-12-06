package id.temuin.app.ui.auth

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuCheckboxBox
import id.temuin.app.ui.components.TemuDividerWithText
import id.temuin.app.ui.components.TemuGoogleButton
import id.temuin.app.ui.components.TemuPasswordField
import id.temuin.app.ui.components.TemuPhoneField
import id.temuin.app.ui.components.TemuTextField
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueDark
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToPermissions: () -> Unit = {},
    onNavigateToOtp: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            if (uiState.needsPermissionOnboarding) {
                onNavigateToPermissions()
            } else {
                onNavigateToHome()
            }
        }
    }

    LaunchedEffect(uiState.needsEmailConfirmation) {
        if (uiState.needsEmailConfirmation) {
            onNavigateToOtp(uiState.confirmationEmail)
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.register_topbar_title),
                onBackClick = onNavigateBack,
                backgroundColor = TemuWhite,
                centerTitle = true
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        RegisterContent(
            uiState = uiState,
            onFullNameChange = viewModel::onFullNameChange,
            onPhoneChange = viewModel::onPhoneChange,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onTermsAcceptedChange = viewModel::onTermsAcceptedChange,
            onPasswordVisibilityToggle = viewModel::onPasswordVisibilityToggle,
            onRegisterClick = viewModel::register,
            onGoogleRegisterClick = viewModel::showComingSoonSnackbar,
            onTermsClick = viewModel::showComingSoonSnackbar,
            onPrivacyClick = viewModel::showComingSoonSnackbar,
            onBackClick = onNavigateBack,
            onLoginClick = onNavigateToLogin,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun RegisterContent(
    uiState: RegisterUiState,
    onFullNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTermsAcceptedChange: (Boolean) -> Unit,
    onPasswordVisibilityToggle: () -> Unit,
    onRegisterClick: () -> Unit,
    onGoogleRegisterClick: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val agreementText = buildAnnotatedString {
        append(stringResource(id = R.string.register_agreement_prefix))
        withLink(
            LinkAnnotation.Clickable(
                tag = "terms",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                ),
                linkInteractionListener = { onTermsClick() }
            )
        ) {
            append(stringResource(id = R.string.register_agreement_terms))
        }
        append(stringResource(id = R.string.register_agreement_and))
        withLink(
            LinkAnnotation.Clickable(
                tag = "privacy",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                ),
                linkInteractionListener = { onPrivacyClick() }
            )
        ) {
            append(stringResource(id = R.string.register_agreement_privacy))
        }
        append(stringResource(id = R.string.register_agreement_suffix))
    }

    val bannerAnnotatedDesc = buildAnnotatedString {
        append(stringResource(id = R.string.register_banner_desc_prefix))
        withStyle(
            SpanStyle(
                color = TemuTextPrimary,
                fontWeight = FontWeight.Bold
            )
        ) {
            append(stringResource(id = R.string.app_name))
        }
        append(stringResource(id = R.string.register_banner_desc_suffix))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = TemuBgLight)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        // Header Biru dengan Gradient dan Radar Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(TemuBlue, TemuBlueDark)
                    )
                )
        ) {
            RegisterHeaderCanvas(modifier = Modifier.matchParentSize())

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = TemuDimens.ScreenHorizontalPadding,
                        end = TemuDimens.ScreenHorizontalPadding,
                        top = TemuDimens.Spacing20,
                        bottom = TemuDimens.Spacing28
                    )
            ) {
                // Pill Chip Komunitas Amanah
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(TemuDimens.Spacing16))
                        .background(TemuWhite.copy(alpha = 0.15f))
                        .padding(horizontal = TemuDimens.Spacing12, vertical = TemuDimens.Spacing6)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.Spacing8)
                                .clip(CircleShape)
                                .background(TemuSuccess)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                        Text(
                            text = stringResource(id = R.string.register_badge_community),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TemuWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                Text(
                    text = stringResource(id = R.string.register_title),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = TemuWhite
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                Text(
                    text = stringResource(id = R.string.register_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuWhite.copy(alpha = 0.85f),
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )
            }
        }

        // Lembar Formulir Pendaftaran berlatar abu lembut dengan input putih
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = TemuBlueDark)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuBottomSheetShape,
                color = TemuBgLight
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // Tombol Daftar Cepat dengan Google (putih + bayangan lembut)
                    TemuGoogleButton(
                        onClick = onGoogleRegisterClick,
                        text = stringResource(id = R.string.register_btn_google),
                        containerColor = TemuWhite,
                        elevation = TemuDimens.ElevationLow
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // Pembatas "ATAU ISI FORMULIR"
                    TemuDividerWithText(
                        text = stringResource(id = R.string.register_divider_text)
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // 1. Kolom Input Nama Lengkap
                    TemuTextField(
                        value = uiState.fullName,
                        onValueChange = onFullNameChange,
                        label = stringResource(id = R.string.register_label_name),
                        placeholder = stringResource(id = R.string.register_placeholder_name),
                        errorMessage = uiState.nameError,
                        containerColor = TemuWhite,
                        containerElevation = TemuDimens.ElevationLow,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                tint = TemuTextMuted
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // 2. Kolom Input Nomor WhatsApp / HP
                    TemuPhoneField(
                        value = uiState.phone,
                        onValueChange = onPhoneChange,
                        label = stringResource(id = R.string.register_label_phone),
                        placeholder = stringResource(id = R.string.register_placeholder_phone),
                        errorMessage = uiState.phoneError,
                        containerColor = TemuWhite,
                        containerElevation = TemuDimens.ElevationLow
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // 3. Kolom Input Email Aktif
                    TemuTextField(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        label = stringResource(id = R.string.register_label_email),
                        badge = stringResource(id = R.string.register_badge_email),
                        placeholder = stringResource(id = R.string.register_placeholder_email),
                        errorMessage = uiState.emailError,
                        containerColor = TemuWhite,
                        containerElevation = TemuDimens.ElevationLow,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                tint = TemuTextMuted
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // 4. Kolom Input Kata Sandi
                    TemuPasswordField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        passwordVisible = uiState.passwordVisible,
                        onPasswordVisibilityToggle = onPasswordVisibilityToggle,
                        label = stringResource(id = R.string.register_label_password),
                        placeholder = stringResource(id = R.string.register_placeholder_password),
                        errorMessage = uiState.passwordError,
                        imeAction = ImeAction.Done,
                        leadingIconTint = TemuTextMuted,
                        containerColor = TemuWhite,
                        containerElevation = TemuDimens.ElevationLow,
                        onImeAction = onRegisterClick
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // 5. Checkbox Persetujuan Syarat & Ketentuan
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            TemuCheckboxBox(
                                checked = uiState.isTermsAccepted,
                                onCheckedChange = onTermsAcceptedChange,
                                modifier = Modifier.padding(top = TemuDimens.Spacing2)
                            )

                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                            Text(
                                text = agreementText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (uiState.termsError != null) {
                            Text(
                                text = uiState.termsError,
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuBadgeLostText,
                                modifier = Modifier.padding(
                                    top = TemuDimens.Spacing4,
                                    start = TemuDimens.Spacing32
                                )
                            )
                        }
                    }

                    // Galat Umum bila pendaftaran gagal
                    if (uiState.generalError != null) {
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                        Text(
                            text = uiState.generalError,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // 6. Tombol Daftar Sekarang
                    TemuButton(
                        text = stringResource(id = R.string.register_btn_submit),
                        onClick = onRegisterClick,
                        isLoading = uiState.isLoading,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(id = R.string.cd_arrow_forward),
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // 7. Banner Keamanan Data (tanpa judul, wadah ikon kotak membulat, temu.in tebal)
                    InfoBanner(
                        title = null,
                        description = stringResource(id = R.string.register_banner_desc),
                        icon = Icons.Outlined.Shield,
                        iconContentDescription = stringResource(id = R.string.cd_verified_security),
                        iconContainerColor = TemuReputationBg,
                        annotatedDescription = bannerAnnotatedDesc
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                    // 8. Tautan Masuk Sekarang
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.register_have_account),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TemuTextSecondary
                        )
                        Text(
                            text = stringResource(id = R.string.register_login_link),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuBlue,
                            modifier = Modifier.clickable(onClick = onLoginClick)
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
                }
            }
        }
    }
}

@Composable
private fun RegisterHeaderCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val centerTopRight = Offset(x = width * 0.85f, y = height * 0.35f)

        // Lingkaran konsentris di kanan atas
        drawCircle(
            color = TemuWhite.copy(alpha = 0.08f),
            radius = 45.dp.toPx(),
            center = centerTopRight
        )
        drawCircle(
            color = TemuWhite.copy(alpha = 0.16f),
            radius = 85.dp.toPx(),
            center = centerTopRight,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            color = TemuWhite.copy(alpha = 0.12f),
            radius = 135.dp.toPx(),
            center = centerTopRight,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Preview(name = "RegisterScreen - Default", showBackground = true, heightDp = 900)
@Composable
private fun RegisterContentDefaultPreview() {
    TemuinTheme {
        Column {
            TemuTopBar(
                title = stringResource(id = R.string.register_topbar_title),
                onBackClick = {},
                backgroundColor = TemuWhite,
                centerTitle = true
            )
            RegisterContent(
                uiState = RegisterUiState(),
                onFullNameChange = {},
                onPhoneChange = {},
                onEmailChange = {},
                onPasswordChange = {},
                onTermsAcceptedChange = {},
                onPasswordVisibilityToggle = {},
                onRegisterClick = {},
                onGoogleRegisterClick = {},
                onTermsClick = {},
                onPrivacyClick = {},
                onBackClick = {},
                onLoginClick = {}
            )
        }
    }
}

@Preview(name = "RegisterScreen - Filled", showBackground = true, heightDp = 900)
@Composable
private fun RegisterContentFilledPreview() {
    TemuinTheme {
        Column {
            TemuTopBar(
                title = stringResource(id = R.string.register_topbar_title),
                onBackClick = {},
                backgroundColor = TemuWhite,
                centerTitle = true
            )
            RegisterContent(
                uiState = RegisterUiState(
                    fullName = "Aris M",
                    phone = "081234567890",
                    email = "aris.m@mahasiswa.ui.ac.id",
                    password = "mypassword123",
                    isTermsAccepted = true
                ),
                onFullNameChange = {},
                onPhoneChange = {},
                onEmailChange = {},
                onPasswordChange = {},
                onTermsAcceptedChange = {},
                onPasswordVisibilityToggle = {},
                onRegisterClick = {},
                onGoogleRegisterClick = {},
                onTermsClick = {},
                onPrivacyClick = {},
                onBackClick = {},
                onLoginClick = {}
            )
        }
    }
}

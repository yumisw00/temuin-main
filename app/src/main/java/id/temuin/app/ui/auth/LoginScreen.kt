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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AlternateEmail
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuCheckbox
import id.temuin.app.ui.components.TemuDividerWithText
import id.temuin.app.ui.components.TemuGoogleButton
import id.temuin.app.ui.components.TemuPasswordField
import id.temuin.app.ui.components.TemuTextField
import id.temuin.app.ui.components.TemuWordmark
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueDark
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
    onNavigateToRegister: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToForgotPassword: () -> Unit = {}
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
            onNavigateToHome()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LoginContent(
            uiState = uiState,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onRememberMeChange = viewModel::onRememberMeChange,
            onPasswordVisibilityToggle = viewModel::onPasswordVisibilityToggle,
            onLoginClick = viewModel::login,
            onGoogleLoginClick = viewModel::showComingSoonSnackbar,
            onForgotPasswordClick = onNavigateToForgotPassword,
            onRegisterClick = onNavigateToRegister,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onPasswordVisibilityToggle: () -> Unit,
    onLoginClick: () -> Unit,
    onGoogleLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = TemuWhite)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        // Area Header Biru dengan Dekorasi Lingkaran Konsentris
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(TemuBlue, TemuBlueDark)
                    )
                )
        ) {
            LoginHeaderCanvas(modifier = Modifier.matchParentSize())

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = TemuDimens.ScreenHorizontalPadding,
                        end = TemuDimens.ScreenHorizontalPadding,
                        top = TemuDimens.Spacing16,
                        bottom = TemuDimens.Spacing32
                    )
            ) {
                TemuWordmark(
                    showPin = true,
                    darkText = false
                )
                Spacer(modifier = Modifier.height(TemuDimens.Spacing28))
                Text(
                    text = stringResource(id = R.string.login_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TemuWhite
                )
                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                Text(
                    text = stringResource(id = R.string.login_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuWhite.copy(alpha = 0.85f),
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )
            }
        }

        // Lembar Putih (White Sheet Card)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = TemuBlueDark)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuBottomSheetShape,
                color = TemuWhite
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Indikator Tarik Atas (Drag Handle)
                    Box(
                        modifier = Modifier
                            .padding(top = TemuDimens.Spacing12)
                            .size(
                                width = TemuDimens.DragHandleWidth,
                                height = TemuDimens.DragHandleHeight
                            )
                            .background(
                                color = TemuBorder,
                                shape = RoundedCornerShape(TemuDimens.Spacing2)
                            )
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // Kolom Input Email atau Nomor WhatsApp
                    TemuTextField(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        label = stringResource(id = R.string.login_label_email),
                        badge = stringResource(id = R.string.login_badge_required),
                        placeholder = stringResource(id = R.string.login_placeholder_email),
                        errorMessage = uiState.emailError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.AlternateEmail,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                tint = TemuBlue
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // Kolom Input Kata Sandi
                    TemuPasswordField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        passwordVisible = uiState.passwordVisible,
                        onPasswordVisibilityToggle = onPasswordVisibilityToggle,
                        label = stringResource(id = R.string.login_label_password),
                        placeholder = stringResource(id = R.string.login_placeholder_password),
                        errorMessage = uiState.passwordError,
                        imeAction = ImeAction.Done,
                        onImeAction = onLoginClick
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing14))

                    // Baris Ingat Saya & Lupa Kata Sandi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TemuCheckbox(
                            checked = uiState.rememberMe,
                            onCheckedChange = onRememberMeChange,
                            label = stringResource(id = R.string.login_remember_me)
                        )
                        Text(
                            text = stringResource(id = R.string.login_forgot_password),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TemuBlue,
                            modifier = Modifier.clickable(onClick = onForgotPasswordClick)
                        )
                    }

                    // Galat Autentikasi Umum jika ada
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

                    // Tombol Masuk ke Akun
                    TemuButton(
                        text = stringResource(id = R.string.login_btn_submit),
                        onClick = onLoginClick,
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

                    // Pembatas dengan Teks
                    TemuDividerWithText(
                        text = stringResource(id = R.string.login_divider_text)
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // Tombol Masuk dengan Google
                    TemuGoogleButton(
                        onClick = onGoogleLoginClick,
                        text = stringResource(id = R.string.login_btn_google)
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // Banner Keamanan Terverifikasi
                    InfoBanner(
                        title = stringResource(id = R.string.login_banner_title),
                        description = stringResource(id = R.string.login_banner_desc),
                        iconContentDescription = stringResource(id = R.string.cd_verified_security)
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                    // Tautan Belum Punya Akun & Daftar Sekarang
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.login_no_account) + " ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TemuTextSecondary
                        )
                        Text(
                            text = stringResource(id = R.string.login_register_link),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuBlue,
                            modifier = Modifier.clickable(onClick = onRegisterClick)
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
                }
            }
        }
    }
}

@Composable
private fun LoginHeaderCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Lingkaran konsentris radar di kanan atas
        val centerTopRight = Offset(x = width * 0.85f, y = height * 0.25f)

        // Lingkaran isi lembut di tengah
        drawCircle(
            color = TemuWhite.copy(alpha = 0.07f),
            radius = 45.dp.toPx(),
            center = centerTopRight
        )
        // Cincin 1
        drawCircle(
            color = TemuWhite.copy(alpha = 0.16f),
            radius = 85.dp.toPx(),
            center = centerTopRight,
            style = Stroke(width = 1.5.dp.toPx())
        )
        // Cincin 2
        drawCircle(
            color = TemuWhite.copy(alpha = 0.12f),
            radius = 135.dp.toPx(),
            center = centerTopRight,
            style = Stroke(width = 1.5.dp.toPx())
        )
        // Cincin 3
        drawCircle(
            color = TemuWhite.copy(alpha = 0.08f),
            radius = 190.dp.toPx(),
            center = centerTopRight,
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Busur halus di kiri bawah
        val centerBottomLeft = Offset(x = width * 0.05f, y = height * 0.85f)
        drawCircle(
            color = TemuWhite.copy(alpha = 0.08f),
            radius = 110.dp.toPx(),
            center = centerBottomLeft,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Preview(name = "LoginScreen - Default", showBackground = true, heightDp = 840)
@Composable
private fun LoginContentDefaultPreview() {
    TemuinTheme {
        LoginContent(
            uiState = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onPasswordVisibilityToggle = {},
            onLoginClick = {},
            onGoogleLoginClick = {},
            onForgotPasswordClick = {},
            onRegisterClick = {}
        )
    }
}

@Preview(name = "LoginScreen - Filled", showBackground = true, heightDp = 840)
@Composable
private fun LoginContentFilledPreview() {
    TemuinTheme {
        LoginContent(
            uiState = LoginUiState(
                email = "aris.m@mahasiswa.ui.ac.id",
                password = "mypassword123",
                rememberMe = true
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onPasswordVisibilityToggle = {},
            onLoginClick = {},
            onGoogleLoginClick = {},
            onForgotPasswordClick = {},
            onRegisterClick = {}
        )
    }
}

@Preview(name = "LoginScreen - Error", showBackground = true, heightDp = 840)
@Composable
private fun LoginContentErrorPreview() {
    TemuinTheme {
        LoginContent(
            uiState = LoginUiState(
                email = "aris@",
                emailError = "Format email tidak valid",
                password = "",
                passwordError = "Kata sandi tidak boleh kosong",
                error = "Email atau kata sandi salah. Silakan periksa kembali."
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onPasswordVisibilityToggle = {},
            onLoginClick = {},
            onGoogleLoginClick = {},
            onForgotPasswordClick = {},
            onRegisterClick = {}
        )
    }
}

@Preview(name = "LoginScreen - Loading", showBackground = true, heightDp = 840)
@Composable
private fun LoginContentLoadingPreview() {
    TemuinTheme {
        LoginContent(
            uiState = LoginUiState(
                email = "aris.m@mahasiswa.ui.ac.id",
                password = "mypassword123",
                isLoading = true
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onPasswordVisibilityToggle = {},
            onLoginClick = {},
            onGoogleLoginClick = {},
            onForgotPasswordClick = {},
            onRegisterClick = {}
        )
    }
}

package id.temuin.app.ui.profile

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.R
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuPhoneField
import id.temuin.app.ui.components.TemuTextField
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

/**
 * Layar 38: Ubah Data Pribadi
 * Memperbarui data pengguna: foto profil (avatar_path), nama lengkap (full_name),
 * nomor telepon (phone), dan NIM (student_id).
 */
@Composable
fun EditProfileScreen(
    onNavigateBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler {
        viewModel.onBackPressed(onNavigateBack)
    }

    LaunchedEffect(uiState.isSaveSuccess) {
        if (uiState.isSaveSuccess) {
            viewModel.onSaveSuccessHandled()
            onSaveSuccess()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearErrorMessage()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        viewModel.onAvatarSelected(uri)
    }

    EditProfileContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = { viewModel.onBackPressed(onNavigateBack) },
        onChangePhotoClick = {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onFullNameChange = viewModel::onFullNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onStudentIdChange = viewModel::onStudentIdChange,
        onSaveClick = viewModel::saveProfile,
        onRetryClick = viewModel::loadProfileData,
        onDismissDiscardDialog = viewModel::dismissDiscardDialog,
        onConfirmDiscard = { viewModel.confirmDiscard(onNavigateBack) },
        modifier = modifier
    )
}

@Composable
private fun rememberSnackbarHostState(): SnackbarHostState {
    return remember { SnackbarHostState() }
}

@Composable
fun EditProfileContent(
    uiState: EditProfileUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onChangePhotoClick: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onStudentIdChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onRetryClick: () -> Unit,
    onDismissDiscardDialog: () -> Unit,
    onConfirmDiscard: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.showDiscardDialog) {
        AlertDialog(
            onDismissRequest = onDismissDiscardDialog,
            title = {
                Text(
                    text = stringResource(R.string.edit_profile_exit_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.edit_profile_exit_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDiscard,
                    colors = ButtonDefaults.buttonColors(containerColor = TemuBadgeLostText),
                    shape = TemuButtonShape
                ) {
                    Text(
                        text = stringResource(R.string.edit_profile_exit_dialog_confirm),
                        color = TemuWhite
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onDismissDiscardDialog,
                    shape = TemuButtonShape,
                    border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                ) {
                    Text(
                        text = stringResource(R.string.edit_profile_exit_dialog_cancel),
                        color = TemuBlue
                    )
                }
            },
            containerColor = TemuWhite,
            shape = TemuCardShape
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.edit_profile_title),
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TemuWhite,
                border = BorderStroke(TemuDimens.DividerThickness, TemuDivider)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding, vertical = TemuDimens.Spacing16)
                ) {
                    TemuButton(
                        text = if (uiState.isSaving) {
                            stringResource(R.string.edit_profile_btn_saving)
                        } else {
                            stringResource(R.string.edit_profile_btn_save)
                        },
                        onClick = onSaveClick,
                        enabled = uiState.canSave,
                        isLoading = uiState.isSaving,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = TemuWhite,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        when {
            uiState.isLoading && !uiState.isSaving -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TemuBlue)
                }
            }

            uiState.errorMessage != null && uiState.fullName.isEmpty() && uiState.email.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorStateView(
                        message = uiState.errorMessage,
                        onRetry = onRetryClick
                    )
                }
            }

            uiState.isEmpty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = stringResource(R.string.edit_profile_empty_title),
                        description = stringResource(R.string.edit_profile_empty_desc),
                        primaryButtonText = stringResource(R.string.btn_retry),
                        onPrimaryClick = onRetryClick
                    )
                }
            }

            else -> {
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(scrollState)
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                        .padding(top = TemuDimens.Spacing24, bottom = TemuDimens.Spacing32),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Bagian 1: Avatar Foto Profil + Tombol Ubah
                    Box(
                        modifier = Modifier.size(TemuDimens.EditProfileAvatarOuterSize),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.EditProfileAvatarSize)
                                .clip(CircleShape)
                                .background(TemuInputBg, CircleShape)
                                .border(TemuDimens.BorderThin, TemuBorder, CircleShape)
                                .clickable(onClick = onChangePhotoClick),
                            contentAlignment = Alignment.Center
                        ) {
                            val imageModel: Any? = uiState.selectedAvatarUri ?: uiState.currentAvatarUrl
                            if (imageModel != null) {
                                SubcomposeAsyncImage(
                                    model = imageModel,
                                    contentDescription = stringResource(R.string.edit_profile_cd_avatar),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    loading = {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = TemuBlue,
                                                modifier = Modifier.size(TemuDimens.IconSizeLarge),
                                                strokeWidth = TemuDimens.CircularProgressStroke
                                            )
                                        }
                                    },
                                    error = {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.ProfileAvatarIconSize)
                                        )
                                    }
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = stringResource(R.string.edit_profile_cd_avatar),
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.ProfileAvatarIconSize)
                                )
                            }
                        }

                        // Tombol Badge Kamera di pojok kanan bawah avatar
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(TemuDimens.EditProfileCameraBadgeSize)
                                .background(TemuBlue, CircleShape)
                                .border(TemuDimens.Spacing2, TemuWhite, CircleShape)
                                .clickable(onClick = onChangePhotoClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoCamera,
                                contentDescription = stringResource(R.string.edit_profile_cd_change_photo),
                                tint = TemuWhite,
                                modifier = Modifier.size(TemuDimens.ChipIconSize)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                    // Tombol Teks Ubah Foto Profil
                    Text(
                        text = stringResource(R.string.edit_profile_change_photo),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TemuBlue,
                        modifier = Modifier
                            .clip(TemuSmallButtonShape)
                            .clickable(onClick = onChangePhotoClick)
                            .padding(horizontal = TemuDimens.Spacing8, vertical = TemuDimens.Spacing4)
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                    // Bagian 2: Formulir Isian
                    // 1. Nama Lengkap (Wajib, latar putih kontras dari kolom terkunci)
                    TemuTextField(
                        value = uiState.fullName,
                        onValueChange = onFullNameChange,
                        label = stringResource(R.string.edit_profile_label_name),
                        badge = stringResource(R.string.edit_profile_badge_required),
                        placeholder = stringResource(R.string.edit_profile_placeholder_name),
                        errorMessage = uiState.fullNameError,
                        containerColor = TemuWhite,
                        containerElevation = TemuDimens.ElevationLow,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        )
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // 2. Nomor WhatsApp / HP (prefix +62 lewat TemuPhoneField, tanpa badge Terverifikasi palsu)
                    TemuPhoneField(
                        value = uiState.phone,
                        onValueChange = onPhoneChange,
                        label = stringResource(R.string.edit_profile_label_phone),
                        placeholder = stringResource(R.string.edit_profile_placeholder_phone_local),
                        hint = null,
                        errorMessage = uiState.phoneError,
                        containerColor = TemuWhite,
                        containerElevation = TemuDimens.ElevationLow
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // 3. Alamat Email (Hanya-baca / Dikunci, latar TemuInputBg datar)
                    TemuTextField(
                        value = uiState.email,
                        onValueChange = {},
                        label = stringResource(R.string.edit_profile_label_email),
                        placeholder = stringResource(R.string.edit_profile_placeholder_email),
                        enabled = false,
                        containerColor = TemuInputBg,
                        containerElevation = TemuDimens.ElevationNone,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = stringResource(R.string.edit_profile_cd_email_locked),
                                tint = TemuTextMuted,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // 4. Nomor Induk Mahasiswa (NIM — sesuai skema SQL user_private.student_id)
                    TemuTextField(
                        value = uiState.studentId,
                        onValueChange = onStudentIdChange,
                        label = stringResource(R.string.edit_profile_label_student_id),
                        placeholder = stringResource(R.string.edit_profile_placeholder_student_id),
                        errorMessage = uiState.studentIdError,
                        containerColor = TemuWhite,
                        containerElevation = TemuDimens.ElevationLow,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                tint = TemuBlue
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        )
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                    // 5. Banner Keamanan Data Pribadi
                    InfoBanner(
                        title = stringResource(R.string.edit_profile_banner_title),
                        description = stringResource(R.string.edit_profile_banner_desc),
                        icon = Icons.Outlined.VerifiedUser,
                        iconContainerColor = TemuReputationBg,
                        iconContainerShape = CircleShape
                    )
                }
            }
        }
    }
}

@Preview(name = "EditProfile - Loaded", showBackground = true)
@Composable
private fun EditProfileScreenLoadedPreview() {
    TemuinTheme {
        EditProfileContent(
            uiState = EditProfileUiState(
                initialFullName = "Aris M",
                initialPhone = "812-8821-5678",
                initialStudentId = "2006512345",
                email = "aris.m@gmail.com",
                fullName = "Aris M",
                phone = "812-8821-5678",
                studentId = "2006512345"
            ),
            snackbarHostState = rememberSnackbarHostState(),
            onBackClick = {},
            onChangePhotoClick = {},
            onFullNameChange = {},
            onPhoneChange = {},
            onStudentIdChange = {},
            onSaveClick = {},
            onRetryClick = {},
            onDismissDiscardDialog = {},
            onConfirmDiscard = {}
        )
    }
}

@Preview(name = "EditProfile - Modified & Can Save", showBackground = true)
@Composable
private fun EditProfileScreenModifiedPreview() {
    TemuinTheme {
        EditProfileContent(
            uiState = EditProfileUiState(
                initialFullName = "Aris M",
                initialPhone = "081288215678",
                initialStudentId = "2006512345",
                email = "aris.m@gmail.com",
                fullName = "Aris Munandar",
                phone = "081288215678",
                studentId = "2006512345"
            ),
            snackbarHostState = rememberSnackbarHostState(),
            onBackClick = {},
            onChangePhotoClick = {},
            onFullNameChange = {},
            onPhoneChange = {},
            onStudentIdChange = {},
            onSaveClick = {},
            onRetryClick = {},
            onDismissDiscardDialog = {},
            onConfirmDiscard = {}
        )
    }
}

@Preview(name = "EditProfile - Loading", showBackground = true)
@Composable
private fun EditProfileScreenLoadingPreview() {
    TemuinTheme {
        EditProfileContent(
            uiState = EditProfileUiState(isLoading = true),
            snackbarHostState = rememberSnackbarHostState(),
            onBackClick = {},
            onChangePhotoClick = {},
            onFullNameChange = {},
            onPhoneChange = {},
            onStudentIdChange = {},
            onSaveClick = {},
            onRetryClick = {},
            onDismissDiscardDialog = {},
            onConfirmDiscard = {}
        )
    }
}

@Preview(name = "EditProfile - Error", showBackground = true)
@Composable
private fun EditProfileScreenErrorPreview() {
    TemuinTheme {
        EditProfileContent(
            uiState = EditProfileUiState(
                errorMessage = "Gagal memuat profil. Silakan coba lagi."
            ),
            snackbarHostState = rememberSnackbarHostState(),
            onBackClick = {},
            onChangePhotoClick = {},
            onFullNameChange = {},
            onPhoneChange = {},
            onStudentIdChange = {},
            onSaveClick = {},
            onRetryClick = {},
            onDismissDiscardDialog = {},
            onConfirmDiscard = {}
        )
    }
}

@Preview(name = "EditProfile - Empty", showBackground = true)
@Composable
private fun EditProfileScreenEmptyPreview() {
    TemuinTheme {
        EditProfileContent(
            uiState = EditProfileUiState(isEmpty = true),
            snackbarHostState = rememberSnackbarHostState(),
            onBackClick = {},
            onChangePhotoClick = {},
            onFullNameChange = {},
            onPhoneChange = {},
            onStudentIdChange = {},
            onSaveClick = {},
            onRetryClick = {},
            onDismissDiscardDialog = {},
            onConfirmDiscard = {}
        )
    }
}

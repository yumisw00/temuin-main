package id.temuin.app.ui.report

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.ReportDraftPhoto
import id.temuin.app.ui.components.ReportFooterBar
import id.temuin.app.ui.components.ReportStepBar
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportTypePhotoScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportTypePhotoViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateNext: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Simpan URI sementara untuk pengambilan foto dari kamera
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.addPhoto(context, uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempCameraUri?.let { uri ->
                viewModel.addPhoto(context, uri)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val file = createTempImageFile(context)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    fun launchCamera() {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            val file = createTempImageFile(context)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    BackHandler {
        viewModel.onBackClick(onExitConfirmed = onNavigateBack)
    }

    ReportTypePhotoContent(
        modifier = modifier,
        uiState = uiState,
        onSelectType = viewModel::selectType,
        onAddPhotoClick = viewModel::onAddPhotoClick,
        onRemovePhoto = viewModel::removePhoto,
        onBackClick = { viewModel.onBackClick(onExitConfirmed = onNavigateBack) },
        onNextClick = onNavigateNext
    )

    if (uiState.showSourcePickerSheet) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissSourcePicker,
            sheetState = rememberModalBottomSheetState(),
            containerColor = TemuWhite
        ) {
            PhotoSourcePickerContent(
                onCameraSelected = {
                    viewModel.dismissSourcePicker()
                    launchCamera()
                },
                onGallerySelected = {
                    viewModel.dismissSourcePicker()
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )
        }
    }

    if (uiState.showExitDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissExitDialog,
            title = {
                Text(
                    text = stringResource(id = R.string.report_exit_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(id = R.string.report_exit_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmExit(onExitConfirmed = onNavigateBack) }
                ) {
                    Text(
                        text = stringResource(id = R.string.report_exit_dialog_confirm),
                        color = TemuBadgeLostText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissExitDialog) {
                    Text(
                        text = stringResource(id = R.string.report_exit_dialog_cancel),
                        color = TemuTextPrimary
                    )
                }
            },
            containerColor = TemuWhite,
            shape = TemuDialogShape
        )
    }
}

@Composable
fun ReportTypePhotoContent(
    modifier: Modifier = Modifier,
    uiState: ReportTypePhotoUiState,
    onSelectType: (String) -> Unit = {},
    onAddPhotoClick: () -> Unit = {},
    onRemovePhoto: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TemuTopBar(
                    title = stringResource(id = R.string.report_title),
                    onBackClick = onBackClick
                )
                ReportStepBar(
                    stepLabel = stringResource(id = R.string.report_step_1_title),
                    progress = 0.33f
                )
            }
        },
        bottomBar = {
            ReportFooterBar(
                backText = stringResource(id = R.string.report_btn_back),
                primaryText = stringResource(id = R.string.report_btn_next),
                onBackClick = onBackClick,
                onPrimaryClick = onNextClick,
                primaryEnabled = uiState.canProceed,
                primaryTrailingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }
            )
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = TemuDimens.Spacing16,
                    vertical = TemuDimens.Spacing12
                ),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing24)
        ) {
            // Seksi 1: Pilih Jenis Laporan
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
            ) {
                Text(
                    text = buildRequiredFieldLabel(stringResource(id = R.string.report_type_section)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                ) {
                    // Kartu "Saya Menemukan"
                    ReportTypeCard(
                        title = stringResource(id = R.string.report_type_found_title),
                        description = stringResource(id = R.string.report_type_found_desc),
                        icon = Icons.Outlined.VolunteerActivism,
                        isSelected = uiState.selectedType == "found",
                        onClick = { onSelectType("found") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    // Kartu "Saya Kehilangan"
                    ReportTypeCard(
                        title = stringResource(id = R.string.report_type_lost_title),
                        description = stringResource(id = R.string.report_type_lost_desc),
                        icon = Icons.Outlined.Search,
                        isSelected = uiState.selectedType == "lost",
                        onClick = { onSelectType("lost") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            // Seksi 2: Foto Bukti Barang (langsung di atas latar TemuBgLight sesuai desain)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)) {
                    Text(
                        text = buildRequiredFieldLabel(stringResource(id = R.string.report_photo_section)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )
                    Text(
                        text = stringResource(id = R.string.report_photo_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextMuted
                    )
                }

                // Tiga Slot Foto
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                ) {
                    for (index in 0 until 3) {
                        val photo = uiState.photos.getOrNull(index)
                        val isAddSlot = photo == null && index == uiState.photos.size

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(TemuDimens.PhotoSlotHeight)
                        ) {
                            when {
                                photo != null -> {
                                    PhotoThumbnailSlot(
                                        photo = photo,
                                        photoIndex = index + 1,
                                        onRemove = { onRemovePhoto(photo.id) }
                                    )
                                }
                                isAddSlot -> {
                                    AddPhotoSlot(
                                        isLoading = uiState.isCompressing,
                                        onClick = onAddPhotoClick
                                    )
                                }
                                else -> {
                                    EmptyPhotoSlot()
                                }
                            }
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuBadgeLostText
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportTypeCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderStroke = if (isSelected) {
        BorderStroke(TemuDimens.BorderFocused, TemuBlue)
    } else {
        BorderStroke(TemuDimens.BorderThin, TemuBorder.copy(alpha = 0.5f))
    }
    val iconBgColor = if (isSelected) TemuBlueLight else TemuInputBg
    val iconColor = if (isSelected) TemuBlue else TemuTextSecondary

    Card(
        modifier = modifier
            .clip(TemuCardShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow),
        border = borderStroke
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(TemuDimens.Spacing16),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.Spacing40)
                    .clip(TemuInputShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TemuTextPrimary
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TemuTextSecondary
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.IconSizeMedium)
                            .clip(CircleShape)
                            .background(TemuBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = TemuWhite,
                            modifier = Modifier.size(TemuDimens.SelectedCheckIconSize)
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.report_type_selected),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = TemuTextMuted,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                    Text(
                        text = stringResource(id = R.string.report_type_select),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuTextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoThumbnailSlot(
    photo: ReportDraftPhoto,
    photoIndex: Int,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(TemuInputShape)
            .border(
                width = TemuDimens.BorderThin,
                color = TemuBorder,
                shape = TemuInputShape
            )
    ) {
        AsyncImage(
            model = photo.uri,
            contentDescription = stringResource(id = R.string.cd_report_photo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(TemuDimens.Spacing6)
                .size(TemuDimens.Spacing28)
                .clip(CircleShape)
                .background(TemuBadgeLostText)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(id = R.string.report_photo_delete_cd, photoIndex),
                tint = TemuWhite,
                modifier = Modifier.size(TemuDimens.PhotoDeleteIconSize)
            )
        }
    }
}

@Composable
private fun AddPhotoSlot(
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(TemuInputShape)
            .background(TemuWhite)
            .drawBehind {
                val strokePx = TemuDimens.BorderThin.toPx()
                val dashPx = TemuDimens.DashedBorderDashLength.toPx()
                val gapPx = TemuDimens.DashedBorderGapLength.toPx()
                val radiusPx = TemuDimens.Spacing12.toPx()
                drawRoundRect(
                    color = TemuBlue,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(
                        width = strokePx,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f)
                    )
                )
            }
            .clickable(enabled = !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(TemuDimens.Spacing8),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(TemuDimens.IconSizeMedium),
                    color = TemuBlue,
                    strokeWidth = TemuDimens.Spacing2
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.Spacing36)
                        .clip(CircleShape)
                        .background(TemuBlueLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddAPhoto,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }
                Spacer(modifier = Modifier.height(TemuDimens.Spacing6))
                Text(
                    text = stringResource(id = R.string.report_photo_add),
                    style = MaterialTheme.typography.labelSmall,
                    color = TemuBlue,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(id = R.string.report_photo_add_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = TemuTextMuted,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun EmptyPhotoSlot() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(TemuInputShape)
            .background(TemuWhite)
            .drawBehind {
                val strokePx = TemuDimens.BorderThin.toPx()
                val dashPx = TemuDimens.DashedBorderDashLength.toPx()
                val gapPx = TemuDimens.DashedBorderGapLength.toPx()
                val radiusPx = TemuDimens.Spacing12.toPx()
                drawRoundRect(
                    color = TemuBorder,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(
                        width = strokePx,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f)
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(TemuDimens.Spacing8),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = null,
                tint = TemuTextMuted,
                modifier = Modifier.size(TemuDimens.IconSizeMedium)
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing6))
            Text(
                text = stringResource(id = R.string.report_photo_empty_slot),
                style = MaterialTheme.typography.labelSmall,
                color = TemuTextMuted,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun PhotoSourcePickerContent(
    onCameraSelected: () -> Unit,
    onGallerySelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TemuDimens.Spacing24, vertical = TemuDimens.Spacing16)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
    ) {
        Text(
            text = stringResource(id = R.string.report_photo_dialog_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TemuButtonShape)
                .clickable(onClick = onCameraSelected)
                .padding(TemuDimens.Spacing12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.Spacing40)
                    .clip(CircleShape)
                    .background(TemuBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    tint = TemuBlue
                )
            }
            Text(
                text = stringResource(id = R.string.report_photo_source_camera),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TemuTextPrimary
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TemuButtonShape)
                .clickable(onClick = onGallerySelected)
                .padding(TemuDimens.Spacing12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.Spacing40)
                    .clip(CircleShape)
                    .background(TemuBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    tint = TemuBlue
                )
            }
            Text(
                text = stringResource(id = R.string.report_photo_source_gallery),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TemuTextPrimary
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
    }
}

private fun createTempImageFile(context: Context): File {
    val storageDir = File(context.cacheDir, "photos").apply {
        if (!exists()) mkdirs()
    }
    return File.createTempFile("photo_", ".jpg", storageDir)
}

@Preview(name = "ReportTypePhoto - Menemukan Terpilih", showBackground = true)
@Composable
private fun ReportTypePhotoFoundPreview() {
    TemuinTheme {
        ReportTypePhotoContent(
            uiState = ReportTypePhotoUiState(
                selectedType = "found",
                canProceed = false
            )
        )
    }
}

@Preview(name = "ReportTypePhoto - Siap Lanjut", showBackground = true)
@Composable
private fun ReportTypePhotoReadyPreview() {
    TemuinTheme {
        ReportTypePhotoContent(
            uiState = ReportTypePhotoUiState(
                selectedType = "found",
                photos = listOf(
                    ReportDraftPhoto(uri = Uri.EMPTY)
                ),
                canProceed = true
            )
        )
    }
}

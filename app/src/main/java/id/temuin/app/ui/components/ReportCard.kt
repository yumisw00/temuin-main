package id.temuin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.ReportItem
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuScrimGradientEnd
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils

@Composable
fun ReportCard(
    item: ReportItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val isFinder = item.type == "found"
    val badge = when (item.status) {
        "completed" -> StatusBadgeVariant.SELESAI
        "processing" -> StatusBadgeVariant.MENUNGGU_VERIFIKASI
        else -> if (item.type == "lost") StatusBadgeVariant.HILANG else StatusBadgeVariant.DITEMUKAN
    }

    if (compact) {
        CompactReportCard(
            title = item.title,
            location = item.locationName,
            timeAgo = TimeUtils.formatRelativeTime(item.eventAt),
            badgeVariant = badge,
            isFinder = isFinder,
            photoUrl = item.primaryPhotoUrl,
            onClick = onClick,
            modifier = modifier
        )
    } else {
        ReportCard(
            title = item.title,
            location = item.locationName,
            timeAgo = TimeUtils.formatRelativeTime(item.eventAt),
            badgeVariant = badge,
            reporterName = item.reporterName.ifBlank { stringResource(id = R.string.report_anonymous) },
            isFinder = isFinder,
            photoUrl = item.primaryPhotoUrl,
            onDetailClick = onClick,
            modifier = modifier
        )
    }
}

@Composable
fun ReportCard(
    title: String,
    location: String,
    timeAgo: String,
    badgeVariant: StatusBadgeVariant,
    reporterName: String,
    modifier: Modifier = Modifier,
    isFinder: Boolean = false,
    photoUrl: String? = null,
    showThumbnailStatusOverlay: Boolean = true,
    onDetailClick: () -> Unit = {}
) {
    val overlayLabelRes = when (badgeVariant) {
        StatusBadgeVariant.HILANG -> R.string.status_overlay_hilang
        StatusBadgeVariant.DITEMUKAN -> R.string.status_overlay_ditemukan
        StatusBadgeVariant.MENUNGGU_VERIFIKASI -> R.string.status_overlay_verifikasi
        StatusBadgeVariant.SELESAI -> R.string.status_overlay_selesai
        StatusBadgeVariant.DIPROSES -> R.string.status_overlay_diproses
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onDetailClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(
            containerColor = TemuWhite
        ),
        border = BorderStroke(
            width = TemuDimens.BorderThin,
            color = TemuBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = TemuDimens.ElevationNone
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.ReportCardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kotak Foto Laporan + Overlay label status di bagian bawah foto
            Box(
                modifier = Modifier
                    .size(TemuDimens.ReportCardImageSize)
                    .clip(TemuInputShape)
            ) {
                ReportThumbnailImage(
                    photoUrl = photoUrl,
                    imageSize = TemuDimens.ReportCardImageSize
                )

                if (showThumbnailStatusOverlay) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, TemuScrimGradientEnd)
                                )
                            )
                            .padding(
                                horizontal = TemuDimens.Spacing6,
                                vertical = TemuDimens.Spacing4
                            ),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = stringResource(id = overlayLabelRes),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuWhite,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

            // Kolom Konten Teks & Aksi
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(TemuDimens.ReportCardImageSize),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Baris Atas: Judul & Lencana Status Pil
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    StatusBadge(variant = badgeVariant)
                }

                // Baris Tengah: Lokasi & Waktu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Place,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.Spacing14),
                        tint = TemuTextSecondary
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                    Text(
                        text = location,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = stringResource(id = R.string.detail_separator_dot),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary
                    )
                    Text(
                        text = timeAgo,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary,
                        maxLines = 1
                    )
                }

                // Baris Bawah: Pengunggah / Penemu & Tombol Detail
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.BadgeDotSize)
                                .background(
                                    color = if (isFinder) TemuBlue else TemuSuccess,
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                        Text(
                            text = stringResource(
                                id = if (isFinder) R.string.card_by_finder else R.string.card_by_reporter,
                                reporterName
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onDetailClick,
                        modifier = Modifier.height(TemuDimens.ReportCardDetailButtonHeight),
                        shape = TemuSmallButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TemuBlue,
                            contentColor = TemuWhite
                        ),
                        contentPadding = PaddingValues(
                            horizontal = TemuDimens.Spacing14,
                            vertical = TemuDimens.ElevationNone
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = TemuDimens.ElevationNone)
                    ) {
                        Text(
                            text = stringResource(id = R.string.card_detail),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactReportCard(
    title: String,
    location: String,
    timeAgo: String,
    badgeVariant: StatusBadgeVariant,
    isFinder: Boolean,
    photoUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pinTint = if (isFinder) TemuBadgeFoundText else TemuBadgeLostText

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        border = BorderStroke(TemuDimens.BorderThin, TemuBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationNone)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.ReportCardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.CompactReportImageSize)
                    .clip(TemuInputShape)
            ) {
                ReportThumbnailImage(
                    photoUrl = photoUrl,
                    imageSize = TemuDimens.CompactReportImageSize
                )

                StatusBadge(
                    variant = badgeVariant,
                    showDot = !isFinder,
                    leadingIcon = if (isFinder) Icons.Outlined.CheckCircle else null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(TemuDimens.Spacing6)
                )
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Place,
                        contentDescription = null,
                        tint = pinTint,
                        modifier = Modifier.size(TemuDimens.IconSizeSmall)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                    Text(
                        text = location,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.Spacing14)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = timeAgo,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TemuTextMuted,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportThumbnailImage(
    photoUrl: String?,
    imageSize: Dp
) {
    if (photoUrl != null) {
        SubcomposeAsyncImage(
            model = photoUrl,
            contentDescription = stringResource(id = R.string.cd_report_photo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = { ReportPhotoPlaceholder(imageSize = imageSize) },
            error = { ReportPhotoPlaceholder(imageSize = imageSize) }
        )
    } else {
        ReportPhotoPlaceholder(imageSize = imageSize)
    }
}

@Composable
private fun ReportPhotoPlaceholder(imageSize: Dp = TemuDimens.ReportCardImageSize) {
    Box(
        modifier = Modifier
            .size(imageSize)
            .clip(TemuInputShape)
            .background(color = TemuInputBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            modifier = Modifier.size(TemuDimens.AuthHeroIconSize),
            tint = TemuTextMuted
        )
    }
}

@Preview(name = "ReportCard - Hilang", showBackground = true)
@Composable
private fun ReportCardLostPreview() {
    TemuinTheme {
        Box(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            ReportCard(
                title = "Dompet Kulit Bifold",
                location = "Gedung A, Lt. 2",
                timeAgo = "2 jam lalu",
                badgeVariant = StatusBadgeVariant.HILANG,
                reporterName = "Daniswara",
                isFinder = false
            )
        }
    }
}

@Preview(name = "ReportCard - Ditemukan", showBackground = true)
@Composable
private fun ReportCardFoundPreview() {
    TemuinTheme {
        Box(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            ReportCard(
                title = "KTM Mahasiswa (NIM 210...)",
                location = "Kantin Pusat",
                timeAgo = "Kemarin",
                badgeVariant = StatusBadgeVariant.DITEMUKAN,
                reporterName = "Satpam B",
                isFinder = true
            )
        }
    }
}

@Preview(name = "ReportCard - Compact Jelajah", showBackground = true)
@Composable
private fun ReportCardCompactPreview() {
    TemuinTheme {
        Box(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            CompactReportCard(
                title = "Dompet Kulit Bifold Cokelat",
                location = "Lobby Gedung Utama Rektorat",
                timeAgo = "25 Menit lalu",
                badgeVariant = StatusBadgeVariant.HILANG,
                isFinder = false,
                photoUrl = null,
                onClick = {}
            )
        }
    }
}

package id.temuin.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuLogoutIconBg
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

/**
 * Layar 43: Dialog Keluar Akun [dialog]
 * Ditampilkan dari Layar 37 (Profil Saya) saat pengguna memilih tombol Keluar Akun.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogoutDialog(
    isLoading: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = {
            if (!isLoading) {
                onDismiss()
            }
        },
        sheetState = sheetState,
        containerColor = TemuWhite,
        shape = TemuBottomSheetShape,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(TemuDimens.DragHandleWidth)
                    .height(TemuDimens.DragHandleHeight)
                    .background(TemuBorder, CircleShape)
            )
        },
        modifier = modifier
    ) {
        LogoutDialogContent(
            isLoading = isLoading,
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun LogoutDialogContent(
    isLoading: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
            .padding(bottom = TemuDimens.Spacing24)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Lingkaran ikon keluar warna merah muda
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(TemuLogoutIconBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = stringResource(R.string.logout_dialog_cd_icon),
                tint = TemuBadgeLostText,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        Text(
            text = stringResource(R.string.logout_dialog_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

        Text(
            text = stringResource(R.string.logout_dialog_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TemuTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = TemuDimens.Spacing16)
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Tombol Utama Merah: Keluar dari Akun
        Button(
            onClick = onConfirm,
            enabled = !isLoading,
            shape = TemuButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = TemuBadgeLostText,
                contentColor = TemuWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(TemuDimens.ButtonHeight)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = TemuWhite,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium),
                    strokeWidth = 2.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    Text(
                        text = stringResource(R.string.logout_dialog_btn_confirm),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

        // Tombol Sekunder: Batal
        Button(
            onClick = onDismiss,
            enabled = !isLoading,
            shape = TemuButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = TemuInputBg,
                contentColor = TemuTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(TemuDimens.ButtonHeight)
        ) {
            Text(
                text = stringResource(R.string.logout_dialog_btn_cancel),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

        // Teks penutup aman
        Text(
            text = stringResource(R.string.logout_dialog_footer),
            style = MaterialTheme.typography.bodySmall,
            color = TemuTextMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LogoutDialogPreview() {
    TemuinTheme {
        Surface(color = TemuWhite) {
            LogoutDialogContent(
                isLoading = false,
                onConfirm = {},
                onDismiss = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LogoutDialogLoadingPreview() {
    TemuinTheme {
        Surface(color = TemuWhite) {
            LogoutDialogContent(
                isLoading = true,
                onConfirm = {},
                onDismiss = {}
            )
        }
    }
}

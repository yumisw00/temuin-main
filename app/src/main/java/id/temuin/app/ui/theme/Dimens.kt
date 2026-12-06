package id.temuin.app.ui.theme

import androidx.compose.ui.unit.dp

// ==========================================
// DIMENSI DAN JARAK SPESIFIK TEMU.IN
// Diukur langsung dari figma / design preview 02_masuk.png
// ==========================================
object TemuDimens {
    // Spacing Dasar
    val Spacing2 = 2.dp
    val Spacing4 = 4.dp
    val Spacing6 = 6.dp
    val Spacing8 = 8.dp
    val Spacing10 = 10.dp
    val Spacing12 = 12.dp
    val Spacing14 = 14.dp
    val Spacing16 = 16.dp
    val Spacing20 = 20.dp
    val Spacing24 = 24.dp
    val Spacing28 = 28.dp
    val Spacing32 = 32.dp
    val Spacing36 = 36.dp
    val Spacing40 = 40.dp
    val Spacing48 = 48.dp

    // Layar
    val ScreenHorizontalPadding = 24.dp
    val ScreenTopPadding = 48.dp
    val ScreenBottomPadding = 32.dp

    // Komponen Tombol & Input
    val ButtonHeight = 52.dp
    val InputHeight = 52.dp
    val IconSizeSmall = 16.dp
    val IconSizeMedium = 20.dp
    val IconSizeLarge = 24.dp

    // Garis & Pembatas
    val BorderThin = 1.dp
    val BorderFocused = 1.5.dp
    val DividerThickness = 1.dp
    val StrokeThin = 1.dp

    // Bottom Sheet / Card Header Drag Handle
    val DragHandleWidth = 40.dp
    val DragHandleHeight = 4.dp

    // OTP Input (04_otp_daftar)
    val OtpBoxWidth = 48.dp
    val OtpBoxHeight = 56.dp
    val OtpDotSize = 6.dp
    val OtpCursorHeight = 22.dp
    val OtpCursorWidth = 2.dp

    // Chip (17_filter_sheet, 12_beranda)
    val ChipHeight = 38.dp
    val ChipIconSize = 18.dp
    val ChipPaddingHorizontal = 14.dp
    val ChipPaddingVertical = 8.dp

    // Lencana Status (12_beranda)
    val BadgePaddingHorizontal = 8.dp
    val BadgePaddingVertical = 4.dp

    // Segmented Control (17_filter_sheet)
    val SegmentedControlHeight = 46.dp
    val SegmentedControlPadding = 4.dp
    val SegmentedDotSize = 8.dp

    // Kartu Laporan (ReportCard di 12_beranda & 13_jelajah)
    val ReportCardPadding = 12.dp
    val ReportCardImageSize = 88.dp
    val CompactReportImageSize = 96.dp
    val VerticalCardPhotoHeight = 190.dp
    val ReportCardDetailButtonHeight = 32.dp
    val BadgeDotSize = 6.dp

    // Jelajah, Pencarian & Detail Barang (12–19)
    val SearchBarHeight = 48.dp
    val IconButtonSize = 40.dp
    val SmallAvatarSize = 32.dp
    val MediumAvatarSize = 48.dp
    val EmptyIconOuterSize = 80.dp
    val EmptyIconSize = 40.dp
    val DetailPhotoHeight = 260.dp
    val DetailMapHeight = 148.dp
    val PagerDotHeight = 6.dp
    val PagerDotActiveWidth = 18.dp
    val RadarIconBoxSize = 44.dp

    // Kategori (CategoryTile di 12_beranda)
    val CategoryTileHeight = 104.dp
    val CategoryTileIconBoxSize = 44.dp
    val CategoryTileIconSize = 22.dp

    // Navigasi (TemuTopBar & TemuBottomNav)
    val TopBarHeight = 56.dp
    val BottomNavHeight = 64.dp
    val BottomNavFabSize = 52.dp
    val BottomNavFabIconSize = 28.dp
    val BottomNavFabProtrusion = 16.dp
    val BottomNavDotSize = 8.dp

    // Wordmark & Logo
    val LogoContainerSize = 40.dp
    val LogoPinSize = 20.dp
    val SplashLogoBoxSize = 104.dp
    val SplashLogoPadding = 12.dp

    // Checkbox & Indikator Form Auth
    val CheckboxSize = 20.dp
    val StrengthBarHeight = 6.dp

    // Ilustrasi Hero Auth (04, 05, 06, 07)
    val AuthHeroOuterSize = 84.dp
    val AuthHeroInnerSize = 60.dp
    val AuthHeroSquareSize = 72.dp
    val AuthHeroIconSize = 28.dp
    val AuthHeroBadgeSize = 26.dp
    val AuthHeroBadgeIconSize = 16.dp

    // Info Banner
    val BannerPadding = 16.dp
    val BannerIconBoxSize = 36.dp

    // Alur Buat Laporan (20–24)
    val StepProgressHeight = 6.dp
    val PhotoSlotHeight = 112.dp
    val PhotoDeleteIconSize = 14.dp
    val SelectedCheckIconSize = 12.dp
    val DashedBorderDashLength = 6.dp
    val DashedBorderGapLength = 4.dp
    val ReportDescFieldHeight = 124.dp
    val ReportQuestionFieldHeight = 104.dp
    val ReportSuccessCheckOuterSize = 96.dp
    val ReportSuccessCheckInnerSize = 68.dp
    val ReportSuccessCheckIconSize = 36.dp
    val ReportSuccessAccentBarHeight = 4.dp
    val ReportSuccessThumbSize = 68.dp

    // Alur Klaim, Kelola Laporan & QR (25–30)
    val IconSizeXSmall = 14.dp
    val IconSizeMediumLarge = 22.dp
    val DotSizeSmall = 8.dp
    val DotSizeMedium = 10.dp
    val CircularProgressStroke = 2.dp
    val ClaimThumbSize = 80.dp
    val ClaimThumbSmallSize = 60.dp
    val ClaimEvidenceThumbSize = 64.dp
    val ClaimAnswerFieldHeight = 112.dp
    val ClaimUploadBoxHeight = 140.dp
    val ClaimAvatarSize = 44.dp
    val ClaimActionButtonHeight = 46.dp
    val StepperCircleSize = 30.dp
    val StepperLineWidth = 2.dp
    val StepperLineHeight = 46.dp
    val QrCodeSize = 200.dp
    val QrCenterLogoSize = 40.dp
    val QrViewfinderSize = 248.dp
    val QrCornerRadius = 24.dp
    val QrCornerBracketLength = 34.dp
    val QrCornerStrokeWidth = 4.dp
    val QrWatermarkIconSize = 64.dp
    val ManagePhotoThumbHeight = 88.dp
    val HandoverHeroSize = 72.dp
    val HandoverHeroIconSize = 32.dp
    val HandoverHeroBadgeSize = 24.dp
    val HandoverStarSize = 36.dp
    val HandoverCommentHeight = 100.dp
    val EvidencePreviewImageHeight = 320.dp
    val ScanThumbSize = 52.dp
    val ScanRefreshButtonSize = 44.dp
    val ScanLineHeight = 2.dp

    // Alur Chat, Profil Pengguna & Laporkan (31–36)
    val ChatHeaderIconSize = 44.dp
    val ChatAvatarSize = 48.dp
    val ChatHeaderAvatarSize = 38.dp
    val ChatBubbleAvatarSize = 28.dp
    val ChatBubbleMaxWidth = 280.dp
    val ChatMediaHeight = 160.dp
    val ChatMapPreviewHeight = 96.dp
    val ChatPreviewThumbSize = 36.dp
    val ChatUnreadBadgeSize = 22.dp
    val ChatTabBadgeSize = 18.dp
    val ChatDetailButtonHeight = 32.dp
    val ChatLockedIconBoxSize = 36.dp
    val ChatSendButtonSize = 44.dp
    val ChatVerifiedBadgeSize = 16.dp
    val UserMenuAvatarSize = 54.dp
    val UserMenuVerifiedBadgeSize = 18.dp
    val UserMenuIconBoxSize = 44.dp
    val UserProfileAvatarSize = 72.dp
    val UserProfileVerifiedBadgeSize = 22.dp
    val RatingBarHeight = 6.dp
    val RatingStarLabelWidth = 24.dp
    val RatingCountWidth = 20.dp
    val RatingDividerHeight = 64.dp
    val ReportReasonRadioSize = 20.dp
    val ReportReasonRadioInnerSize = 8.dp
    val ReportDetailsFieldHeight = 112.dp

    // Alur Profil, Riwayat, Verifikasi Identitas & Keamanan (37–44)
    val ProfileDecorLargeSize = 100.dp
    val ProfileDecorSmallSize = 80.dp
    val ProfileAvatarSize = 96.dp
    val ProfileAvatarIconSize = 48.dp
    val ProfileReputationIconSize = 42.dp
    val ProfileMenuIconBoxSize = 38.dp
    val EditProfileAvatarOuterSize = 108.dp
    val EditProfileAvatarSize = 100.dp
    val EditProfileCameraBadgeSize = 34.dp
    val IdentityStatusIconSize = 48.dp
    val IdentityStatusInnerIconSize = 26.dp
    val IdentityDocThumbSize = 46.dp
    val IdentityAvatarSize = 46.dp
    val IdentityUploadThumbSize = 50.dp
    val IdentityUploadBtnHeight = 34.dp
    val HistoryThumbSize = 76.dp
    val HistoryActionBtnHeight = 36.dp
    val HistoryArchiveBtnSize = 36.dp
    val HistoryTabBadgeMinSize = 20.dp
    val SecuritySectionIconBoxSize = 36.dp

    // Elevation / Shadow
    val ElevationNone = 0.dp
    val ElevationLow = 2.dp
    val ElevationCard = 4.dp
    val ElevationBottomBar = 8.dp
}

val StrokeThin = TemuDimens.StrokeThin


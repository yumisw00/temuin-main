package id.temuin.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ==========================================
// RADIUS KOMPONEN SPESIFIK TEMU.IN
// Diukur langsung dari figma / design preview
// ==========================================
val TemuButtonShape = RoundedCornerShape(12.dp)          // Tombol utama & Google (48-52dp tinggi)
val TemuSmallButtonShape = RoundedCornerShape(8.dp)      // Tombol kompak (Detail, Chat di kartu)
val TemuInputShape = RoundedCornerShape(12.dp)           // Kotak input email, kata sandi, tanggal
val TemuOtpShape = RoundedCornerShape(12.dp)             // Kotak 6 digit OTP (04_otp_daftar)
val TemuCardShape = RoundedCornerShape(16.dp)            // Kartu laporan barang & tile kategori (12_beranda)
val TemuCategoryShape = RoundedCornerShape(16.dp)        // Tile kategori di beranda
val TemuChipShape = RoundedCornerShape(50)               // Pill shape untuk chips filter & tab segmented
val TemuBadgeShape = RoundedCornerShape(6.dp)            // Status badge (Hilang, Ditemukan, Menunggu, Selesai)
val TemuBannerShape = RoundedCornerShape(14.dp)          // Kartu info/keamanan (02_masuk, 04_otp, 17_filter)
val TemuBannerIconShape = RoundedCornerShape(10.dp)      // Wadah ikon di dalam InfoBanner
val TemuCheckboxShape = RoundedCornerShape(5.dp)         // Kotak checkbox kustom (02_masuk, 03_daftar)
val TemuSplashLogoShape = RoundedCornerShape(26.dp)      // Bingkai putih logo pada layar Splash (01_splash)
val TemuBottomSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp) // Sheet filter & modal masuk
val TemuDialogShape = RoundedCornerShape(20.dp)          // Dialog konfirmasi / alert
val TemuScanCardShape = RoundedCornerShape(24.dp)        // Kartu bawah gelap pada layar Pindai QR (29_scan_qr)
val TemuBubbleIncomingShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp)
val TemuBubbleOutgoingShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 16.dp)
val TemuFabShape = CircleShape                           // Tombol tengah Lapor (+) di bottom nav

// ==========================================
// STANDAR SHAPES MATERIAL 3
// ==========================================
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

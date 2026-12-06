# temu.in (Android)

Aplikasi komunitas untuk melapor dan mencari barang hilang/temuan di lingkungan kampus.
Bahasa antarmuka: Indonesia. Desain sumber: Figma (lihat folder `design/` atau link yang saya berikan).

## Stack
- Kotlin, Jetpack Compose, Material 3
- minSdk 26, targetSdk/compileSdk = terbaru yang stabil
- Navigation Compose (rute bertipe/type-safe)
- Hilt untuk dependency injection
- supabase-kt (auth-kt, postgrest-kt, storage-kt, realtime-kt) + Ktor engine OkHttp
- kotlinx.serialization untuk model data
- Coil untuk gambar
- Dependensi dikelola lewat `gradle/libs.versions.toml` (version catalog). Jangan tulis versi langsung di build.gradle.kts.

## Package dan struktur
Package dasar: `id.temuin.app` (jangan pakai `in.` karena `in` adalah keyword Kotlin).

```
app/src/main/java/id/temuin/app/
  TemuApp.kt                 // @HiltAndroidApp
  MainActivity.kt
  navigation/                // NavGraph, Routes
  di/                        // modul Hilt (Supabase client, repository)
  data/
    remote/                  // akses Supabase
    model/                   // data class @Serializable (mengikuti skema SQL)
    repository/              // interface + implementasi
  ui/
    theme/                   // Color, Type, Shape, Theme (SATU-SATUNYA sumber gaya)
    components/              // komponen dipakai ulang
    <fitur>/                 // auth, permission, home, explore, report, claim, chat, profile, settings, notification, common
      <Nama>Screen.kt
      <Nama>ViewModel.kt
      <Nama>UiState.kt
```

## Aturan wajib
1. Satu layar = satu `Screen` + satu `ViewModel` + satu `UiState` + minimal satu `@Preview`.
2. Composable layar menerima state dan lambda event. Tidak memanggil repository langsung.
3. State memakai `StateFlow` di ViewModel dan `collectAsStateWithLifecycle()` di UI.
4. Setiap UiState punya kondisi: loading, error, kosong, dan sukses.
5. Warna, font, radius, dan spasi HANYA dari `ui/theme`. Dilarang hardcode hex atau angka dp berulang di layar.
6. Komponen yang muncul di lebih dari satu layar masuk ke `ui/components`.
7. Semua teks tampil ke pengguna ada di `res/values/strings.xml` (Bahasa Indonesia). Jangan hardcode string di Composable.
8. Tidak ada logika bisnis di Composable. Validasi dan aturan ada di ViewModel atau use case.
9. Kode asinkron memakai coroutine. Tidak ada `GlobalScope`, tidak ada `runBlocking` di kode produksi.
10. Nama file Kotlin sama dengan nama kelas/fungsi utama di dalamnya.

## Supabase dan keamanan
- Kunci diambil dari `local.properties` (`SUPABASE_URL`, `SUPABASE_ANON_KEY`) lalu diekspos lewat `BuildConfig`. File itu TIDAK boleh di-commit.
- Kunci di `local.properties` bernama `SUPABASE_ANON_KEY` tetapi berisi publishable key (`sb_publishable_...`). Jangan pernah memakai secret key.
- Hanya pakai anon / publishable key di aplikasi. DILARANG memakai atau menyebut `service_role` key / secret key di kode Android.
- Keamanan data bergantung pada RLS di database, bukan pada pengecekan di aplikasi. Jangan mengandalkan penyembunyian tombol sebagai pengaman.
- Skema database ada di folder `/sql` (`001_core_schema.sql` dan `001b_password_recovery.sql`). Itu satu-satunya sumber kebenaran struktur tabel. Dilarang menebak nama tabel atau kolom di luar file SQL.
- Status klaim dan laporan HANYA diubah lewat fungsi RPC, bukan update langsung dari aplikasi.
- UUID laporan dan klaim dibuat di sisi klien (karena path Storage foto/bukti memuat id laporan/klaim sebelum data di-insert).
- Auth: email + kata sandi, OTP dan reset kata sandi ditangani Supabase Auth. Tidak ada tabel OTP buatan sendiri.
- Foto diunggah ke Supabase Storage, bukan disimpan sebagai base64.

## Fungsi RPC
Perubahan status klaim, laporan, dan serah terima HANYA melalui RPC (`supabase.postgrest.rpc(...)`):
- `decide_claim(p_claim_id, p_approve, p_reason)`: Pemilik laporan menyetujui atau menolak klaim. Jika disetujui, klaim pending lain otomatis ditolak, status laporan jadi `processing`, dan percakapan (`conversations`) dibuat.
- `cancel_claim(p_claim_id)`: Pengklaim membatalkan klaim miliknya. Jika klaim sebelumnya `approved`, status laporan kembali ke `active` dan token serah terima kedaluwarsa.
- `cancel_report(p_report_id)`: Pemilik laporan membatalkan laporannya (hanya jika masih `active`). Semua klaim pending otomatis ditolak.
- `create_handover_token(p_claim_id)`: Pemilik laporan membuat token QR serah terima (berlaku 10 menit). Mengembalikan `{token, expires_at}`.
- `confirm_handover(p_token)`: Pengklaim memindai token QR. Menyelesaikan serah terima, status klaim dan laporan jadi `completed`, mengembalikan `claim_id`.

### Kode galat RPC
Tangani kode galat berikut di aplikasi:
- `not_allowed`: Aksi tidak diizinkan untuk pengguna saat ini (bukan pemilik laporan/klaim yang sah).
- `claim_not_pending`: Klaim bukan berstatus `pending` saat diputuskan.
- `report_not_active`: Laporan bukan berstatus `active` saat klaim disetujui.
- `claim_not_approved`: Klaim belum berstatus `approved` saat membuat token serah terima.
- `invalid_token`: Token QR tidak valid atau tidak ditemukan.
- `token_expired`: Token QR sudah kedaluwarsa (> 10 menit).
- `handover_not_pending`: Status serah terima atau klaim tidak valid untuk diselesaikan.
- `report_not_cancellable`: Laporan tidak dapat dibatalkan (bukan berstatus `active`).

## Konvensi Storage Bucket
Segmen path memuat identitas yang divalidasi oleh kebijakan RLS Storage (bagian 8 SQL):
- `avatars`: `<user_id>/<nama_file>` (publik)
- `report-photos`: `<user_id>/<report_id>/<nama_file>` (publik)
- `claim-evidence`: `<user_id_pengklaim>/<claim_id>/<nama_file>` (privat)
- `chat-media`: `<conversation_id>/<user_id_pengirim>/<nama_file>` (privat)
- `identity-docs`: `<user_id>/<nama_file>` (privat)

## Cara kerja
- Daftar layar, rute, dan data per tahap ada di SCREENS.md. Kerjakan hanya layar pada tahap aktif.
- Kerjakan satu tahap/fitur per sesi. Baca `ROADMAP` di bawah untuk tahap aktif.
- Jangan membuat layar di luar tahap aktif.
- Data contoh (dummy) hanya untuk `@Preview`, jangan dibawa ke kode produksi.
- Setelah perubahan, pastikan proyek bisa build (`./gradlew assembleDebug`) sebelum menyatakan selesai.
- Jangan mengubah file di `/sql`. Jika skema perlu diubah, usulkan perubahan SQL baru dan tunggu persetujuan.
- Kalau desain tidak jelas atau saling bertentangan, tanyakan. Jangan menebak.
- Commit kecil dan sering, satu fitur satu commit.

## Catatan desain yang diketahui
- Bottom nav: Beranda, Jelajah, Lapor (tombol tengah menonjol), Chat, Profil. Notifikasi dibuka dari ikon lonceng, bukan dari bottom nav.
- Alur Buat Laporan: Langkah 1 Jenis & Foto, Langkah 2 Detail, Langkah 3 Validasi. Label di Figma masih salah ("Langkah 2 dari 3" dobel). Ikuti urutan ini, bukan label di Figma.
- Perbaiki typo dari desain: "Kliam" menjadi "Klaim", "Status Klam" menjadi "Status Klaim", "Dompe STNK" menjadi "Dompet STNK".
- Frame Chat ada dua dan identik. Cukup satu layar.

## ROADMAP
- Tahap 0: Fondasi proyek (SELESAI)
- Tahap 1: Design system + ComponentGallery (AKTIF)
- Tahap 2: Onboarding, Auth, Pemulihan sandi, Izin
- Tahap 3: Kerangka utama + Jelajah + Detail Barang
- Tahap 4: Buat Laporan
- Tahap 5: Klaim, Kelola Laporan, QR
- Tahap 6: Chat
- Tahap 7: Profil & Pengaturan
- Tahap 8: Peta, FCM, offline, Google login, layar tambahan
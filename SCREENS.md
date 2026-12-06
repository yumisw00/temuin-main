# SCREENS.md - Daftar layar temu.in

Pegangan untuk Claude Code. Baca bersama `CLAUDE.md`. Kerjakan HANYA layar pada tahap yang aktif.

## Konvensi
- Package dasar: `id.temuin.app`. Semua file layar ada di `ui/<fitur>/`.
- Satu layar = `<Nama>Screen.kt` + `<Nama>ViewModel.kt` + `<Nama>UiState.kt` + `@Preview`.
- Rute didefinisikan di `navigation/Routes.kt` (type-safe). Kolom "Rute" di bawah adalah nama rute yang dipakai.
- Gambar desain ada di `design/<folder>/NN_nama.png`. Nomor `NN` di tabel = nomor file.
- Bottom nav (5 tab): Beranda, Jelajah, Lapor (tombol tengah menonjol), Chat, Profil. Notifikasi dibuka dari ikon lonceng.
- Layar bertanda **[sheet]** atau **[dialog]** bukan rute penuh: ditampilkan dari layar induk lewat state.

## Skema Database
Skema database sudah final berdasarkan `sql/001_core_schema.sql` dan `sql/001b_password_recovery.sql`.
- Tabel resmi: `profiles`, `user_private`, `categories`, `reports`, `report_photos`, `report_questions`, `report_answer_keys`, `claims`, `claim_answers`, `claim_evidence`, `handovers`, `reviews`, `conversations`, `messages`, `user_blocks`, `user_reports`, `notifications`, `device_tokens`, `identity_verifications`.
- Dilarang menebak nama tabel atau kolom di luar file SQL.
- Nomor HP (`phone`) dan NIM (`student_id`) ada di tabel `user_private`, BUKAN di `profiles` (privat, hanya pemilik yang bisa membaca).
- Status klaim dan laporan HANYA diubah lewat fungsi RPC, bukan update langsung dari aplikasi.
- UUID laporan dan klaim dibuat di sisi klien (karena path Storage foto/bukti memuat id laporan/klaim sebelum disimpan).
- Kunci Supabase di `local.properties` bernama `SUPABASE_ANON_KEY` tetapi berisi publishable key (`sb_publishable_...`). Dilarang memakai secret key.

## Fungsi RPC
Perubahan status klaim, laporan, dan serah terima HANYA melalui RPC (`supabase.postgrest.rpc(...)`):
- `decide_claim(p_claim_id, p_approve, p_reason)`: Pemilik laporan menyetujui atau menolak klaim. Jika disetujui, klaim pending lain otomatis ditolak, status laporan jadi `processing`, dan percakapan (`conversations`) dibuat.
- `cancel_claim(p_claim_id)`: Pengklaim membatalkan klaim miliknya. Jika klaim sebelumnya `approved`, status laporan kembali ke `active` dan token serah terima kedaluwarsa.
- `cancel_report(p_report_id)`: Pemilik laporan membatalkan laporannya (hanya jika masih `active`). Semua klaim pending otomatis ditolak.
- `create_handover_token(p_claim_id)`: Pemilik laporan membuat token QR serah terima (berlaku 10 menit). Mengembalikan `{token, expires_at}`.
- `confirm_handover(p_token)`: Pengklaim memindai token QR. Menyelesaikan serah terima, status klaim dan laporan jadi `completed`, mengembalikan `claim_id`.

### Kode Galat RPC
Tangani kode galat berikut di aplikasi:
- `not_allowed`: Aksi tidak diizinkan untuk pengguna saat ini (bukan pemilik laporan/klaim yang sah).
- `claim_not_pending`: Klaim bukan berstatus `pending` saat diputuskan.
- `report_not_active`: Laporan bukan berstatus `active` saat klaim disetujui.
- `claim_not_approved`: Klaim belum berstatus `approved` saat membuat token serah terima.
- `invalid_token`: Token QR tidak valid atau tidak ditemukan.
- `token_expired`: Token QR sudah kedaluwarsa (> 10 menit).
- `handover_not_pending`: Status serah terima atau klaim tidak valid untuk diselesaikan.
- `report_not_cancellable`: Laporan tidak dapat dibatalkan (bukan berstatus `active`).

## Rute dan daftar layar

### Tahap 2: Auth, Izin, Sistem
| No | Layar | File Kotlin | Rute | Data |
|---|---|---|---|---|
| 01 | Splash | `ui/auth/SplashScreen` | `splash` | Cek sesi Supabase Auth, lalu arahkan ke `login` atau `home` |
| 02 | Masuk | `ui/auth/LoginScreen` | `login` | `auth.users` (email + sandi). Google login ditunda ke Tahap 8 |
| 03 | Daftar Akun | `ui/auth/RegisterScreen` | `register` | `auth.users`, `profiles`, `user_private` |
| 04 | Verifikasi OTP (daftar) | `ui/auth/OtpRegisterScreen` | `otp_register/{target}` | `auth.users` |
| 05 | Lupa Kata Sandi | `ui/auth/ForgotPasswordScreen` | `forgot_password` | `auth.users` |
| 06 | Verifikasi Kode OTP (pemulihan) | `ui/auth/OtpRecoveryScreen` | `otp_recovery/{target}` | `auth.users` |
| 07 | Buat Kata Sandi Baru | `ui/auth/NewPasswordScreen` | `new_password` | `auth.users`; trigger mengisi `user_private.password_changed_at` |
| 08 | Izin Lokasi | `ui/permission/LocationPermissionScreen` | `permission_location` | Tidak ada (izin sistem) |
| 09 | Izin Kamera | `ui/permission/CameraPermissionScreen` | `permission_camera` | Tidak ada |
| 10 | Izin Notifikasi | `ui/permission/NotificationPermissionScreen` | `permission_notification` | Tidak ada. Token FCM disimpan Tahap 8 |
| 11 | Koneksi Terputus | `ui/common/NoConnectionScreen` | `no_connection` | Tidak ada. Dipanggil global saat offline |

Catatan Tahap 2:
- Alur: Splash, Masuk, (Daftar, OTP daftar, Izin Lokasi, Izin Kamera, Izin Notifikasi, Beranda). Lupa sandi: Masuk, Lupa Kata Sandi, OTP pemulihan, Sandi Baru, Masuk.
- Metode daftar/masuk sementara: EMAIL + kata sandi. Desain menyebut WhatsApp tapi butuh provider SMS/WhatsApp terpisah. Jangan bangun jalur WhatsApp tanpa konfirmasi.
- Frame 03 menaruh kolom email sebagai "opsional" dan nomor HP sebagai utama. Karena metode sementara email, jadikan email wajib dan nomor HP disimpan di `user_private.phone` tanpa OTP. Tanyakan jika ragu.
- `OtpInput` 6 kotak dan timer kirim ulang dipakai di 04 dan 06 (komponen sama).
- Layar 08-10 punya tombol "Nanti Saja" yang tetap melanjutkan alur.

### Tahap 3: Kerangka utama dan Jelajah
| No | Layar | File Kotlin | Rute | Data |
|---|---|---|---|---|
| 12 | Beranda | `ui/home/HomeScreen` | `home` | `categories`, `reports`, `profiles` |
| 13 | Jelajah Barang (daftar) | `ui/explore/ExploreScreen` | `explore` | `reports`, `categories` |
| 14 | Jelajah (peta) | `ui/explore/ExploreMapScreen` | `explore_map` | `reports`. Peta ditunda ke Tahap 8, sementara placeholder |
| 15 | Hasil kategori "Kunci & Kendaraan" | `ui/explore/SearchResultScreen` | `search_result?category=` | `reports`, `categories` |
| 16 | Hasil pencarian "Kunci Motor" | `ui/explore/SearchResultScreen` (sama dengan 15) | `search_result?query=` | `reports` |
| 17 | Filter Pencarian **[sheet]** | `ui/explore/FilterSheet` | (sheet dari 13/15/16) | Parameter filter, tidak ada tabel |
| 18 | Barang Tidak Ditemukan | state kosong di `SearchResultScreen` | (bukan rute) | Tidak ada |
| 19 | Detail Barang | `ui/explore/ItemDetailScreen` | `item/{reportId}` | `reports`, `report_photos`, `report_questions`, `profiles`, `reviews` |

Catatan Tahap 3:
- 15 dan 16 adalah layar yang sama dengan parameter berbeda. 18 adalah kondisi kosong layar yang sama.
- Bottom nav muncul di 12, 13, 14, 15, 16. Tidak muncul di 19.
- Tombol "Klaim Barang" di 19 membuka 25 (Tahap 5). Sampai Tahap 5 selesai, tombol menampilkan "Segera hadir".
- Bagian "Pelapor & Penemu" di 19 memakai `profiles` + agregat ulasan.

### Tahap 4: Buat Laporan
| No | Layar | File Kotlin | Rute | Data |
|---|---|---|---|---|
| 20 | Langkah 1: Jenis & Foto | `ui/report/ReportTypePhotoScreen` | `report/type` | Storage `report-photos` |
| 21 | Langkah 2: Detail | `ui/report/ReportDetailScreen` | `report/detail` | `categories` |
| 22 | Langkah 3: Pertanyaan Validasi | `ui/report/ReportValidationScreen` | `report/validation` | `report_questions`, `report_answer_keys`. Kunci jawaban TIDAK boleh terbaca publik |
| 23 | Konfirmasi Laporan | `ui/report/ReportSuccessScreen` | `report/success/{reportId}` | `reports` |
| 24 | Pilih Lokasi | `ui/report/PickLocationScreen` | `report/location` | Peta ditunda ke Tahap 8, sementara input teks |

Catatan Tahap 4:
- Satu `ReportDraftViewModel` dibagi oleh 20, 21, 22, 24 lewat nested navigation graph `report_flow`.
- Label di Figma salah ("Langkah 2 dari 3" dobel). Ikuti: Jenis & Foto = 1/3, Detail = 2/3, Validasi = 3/3.
- Pilihan "Saya Menemukan" dan "Saya Kehilangan" menentukan tipe laporan. Teks lokasi dan validasi menyesuaikan.
- Koreksi typo "Dompe STNK" menjadi "Dompet STNK" di data dummy.

### Tahap 5: Klaim, Kelola Laporan, QR
| No | Layar | File Kotlin | Rute | Data |
|---|---|---|---|---|
| 25 | Ajukan Klaim | `ui/claim/SubmitClaimScreen` | `claim/submit/{reportId}` | `claims`, `claim_answers`, `claim_evidence`, Storage `claim-evidence` |
| 26 | Status Klaim | `ui/claim/ClaimStatusScreen` | `claim/status/{claimId}` | `claims` |
| 27 | Detail & Kelola Laporan (token QR) | `ui/claim/ManageReportScreen` | `report/manage/{reportId}` | `reports`, `report_photos`, `handovers` |
| 28 | Klaim Masuk | `ui/claim/IncomingClaimsScreen` | `claim/incoming/{reportId}` | `claims`, `claim_answers`, `claim_evidence`, `profiles` |
| 29 | Pindai QR | `ui/claim/ScanQrScreen` | `claim/scan/{claimId}` | `handovers` |
| 30 | Dialog Serah Terima + Rating **[dialog]** | `ui/claim/HandoverConfirmDialog` | (dialog dari 29) | `handovers`, `reviews` |

Catatan Tahap 5:
- Alur penuh yang harus lolos: lapor (Tahap 4), klaim (25), setujui (28), scan QR (29), konfirmasi (30), laporan selesai.
- Menyetujui satu klaim otomatis menolak klaim lain dan membuka chat (Tahap 6). Lakukan di sisi database/fungsi RPC (`decide_claim`), bukan hanya di aplikasi.
- Token QR berlaku terbatas waktu (desain: hitung mundur menit). Pembuatan dan validasi token dilakukan di server via RPC (`create_handover_token` dan `confirm_handover`), bukan di aplikasi.
- Bukti kepemilikan bersifat rahasia pengklaim: hanya pengklaim dan penemu laporan itu yang boleh membaca (RLS).
- Pindai QR memakai CameraX + ML Kit. Ada opsi "Input Kode Manual" sebagai cadangan.
- Koreksi: judul "Status Klam" menjadi "Status Klaim".

### Tahap 6: Chat
| No | Layar | File Kotlin | Rute | Data |
|---|---|---|---|---|
| 31 | Daftar Pesan | `ui/chat/ConversationListScreen` | `chat` | `conversations`, `messages` |
| 32 | Ruang Chat | `ui/chat/ChatRoomScreen` | `chat/{conversationId}` | `messages`, Storage `chat-media`, Realtime |
| 33 | Chat Arsip (hanya-baca) | mode `readOnly` di `ChatRoomScreen` | (sama dengan 32) | `conversations.status` |
| 34 | Menu Pengguna **[sheet]** | `ui/chat/UserMenuSheet` | (sheet dari 32) | Tidak ada |
| 35 | Profil Pengguna | `ui/chat/UserProfileScreen` | `user/{userId}` | `profiles`, `reviews` |
| 36 | Laporkan Pengguna | `ui/chat/ReportUserScreen` | `user/{userId}/report` | `user_reports`, `user_blocks` |

Catatan Tahap 6:
- Hanya satu layar Ruang Chat. Frame Chat di desain ada dua dan identik. Chat Arsip adalah mode hanya-baca layar yang sama.
- Chat dibuka dari klaim yang disetujui. Pesan realtime lewat Supabase Realtime.
- "Kirim Laporan & Blokir" melakukan dua hal sekaligus: simpan laporan dan blokir. Riwayat chat dipertahankan untuk audit.
- Kartu "Titik Temu Aman" di chat memuat nama lokasi dan tombol "Buka di Maps" (intent ke Google Maps, tidak butuh Maps SDK).
- Pesan hanya boleh dibaca peserta percakapan (RLS).

### Tahap 7: Profil dan Pengaturan
| No | Layar | File Kotlin | Rute | Data |
|---|---|---|---|---|
| 37 | Profil Saya | `ui/profile/ProfileScreen` | `profile` | `profiles`, agregat `reports`, `claims`, `reviews` |
| 38 | Ubah Data Pribadi | `ui/profile/EditProfileScreen` | `profile/edit` | `profiles`, `user_private`, Storage `avatars` |
| 39 | Verifikasi Identitas | `ui/profile/IdentityVerificationScreen` | `profile/identity` | `identity_verifications`, Storage `identity-docs` (privat) |
| 40 | Riwayat: tab Laporan | `ui/profile/ActivityHistoryScreen` (tab 1) | `profile/history` | `reports` |
| 41 | Riwayat: tab Klaim | `ui/profile/ActivityHistoryScreen` (tab 2) | `profile/history` | `claims` |
| 42 | Keamanan & Privasi | `ui/settings/SecurityPrivacyScreen` | `settings/security` | `user_private` (termasuk `password_changed_at`), `profiles`, sesi Supabase Auth |
| 43 | Dialog Keluar Akun **[dialog]** | `ui/profile/LogoutDialog` | (dialog dari 37) | Supabase Auth `signOut` |
| 44 | Notifikasi | `ui/notification/NotificationScreen` | `notifications` | `notifications` |

Catatan Tahap 7:
- 40 dan 41 adalah dua tab satu layar.
- Teks "Terakhir diubah 3 bulan lalu" di 42 dihitung dari `user_private.password_changed_at`. Jika NULL, tampilkan tanggal akun dibuat (`profiles.created_at`).
- Dokumen identitas adalah data sensitif: bucket privat, hanya pemilik dan admin yang bisa membaca.
- Daftar Perangkat Aktif dan Blokir belum didesain (lihat bagian di bawah).
- Notifikasi dibuka dari ikon lonceng di Beranda/Jelajah, BUKAN dari bottom nav (di Figma frame 44 salah memakai tab Notifikasi).
- Koreksi nama di data dummy: pengguna yang login bernama satu (jangan campur "Aris M" dan "Budi Santoso"), dan "KTM ITS" menjadi "KTM UI" bila memang kampus UI.

### Tahap 8: Fitur berat
Peta di 14, 24 dan radius, push notification (FCM), mode offline (Room), login Google, dan layar tambahan di bawah.

## Layar yang BELUM didesain (jangan dibuat sebelum ada desain)
- Syarat & Ketentuan, Kebijakan Privasi (tautan di Daftar)
- Daftar Perangkat Aktif, Pengaturan Blokir (menu di Keamanan & Privasi)
- Pasang Radar (tombol di hasil pencarian)
- Berita Acara (tombol di Chat Arsip)
- Bantuan / Relawan Komunitas (tautan di Lupa Kata Sandi)
- Semua tombol menuju layar ini sementara menampilkan "Segera hadir".

## Storage bucket dan konvensi path
Konvensi path sesuai komentar bagian 8 SQL (segmen pertama/kedua path diperiksa oleh kebijakan RLS Storage):

| Bucket | Konvensi Path | Isi | Akses |
|---|---|---|---|
| `avatars` | `<user_id>/<nama_file>` | Foto profil | Publik: baca semua user login, tulis pemilik |
| `report-photos` | `<user_id>/<report_id>/<nama_file>` | Foto barang | Publik: baca semua user login, tulis pembuat laporan |
| `claim-evidence` | `<user_id_pengklaim>/<claim_id>/<nama_file>` | Bukti kepemilikan | Privat: pengklaim dan penemu/pemilik laporan |
| `chat-media` | `<conversation_id>/<user_id_pengirim>/<nama_file>` | Foto di chat | Privat: peserta percakapan aktif |
| `identity-docs` | `<user_id>/<nama_file>` | KTP/KTM/swafoto | Privat: pemilik dan admin |

## Urutan data dummy
Untuk `@Preview`, pakai satu set data konsisten: pengguna "Aris M", barang "Kunci Motor Honda Vario", lokasi "Pos Satpam Gedung A", tanggal sekarang. Jangan membawa data dummy ke kode produksi.

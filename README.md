# temu.in

Aplikasi komunitas untuk melapor dan mencari barang hilang atau temuan di lingkungan kampus.
Android (Kotlin, Jetpack Compose) dengan backend Supabase.

## Fitur

- Daftar, masuk, dan pemulihan kata sandi (kode OTP lewat email)
- Beranda, Jelajah, pencarian, dan filter laporan
- Detail barang
- Buat laporan (hilang atau ditemukan) dengan foto
- Klaim barang, kelola laporan, serah terima lewat QR
- Chat antar pengguna
- Profil, riwayat, notifikasi, keamanan, dan verifikasi identitas

## Teknologi

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- Hilt (injeksi dependensi) dan KSP
- supabase-kt (auth, postgrest, storage, realtime)
- Coil (gambar), CameraX dan ML Kit (pindai QR)
- minSdk 26, package `id.temuin.app`

## Struktur folder

| Folder atau file | Isi |
|---|---|
| `app/` | kode aplikasi |
| `sql/` | skema database Supabase (satu-satunya sumber kebenaran struktur tabel) |
| `design/` | gambar desain (bahan acuan, bukan bagian aplikasi) |
| `CLAUDE.md` | aturan penulisan kode proyek |
| `SCREENS.md` | daftar layar, nama file, rute, dan tabel yang dipakai |
| `PROGRESS.md` | catatan tahap yang sudah selesai |

---

## 1. Cara akses repositori

Repositori ini **Private**. Langkah untuk anggota tim:

1. Minta pemilik repositori menambahkan akun GitHub Anda:
   **Settings, Collaborators, Add people**.
2. Terima undangan lewat email atau di `github.com/notifications`.
3. Ambil proyek ke komputer (di PowerShell, di folder tempat Anda ingin menyimpannya):

   ```
   git clone https://github.com/Fauzyahmad1/temuin.git
   ```

4. Buka folder `temuin` di Android Studio: **File, Open**, pilih folder itu, lalu tunggu
   sinkronisasi Gradle selesai (bilah progres di bawah).
5. Saat `git clone` atau `git push` pertama, GitHub meminta masuk lewat browser.
   Jika terminal meminta kata sandi, GitHub tidak menerima kata sandi akun. Pakai
   **Personal Access Token**: GitHub, Settings, Developer settings, Personal access tokens,
   Tokens (classic), Generate, centang `repo`. Jangan membagikan token ke siapa pun.

---

## 2. Cara memasang URL dan kunci Supabase

Aplikasi membaca alamat dan kunci Supabase dari berkas `local.properties`.
Berkas ini **tidak ikut diunggah ke GitHub** (sengaja diabaikan Git), jadi
**setiap anggota harus membuatnya sendiri**.

1. Di folder proyek (tingkat paling atas, sejajar dengan `build.gradle.kts`, **bukan** di dalam `app/`),
   buat atau buka berkas bernama `local.properties`.
2. Isi seperti ini:

   ```
   sdk.dir=C\:\\Users\\NAMA\\AppData\\Local\\Android\\Sdk
   SUPABASE_URL=https://xxxxxxxxxxxx.supabase.co
   SUPABASE_ANON_KEY=sb_publishable_xxxxxxxxxxxx
   ```

   - `sdk.dir`: lokasi Android SDK di komputer masing-masing. Android Studio biasanya
     mengisinya sendiri, jangan disalin dari komputer orang lain.
   - `SUPABASE_URL`: **hanya alamat dasar**, berakhiran `.supabase.co`.
     Tanpa `/rest/v1/`, tanpa garis miring di akhir, tanpa tanda kutip, tanpa spasi di sekitar `=`.
   - `SUPABASE_ANON_KEY`: kunci **publishable** (awalan `sb_publishable_`).
3. Nilai asli diminta dari pemilik proyek lewat **pesan pribadi**. Jangan menulisnya di README,
   issue, atau pesan grup.
4. Setelah menyimpan, jalankan **File, Sync Project with Gradle Files**, lalu
   **Build, Rebuild Project**. Nilai ini dibaca saat build, jadi tanpa rebuild aplikasi
   memakai nilai lama.

Tempat mengambil nilai di dashboard Supabase (untuk pemilik proyek):

- URL: tombol **Connect** (Project URL), atau **Project Settings, General** (Project ID, lalu susun
  `https://<Project ID>.supabase.co`).
- Kunci: **Project Settings, API Keys, Publishable key**.

Semua anggota memakai proyek Supabase yang **sama**, sehingga akun, laporan, dan foto dibagi bersama.

---

## 3. Cara memeriksa build berhasil

**Lewat terminal** (di Android Studio: tab **Terminal**, atau PowerShell di folder proyek):

```
./gradlew.bat assembleDebug --no-configuration-cache
```

- `BUILD SUCCESSFUL` berarti kode benar.
- Baris `e: file:///...` berarti ada galat. Baca nama file dan nomor barisnya.
- Pesan `No such host`, `timed out`, atau `Could not GET` hanyalah jaringan. Ulangi perintahnya.
  Unduhan pertama (CameraX, ML Kit) cukup besar dan bisa gagal bila jaringan lambat.

**Lewat Android Studio:** menu **Build, Make Project**, lalu lihat tab **Build** di bawah.

**Menjalankan di HP:**

1. Aktifkan **Opsi Pengembang** dan **Debugging USB** di HP, sambungkan lewat kabel USB.
2. Pastikan nama perangkat tampil di bilah atas Android Studio.
3. Klik tombol segitiga hijau **Run**. Hapus aplikasi lama di HP lebih dulu bila perilakunya aneh.

**Jika merah di editor tetapi build sukses:** itu biasanya analisis editor yang basi.
Coba **File, Sync Project with Gradle Files**, lalu **File, Invalidate Caches, Invalidate and Restart**.
Yang menentukan benar atau salah adalah hasil build, bukan warna merah di editor.

**Jika aplikasi langsung menutup saat dibuka:** buka tab **Logcat**, filter `tag:AndroidRuntime`,
buka aplikasi lagi, lalu baca baris `FATAL EXCEPTION` sampai `Caused by:` yang paling bawah.

---

## 4. Cara commit yang benar

Aturan dasar: bekerja di **cabang sendiri**, jangan langsung di `main`.

```
git checkout main
git pull
git checkout -b nama-fitur
```

Setelah satu bagian selesai **dan build sukses**:

```
git status
git add .
git commit -m "Pesan commit yang jelas"
git push -u origin nama-fitur
```

Lalu buka GitHub, buat **Pull Request** dari cabang itu ke `main`, minta rekan memeriksa,
dan **Merge**.

Ketentuan:

- **Commit hanya menyimpan di komputer. `git push` yang mengirim ke GitHub.**
- Satu fitur atau perbaikan, satu commit, dengan pesan yang menjelaskan isinya
  (contoh: `Tahap 5: Klaim, Kelola Laporan, QR`, `Perbaiki crash rute pencarian`).
- Jalankan build **sebelum** commit. Jangan mengunggah kode yang tidak bisa di-build.
- Periksa `git status` sebelum `git add .`. Berkas `local.properties`, `crash.txt`, atau berkas log tidak
  boleh muncul di daftar itu.
- **Selalu `git pull` sebelum mulai bekerja dan sebelum `git push`.**
- Jika `git push` ditolak (`rejected`, `non-fast-forward`), jalankan `git pull` dulu, selesaikan konflik
  bila ada (**Git, Resolve Conflicts** di Android Studio), lalu `git push` lagi.
- Peringatan `LF will be replaced by CRLF` hanya soal akhir baris di Windows. Abaikan.

Bagi pekerjaan per folder atau per layar supaya tidak bentrok. File yang paling sering bentrok:
`navigation/NavGraph.kt`, `navigation/Routes.kt`, `res/values/strings.xml`, `di/RepositoryModule.kt`.
Beri tahu rekan sebelum mengubahnya, dan merge perubahan di file itu sesering mungkin.

---

## 5. Hal yang perlu diwaspadai

**Keamanan**

- **Jangan pernah meng-commit `local.properties`**, kunci, token, atau kata sandi (termasuk sandi aplikasi SMTP).
- **Jangan memakai atau menulis kunci `service_role` / secret** di kode Android. Hanya kunci publishable.
- Jangan menempel kunci atau token di chat umum, issue, atau README.
- Keamanan data bergantung pada **RLS di database**, bukan pada tombol yang disembunyikan di aplikasi.
- Jangan mencetak kode OTP, kata sandi, token, atau data pribadi ke Logcat.

**Database**

- Folder `sql/` adalah **satu-satunya sumber kebenaran** struktur tabel. Jangan mengubah tabel diam-diam lewat dashboard.
  Perubahan skema dibuat sebagai berkas SQL baru (misalnya `002_nama.sql`), di-commit, dan diberi tahu ke tim.
- Jangan mengarang nama tabel atau kolom. Cek `sql/001_core_schema.sql`.
- Semua anggota memakai database yang sama. Hati-hati menghapus atau mengubah data saat rekan sedang menguji.
- Proyek Supabase paket gratis bisa **berhenti (paused)** bila lama tidak dipakai. Buka dashboard sebelum menguji atau demo.
- Email OTP memakai SMTP kustom dengan batas kirim terbatas per jam (sekitar 30). Jangan membuat banyak akun sekaligus.
  Kode OTP bisa masuk ke folder **Spam**.

**Kode**

- Ikuti `CLAUDE.md`: satu layar = Screen + ViewModel + UiState + `@Preview`; semua teks di `strings.xml`;
  warna dan ukuran hanya dari `ui/theme`; tidak ada logika bisnis di Composable.
- **Argumen rute Navigation hanya boleh tipe yang didukung** (String, Int, Long, Float, Boolean, enum). Tipe `Short`
  membuat aplikasi langsung menutup saat dibuka.
- Jangan mengubah komponen bersama di `ui/components` secara tidak kompatibel (parameter baru wajib bernilai
  default dan tidak boleh menggeser trailing lambda). Mengubahnya bisa merusak banyak layar sekaligus.
- Periksa parameter sebuah komponen langsung di definisinya (Ctrl+klik) sebelum memanggilnya.
- `SUPABASE_URL` yang berakhiran `/rest/v1/` membuat aplikasi layar putih lalu menutup sendiri.

**Alat dan lingkungan**

- Folder `.idea/` tidak ikut diunggah. Jangan menambahkannya kembali.
- Bila memakai agen AI (Claude Code, Antigravity CLI, dan sejenisnya): jalankan di **cabang sendiri**,
  pastikan `git status` bersih sebelum mulai, minta agen **tidak menjalankan `gradlew`**, dan periksa hasil
  dengan `git diff` serta build sebelum commit.
- Kuota agen bisa habis di tengah pekerjaan. Hasil yang setengah jadi mungkin belum bisa di-build.
  Commit setelah tiap layar yang sukses supaya mudah kembali.
- Aplikasi dirancang untuk HP fisik dengan Android 8.0 (API 26) ke atas.

---

## Status pengerjaan

Layar inti sudah ada: autentikasi, Jelajah, Buat Laporan, Klaim dan QR, Chat, Profil dan Pengaturan.
Belum dikerjakan: peta, push notification (FCM), mode offline, login Google, serta layar yang belum
didesain (Syarat dan Ketentuan, Kebijakan Privasi, Daftar Perangkat Aktif, Pengaturan Blokir, Pasang Radar,
Berita Acara, Bantuan). Rincian per layar ada di `SCREENS.md`.

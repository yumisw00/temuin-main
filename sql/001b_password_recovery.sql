-- =====================================================================
-- temu.in : MIGRASI 001b - PEMULIHAN KATA SANDI (Supabase / PostgreSQL)
-- Tambahan dari 3 frame: Lupa Kata Sandi, Verifikasi OTP Pemulihan,
-- Buat Kata Sandi Baru.
--
-- Prasyarat : 001_core_schema.sql SUDAH dijalankan.
-- Cara      : tempel di Supabase > SQL Editor > Run (aman dijalankan ulang).
--
-- Catatan   : OTP, batas kirim ulang, dan hash kata sandi seluruhnya
--             ditangani Supabase Auth. Tidak ada tabel OTP tambahan.
--             Migrasi ini hanya mencatat waktu terakhir kata sandi diubah
--             (teks "Terakhir diubah 3 bulan lalu" di Keamanan & Privasi).
-- =====================================================================

-- Disimpan di user_private (hanya pemilik yang bisa membaca), bukan di profiles
alter table public.user_private
  add column if not exists password_changed_at timestamptz;

-- Otomatis terisi setiap kali kata sandi berubah (reset, ubah di pengaturan, dll.)
create or replace function public.handle_password_change() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  if new.encrypted_password is distinct from old.encrypted_password then
    update public.user_private
       set password_changed_at = now()
     where user_id = new.id;
  end if;
  return new;
end $$;

drop trigger if exists on_auth_user_password_changed on auth.users;
create trigger on_auth_user_password_changed
  after update of encrypted_password on auth.users
  for each row execute function public.handle_password_change();

-- Fungsi trigger tidak boleh dipanggil dari aplikasi
revoke execute on function public.handle_password_change() from public, anon, authenticated;

-- Kolom baru otomatis ikut hak SELECT milik pemilik (grant select on user_private
-- di 001 berlaku untuk semua kolom, dan RLS membatasi ke baris sendiri).
-- Nilai NULL berarti kata sandi belum pernah diubah: di aplikasi tampilkan
-- tanggal akun dibuat (profiles.created_at).

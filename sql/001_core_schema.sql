-- =====================================================================
-- temu.in : MIGRASI 001 - SKEMA INTI (Supabase / PostgreSQL)
-- Dirancang dari 44 layar Figma. Cocok dengan 001b_password_recovery.sql
-- (user_private.user_id dan profiles.created_at dipakai oleh 001b / aplikasi).
--
-- Cara   : Supabase > SQL Editor > New query > tempel seluruh file > Run.
--          Aman dijalankan ulang (idempotent).
-- Urutan : jalankan file ini DULU, baru 001b_password_recovery.sql.
--
-- Prinsip keamanan
--   * Semua tabel memakai RLS. Aplikasi hanya memakai anon key.
--   * anon (belum login) tidak punya akses apa pun ke tabel.
--   * Aksi sensitif (setujui klaim, buat/pindai QR, batalkan) HANYA lewat fungsi
--     RPC (security definer), bukan update langsung dari aplikasi.
--   * Kunci jawaban validasi, token QR, bukti klaim, chat, dan dokumen identitas
--     tidak terbaca pihak lain.
--
-- Catatan desain
--   * password_changed_at BUKAN di sini; ditambahkan oleh 001b.
--   * Nomor HP dan NIM ada di user_private (privat), bukan di profiles (publik:
--     semua pengguna login bisa membaca profiles).
--   * Status laporan: active, processing, completed, cancelled, hidden.
--       Label UI: Hilang/Ditemukan = reports.type; Diproses = processing;
--       Selesai = completed.
--   * Status klaim: pending (Menunggu Verifikasi), approved (Diproses),
--       rejected, cancelled, completed (Selesai).
--   * Untuk laporan type 'lost', "klaim" berarti "Saya menemukan barang ini".
--   * Pemindaian QR: pemilik laporan membuat QR, pengklaim memindainya.
-- =====================================================================


-- ---------------------------------------------------------------------
-- 0. UTILITAS
-- ---------------------------------------------------------------------
create or replace function public.set_updated_at() returns trigger
language plpgsql as $$
begin
  new.updated_at = now();
  return new;
end $$;


-- ---------------------------------------------------------------------
-- 1. TABEL
-- ---------------------------------------------------------------------

-- Profil publik (dilihat pengguna lain: nama, foto, rating)
create table if not exists public.profiles (
  id                   uuid primary key references auth.users(id) on delete cascade,
  full_name            text not null default '' check (char_length(full_name) <= 100),
  avatar_path          text,                       -- path di bucket avatars
  is_identity_verified boolean not null default false,
  rating_avg           numeric(3,2) not null default 0,
  rating_count         integer not null default 0,
  created_at           timestamptz not null default now(),
  updated_at           timestamptz not null default now()
);

-- Data privat (hanya pemilik). password_changed_at ditambahkan oleh 001b.
create table if not exists public.user_private (
  user_id      uuid primary key references auth.users(id) on delete cascade,
  phone        text check (phone is null or phone ~ '^\+?[0-9]{8,15}$'),
  student_id   text check (student_id is null or char_length(student_id) <= 30),  -- NIM
  notify_push  boolean not null default true,
  notify_email boolean not null default true,
  created_at   timestamptz not null default now()
);

create table if not exists public.categories (
  id         smallint generated always as identity primary key,
  slug       text not null unique,
  name       text not null,
  icon       text,                                 -- nama ikon (opsional)
  sort_order smallint not null default 0
);

create table if not exists public.reports (
  id            uuid primary key default gen_random_uuid(),
  reporter_id   uuid not null references public.profiles(id) on delete cascade,
  type          text not null check (type in ('lost','found')),
  category_id   smallint not null references public.categories(id),
  title         text not null check (char_length(title) between 3 and 120),
  description   text check (description is null or char_length(description) <= 2000),
  location_name text not null check (char_length(location_name) between 2 and 200),
  lat           double precision check (lat is null or lat between -90 and 90),
  lng           double precision check (lng is null or lng between -180 and 180),
  event_at      timestamptz not null default now(),   -- kapan hilang / ditemukan
  custody_note  text check (custody_note is null or char_length(custody_note) <= 300),
                                                      -- mis. "Dititipkan di Pos Satpam"
  status        text not null default 'active'
                check (status in ('active','processing','completed','cancelled','hidden')),
  search_vec    tsvector generated always as (
                  to_tsvector('simple',
                    coalesce(title,'') || ' ' || coalesce(description,'') || ' ' ||
                    coalesce(location_name,''))
                ) stored,
  created_at    timestamptz not null default now(),
  updated_at    timestamptz not null default now()
);

create table if not exists public.report_photos (
  id           uuid primary key default gen_random_uuid(),
  report_id    uuid not null references public.reports(id) on delete cascade,
  storage_path text not null,                         -- path di bucket report-photos
  sort_order   smallint not null default 0,
  created_at   timestamptz not null default now()
);

-- Pertanyaan validasi (publik) dan kunci jawabannya (hanya pemilik laporan)
create table if not exists public.report_questions (
  id         uuid primary key default gen_random_uuid(),
  report_id  uuid not null references public.reports(id) on delete cascade,
  question   text not null check (char_length(question) between 3 and 300),
  sort_order smallint not null default 0,
  created_at timestamptz not null default now()
);

create table if not exists public.report_answer_keys (
  question_id uuid primary key references public.report_questions(id) on delete cascade,
  answer      text not null check (char_length(answer) between 1 and 300)
);

create table if not exists public.claims (
  id               uuid primary key default gen_random_uuid(),
  report_id        uuid not null references public.reports(id) on delete cascade,
  claimant_id      uuid not null references public.profiles(id) on delete cascade,
  message          text check (message is null or char_length(message) <= 1000),
  status           text not null default 'pending'
                   check (status in ('pending','approved','rejected','cancelled','completed')),
  rejection_reason text,
  decided_at       timestamptz,
  created_at       timestamptz not null default now(),
  updated_at       timestamptz not null default now()
);

create table if not exists public.claim_answers (
  claim_id    uuid not null references public.claims(id) on delete cascade,
  question_id uuid not null references public.report_questions(id) on delete cascade,
  answer      text not null check (char_length(answer) <= 300),
  primary key (claim_id, question_id)
);

create table if not exists public.claim_evidence (
  id           uuid primary key default gen_random_uuid(),
  claim_id     uuid not null references public.claims(id) on delete cascade,
  storage_path text not null,                         -- path di bucket claim-evidence
  created_at   timestamptz not null default now()
);

-- Serah terima via QR. qr_token rahasia: tidak bisa dibaca langsung (lihat GRANT).
create table if not exists public.handovers (
  id            uuid primary key default gen_random_uuid(),
  claim_id      uuid not null unique references public.claims(id) on delete cascade,
  qr_token      text unique,
  qr_expires_at timestamptz,
  status        text not null default 'pending'
                check (status in ('pending','completed','expired')),
  scanned_by    uuid references public.profiles(id),
  completed_at  timestamptz,
  created_at    timestamptz not null default now()
);

create table if not exists public.reviews (
  id          uuid primary key default gen_random_uuid(),
  claim_id    uuid not null references public.claims(id) on delete cascade,
  reviewer_id uuid not null references public.profiles(id) on delete cascade,
  reviewee_id uuid not null references public.profiles(id) on delete cascade,
  rating      smallint not null check (rating between 1 and 5),
  comment     text check (comment is null or char_length(comment) <= 500),
  created_at  timestamptz not null default now(),
  unique (claim_id, reviewer_id),
  check (reviewer_id <> reviewee_id)
);

-- Satu percakapan per klaim yang disetujui. Diarsipkan saat klaim berakhir.
create table if not exists public.conversations (
  id              uuid primary key default gen_random_uuid(),
  claim_id        uuid not null unique references public.claims(id) on delete cascade,
  report_id       uuid not null references public.reports(id) on delete cascade,
  reporter_id     uuid not null references public.profiles(id) on delete cascade,
  claimant_id     uuid not null references public.profiles(id) on delete cascade,
  status          text not null default 'active' check (status in ('active','archived')),
  meeting_name    text check (meeting_name is null or char_length(meeting_name) <= 200),
  meeting_lat     double precision,
  meeting_lng     double precision,
  meeting_at      timestamptz,
  last_message_at timestamptz,
  created_at      timestamptz not null default now(),
  updated_at      timestamptz not null default now()
);

create table if not exists public.messages (
  id              uuid primary key default gen_random_uuid(),
  conversation_id uuid not null references public.conversations(id) on delete cascade,
  sender_id       uuid not null references public.profiles(id) on delete cascade,
  kind            text not null default 'text' check (kind in ('text','image','system')),
  body            text check (body is null or char_length(body) <= 2000),
  media_path      text,                               -- path di bucket chat-media
  read_at         timestamptz,
  created_at      timestamptz not null default now(),
  check (body is not null or media_path is not null)
);

create table if not exists public.user_blocks (
  blocker_id uuid not null references public.profiles(id) on delete cascade,
  blocked_id uuid not null references public.profiles(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (blocker_id, blocked_id),
  check (blocker_id <> blocked_id)
);

create table if not exists public.user_reports (
  id              uuid primary key default gen_random_uuid(),
  reporter_id     uuid not null references public.profiles(id) on delete cascade,
  reported_id     uuid not null references public.profiles(id) on delete cascade,
  conversation_id uuid references public.conversations(id) on delete set null,
  reason          text not null check (char_length(reason) between 1 and 100),
  details         text check (details is null or char_length(details) <= 1000),
  status          text not null default 'open' check (status in ('open','reviewed','dismissed')),
  created_at      timestamptz not null default now(),
  check (reporter_id <> reported_id)
);

create table if not exists public.notifications (
  id         uuid primary key default gen_random_uuid(),
  user_id    uuid not null references public.profiles(id) on delete cascade,
  type       text not null,   -- claim_received, claim_approved, claim_rejected, handover_completed, system
  title      text not null,
  body       text,
  data       jsonb not null default '{}'::jsonb,
  is_read    boolean not null default false,
  created_at timestamptz not null default now()
);

-- Token FCM untuk push notification (Tahap 8)
create table if not exists public.device_tokens (
  id         uuid primary key default gen_random_uuid(),
  user_id    uuid not null references public.profiles(id) on delete cascade,
  token      text not null unique,
  platform   text not null default 'android',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

-- Verifikasi identitas. Persetujuan dilakukan admin lewat dashboard (service role).
create table if not exists public.identity_verifications (
  id            uuid primary key default gen_random_uuid(),
  user_id       uuid not null references public.profiles(id) on delete cascade,
  doc_type      text not null check (doc_type in ('ktp','ktm','sim','paspor')),
  doc_path      text not null,                        -- bucket identity-docs (privat)
  selfie_path   text,
  status        text not null default 'pending' check (status in ('pending','approved','rejected')),
  reject_reason text,
  reviewed_at   timestamptz,
  created_at    timestamptz not null default now()
);


-- ---------------------------------------------------------------------
-- 2. INDEKS
-- ---------------------------------------------------------------------
create index if not exists reports_status_created_idx  on public.reports (status, created_at desc);
create index if not exists reports_reporter_idx        on public.reports (reporter_id);
create index if not exists reports_category_idx        on public.reports (category_id);
create index if not exists reports_type_idx            on public.reports (type);
create index if not exists reports_geo_idx             on public.reports (lat, lng);
create index if not exists reports_search_idx          on public.reports using gin (search_vec);
create index if not exists report_photos_report_idx    on public.report_photos (report_id, sort_order);
create index if not exists report_questions_report_idx on public.report_questions (report_id, sort_order);
create index if not exists claims_report_idx           on public.claims (report_id);
create index if not exists claims_claimant_idx         on public.claims (claimant_id, created_at desc);
-- satu klaim aktif per pengguna per laporan
create unique index if not exists claims_one_active_per_user
  on public.claims (report_id, claimant_id) where status in ('pending','approved');
create index if not exists conversations_reporter_idx  on public.conversations (reporter_id, last_message_at desc);
create index if not exists conversations_claimant_idx  on public.conversations (claimant_id, last_message_at desc);
create index if not exists messages_conv_idx           on public.messages (conversation_id, created_at desc);
create index if not exists notifications_user_idx      on public.notifications (user_id, created_at desc);
create index if not exists reviews_reviewee_idx        on public.reviews (reviewee_id);
create index if not exists user_reports_reported_idx   on public.user_reports (reported_id);
create unique index if not exists identity_one_pending_per_user
  on public.identity_verifications (user_id) where status = 'pending';


-- ---------------------------------------------------------------------
-- 3. DATA AWAL: KATEGORI (ubah nama/urutan sesuai kebutuhan)
-- ---------------------------------------------------------------------
insert into public.categories (slug, name, icon, sort_order) values
  ('elektronik', 'Elektronik',         'devices',      1),
  ('dokumen',    'Dokumen',            'description',  2),
  ('dompet',     'Dompet',             'wallet',       3),
  ('kunci',      'Kunci & Kendaraan',  'key',          4),
  ('aksesoris',  'Aksesoris',          'watch',        5),
  ('hewan',      'Hewan Peliharaan',   'pets',         6),
  ('lainnya',    'Lainnya',            'more_horiz',   7)
on conflict (slug) do nothing;


-- ---------------------------------------------------------------------
-- 4. FUNGSI PEMBANTU DAN TRIGGER
-- ---------------------------------------------------------------------

-- 4a. Pengguna baru -> buat profiles + user_private otomatis
create or replace function public.handle_new_user() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  insert into public.profiles (id, full_name)
  values (
    new.id,
    left(coalesce(nullif(new.raw_user_meta_data->>'full_name', ''),
                  nullif(new.raw_user_meta_data->>'name', ''),
                  split_part(coalesce(new.email, ''), '@', 1)), 100)
  )
  on conflict (id) do nothing;

  insert into public.user_private (user_id, phone)
  values (
    new.id,
    case when new.raw_user_meta_data->>'phone' ~ '^\+?[0-9]{8,15}$'
         then new.raw_user_meta_data->>'phone' end
  )
  on conflict (user_id) do nothing;

  return new;
end $$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();

-- 4b. updated_at otomatis
drop trigger if exists trg_profiles_updated on public.profiles;
create trigger trg_profiles_updated before update on public.profiles
  for each row execute function public.set_updated_at();
drop trigger if exists trg_reports_updated on public.reports;
create trigger trg_reports_updated before update on public.reports
  for each row execute function public.set_updated_at();
drop trigger if exists trg_claims_updated on public.claims;
create trigger trg_claims_updated before update on public.claims
  for each row execute function public.set_updated_at();
drop trigger if exists trg_conversations_updated on public.conversations;
create trigger trg_conversations_updated before update on public.conversations
  for each row execute function public.set_updated_at();
drop trigger if exists trg_device_tokens_updated on public.device_tokens;
create trigger trg_device_tokens_updated before update on public.device_tokens
  for each row execute function public.set_updated_at();

-- 4c. Rating rata-rata di profil, dihitung ulang saat ulasan berubah
create or replace function public.refresh_rating() returns trigger
language plpgsql security definer set search_path = public as $$
declare v_user uuid;
begin
  if tg_op = 'DELETE' then v_user := old.reviewee_id; else v_user := new.reviewee_id; end if;
  update public.profiles p
     set rating_avg   = coalesce((select round(avg(r.rating)::numeric, 2)
                                    from public.reviews r where r.reviewee_id = v_user), 0),
         rating_count = (select count(*) from public.reviews r where r.reviewee_id = v_user)
   where p.id = v_user;
  return null;
end $$;

drop trigger if exists trg_reviews_rating on public.reviews;
create trigger trg_reviews_rating
  after insert or update or delete on public.reviews
  for each row execute function public.refresh_rating();

-- 4d. Waktu pesan terakhir di percakapan
create or replace function public.touch_conversation() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  update public.conversations set last_message_at = new.created_at
   where id = new.conversation_id;
  return null;
end $$;

drop trigger if exists trg_messages_touch on public.messages;
create trigger trg_messages_touch
  after insert on public.messages
  for each row execute function public.touch_conversation();

-- 4e. Apakah dua pengguna saling memblokir (dipakai RLS pesan)
create or replace function public.is_blocked_between(a uuid, b uuid) returns boolean
language sql stable security definer set search_path = public as $$
  select exists (
    select 1 from public.user_blocks
     where (blocker_id = a and blocked_id = b) or (blocker_id = b and blocked_id = a)
  );
$$;

-- 4f. Notifikasi dalam aplikasi (hanya dipanggil dari trigger/fungsi server)
create or replace function public.push_notification(
  p_user uuid, p_type text, p_title text, p_body text, p_data jsonb default '{}'::jsonb
) returns void
language plpgsql security definer set search_path = public as $$
begin
  insert into public.notifications (user_id, type, title, body, data)
  values (p_user, p_type, p_title, p_body, coalesce(p_data, '{}'::jsonb));
end $$;

-- 4g. Peristiwa klaim -> notifikasi + arsipkan chat saat klaim berakhir
create or replace function public.handle_claim_events() returns trigger
language plpgsql security definer set search_path = public as $$
declare
  v_title text;
  v_owner uuid;
  v_data  jsonb;
begin
  select r.title, r.reporter_id into v_title, v_owner
    from public.reports r where r.id = new.report_id;
  v_data := jsonb_build_object('claim_id', new.id, 'report_id', new.report_id);

  if tg_op = 'INSERT' then
    perform public.push_notification(v_owner, 'claim_received', 'Klaim baru masuk',
      'Ada klaim untuk "' || coalesce(v_title, 'laporan Anda') || '"', v_data);
  elsif new.status is distinct from old.status then
    if new.status = 'approved' then
      perform public.push_notification(new.claimant_id, 'claim_approved', 'Klaim disetujui',
        'Klaim Anda untuk "' || coalesce(v_title, 'barang') || '" disetujui. Silakan hubungi pemilik laporan.', v_data);
    elsif new.status = 'rejected' then
      perform public.push_notification(new.claimant_id, 'claim_rejected', 'Klaim ditolak',
        'Klaim Anda untuk "' || coalesce(v_title, 'barang') || '" tidak disetujui.', v_data);
    elsif new.status = 'completed' then
      perform public.push_notification(new.claimant_id, 'handover_completed', 'Serah terima selesai',
        'Serah terima "' || coalesce(v_title, 'barang') || '" telah selesai.', v_data);
      perform public.push_notification(v_owner, 'handover_completed', 'Serah terima selesai',
        'Serah terima "' || coalesce(v_title, 'barang') || '" telah selesai.', v_data);
    end if;

    if new.status in ('rejected','cancelled','completed') then
      update public.conversations set status = 'archived'
       where claim_id = new.id and status <> 'archived';
    end if;
  end if;
  return null;
end $$;

drop trigger if exists trg_claims_events on public.claims;
create trigger trg_claims_events
  after insert or update of status on public.claims
  for each row execute function public.handle_claim_events();


-- ---------------------------------------------------------------------
-- 5. FUNGSI RPC (dipanggil aplikasi lewat supabase.postgrest.rpc)
-- ---------------------------------------------------------------------

-- Pemilik laporan menyetujui / menolak klaim.
-- Menyetujui: klaim lain yang menunggu otomatis ditolak, laporan jadi 'processing',
-- dan percakapan dibuat.
create or replace function public.decide_claim(
  p_claim_id uuid, p_approve boolean, p_reason text default null
) returns void
language plpgsql security definer set search_path = public as $$
declare
  v_claim  public.claims;
  v_report public.reports;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;

  select * into v_claim from public.claims where id = p_claim_id for update;
  if not found then raise exception 'claim_not_found'; end if;

  select * into v_report from public.reports where id = v_claim.report_id for update;
  if v_report.reporter_id <> auth.uid() then raise exception 'not_allowed'; end if;
  if v_claim.status <> 'pending'  then raise exception 'claim_not_pending'; end if;
  if v_report.status <> 'active'  then raise exception 'report_not_active'; end if;

  if p_approve then
    update public.claims
       set status = 'approved', decided_at = now(), rejection_reason = null
     where id = v_claim.id;

    update public.claims
       set status = 'rejected', decided_at = now(),
           rejection_reason = 'Klaim lain telah disetujui'
     where report_id = v_claim.report_id and id <> v_claim.id and status = 'pending';

    update public.reports set status = 'processing' where id = v_report.id;

    insert into public.conversations (claim_id, report_id, reporter_id, claimant_id)
    values (v_claim.id, v_report.id, v_report.reporter_id, v_claim.claimant_id)
    on conflict (claim_id) do nothing;
  else
    update public.claims
       set status = 'rejected', decided_at = now(),
           rejection_reason = nullif(trim(p_reason), '')
     where id = v_claim.id;
  end if;
end $$;

-- Pengklaim membatalkan klaimnya sendiri.
create or replace function public.cancel_claim(p_claim_id uuid) returns void
language plpgsql security definer set search_path = public as $$
declare v_claim public.claims;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;

  select * into v_claim from public.claims where id = p_claim_id for update;
  if not found then raise exception 'claim_not_found'; end if;
  if v_claim.claimant_id <> auth.uid() then raise exception 'not_allowed'; end if;
  if v_claim.status not in ('pending','approved') then raise exception 'claim_not_cancellable'; end if;

  update public.claims
     set status = 'cancelled', decided_at = coalesce(decided_at, now())
   where id = v_claim.id;

  if v_claim.status = 'approved' then
    update public.reports set status = 'active'
     where id = v_claim.report_id and status = 'processing';
    update public.handovers set status = 'expired', qr_token = null
     where claim_id = v_claim.id and status = 'pending';
  end if;
end $$;

-- Pemilik laporan membatalkan laporannya (hanya jika belum ada klaim yang disetujui).
create or replace function public.cancel_report(p_report_id uuid) returns void
language plpgsql security definer set search_path = public as $$
declare v_report public.reports;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;

  select * into v_report from public.reports where id = p_report_id for update;
  if not found then raise exception 'report_not_found'; end if;
  if v_report.reporter_id <> auth.uid() then raise exception 'not_allowed'; end if;
  if v_report.status <> 'active' then raise exception 'report_not_cancellable'; end if;

  update public.reports set status = 'cancelled' where id = v_report.id;
  update public.claims
     set status = 'rejected', decided_at = now(), rejection_reason = 'Laporan dibatalkan'
   where report_id = v_report.id and status = 'pending';
end $$;

-- Pemilik laporan membuat QR serah terima (berlaku 10 menit). Mengembalikan token.
create or replace function public.create_handover_token(p_claim_id uuid) returns jsonb
language plpgsql security definer set search_path = public as $$
declare
  v_claim   public.claims;
  v_report  public.reports;
  v_token   text;
  v_expires timestamptz;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;

  select * into v_claim from public.claims where id = p_claim_id for update;
  if not found then raise exception 'claim_not_found'; end if;
  select * into v_report from public.reports where id = v_claim.report_id;
  if v_report.reporter_id <> auth.uid() then raise exception 'not_allowed'; end if;
  if v_claim.status <> 'approved' then raise exception 'claim_not_approved'; end if;

  v_token   := replace(gen_random_uuid()::text || gen_random_uuid()::text, '-', '');
  v_expires := now() + interval '10 minutes';

  insert into public.handovers (claim_id, qr_token, qr_expires_at, status)
  values (v_claim.id, v_token, v_expires, 'pending')
  on conflict (claim_id) do update
     set qr_token = excluded.qr_token,
         qr_expires_at = excluded.qr_expires_at,
         status = 'pending'
   where public.handovers.status <> 'completed';

  if not found then raise exception 'handover_already_completed'; end if;

  return jsonb_build_object('token', v_token, 'expires_at', v_expires);
end $$;

-- Pengklaim memindai QR: menyelesaikan serah terima, klaim dan laporan jadi 'completed'.
-- Mengembalikan id klaim (untuk membuka dialog rating).
create or replace function public.confirm_handover(p_token text) returns uuid
language plpgsql security definer set search_path = public as $$
declare
  v_h     public.handovers;
  v_claim public.claims;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;
  if p_token is null or length(p_token) < 16 then raise exception 'invalid_token'; end if;

  select * into v_h from public.handovers where qr_token = p_token for update;
  if not found then raise exception 'invalid_token'; end if;

  select * into v_claim from public.claims where id = v_h.claim_id for update;
  if v_claim.claimant_id <> auth.uid() then raise exception 'not_allowed'; end if;
  if v_h.status <> 'pending' or v_claim.status <> 'approved' then raise exception 'handover_not_pending'; end if;
  if v_h.qr_expires_at is null or v_h.qr_expires_at < now() then raise exception 'token_expired'; end if;

  update public.handovers
     set status = 'completed', completed_at = now(), scanned_by = auth.uid(), qr_token = null
   where id = v_h.id;
  update public.claims  set status = 'completed' where id = v_claim.id;
  update public.reports set status = 'completed' where id = v_claim.report_id;

  return v_claim.id;
end $$;

-- Hak eksekusi: fungsi trigger/internal tidak boleh dipanggil dari aplikasi
revoke execute on function public.handle_new_user()        from public, anon, authenticated;
revoke execute on function public.refresh_rating()         from public, anon, authenticated;
revoke execute on function public.touch_conversation()     from public, anon, authenticated;
revoke execute on function public.handle_claim_events()    from public, anon, authenticated;
revoke execute on function public.push_notification(uuid, text, text, text, jsonb)
                                                           from public, anon, authenticated;
revoke execute on function public.is_blocked_between(uuid, uuid) from public, anon;
grant  execute on function public.is_blocked_between(uuid, uuid) to authenticated;

-- Fungsi RPC hanya untuk pengguna yang sudah login
revoke execute on function public.decide_claim(uuid, boolean, text)  from public, anon;
revoke execute on function public.cancel_claim(uuid)                 from public, anon;
revoke execute on function public.cancel_report(uuid)                from public, anon;
revoke execute on function public.create_handover_token(uuid)        from public, anon;
revoke execute on function public.confirm_handover(text)             from public, anon;
grant  execute on function public.decide_claim(uuid, boolean, text)  to authenticated;
grant  execute on function public.cancel_claim(uuid)                 to authenticated;
grant  execute on function public.cancel_report(uuid)                to authenticated;
grant  execute on function public.create_handover_token(uuid)        to authenticated;
grant  execute on function public.confirm_handover(text)             to authenticated;


-- ---------------------------------------------------------------------
-- 6. ROW LEVEL SECURITY
-- ---------------------------------------------------------------------
alter table public.profiles               enable row level security;
alter table public.user_private           enable row level security;
alter table public.categories             enable row level security;
alter table public.reports                enable row level security;
alter table public.report_photos          enable row level security;
alter table public.report_questions       enable row level security;
alter table public.report_answer_keys     enable row level security;
alter table public.claims                 enable row level security;
alter table public.claim_answers          enable row level security;
alter table public.claim_evidence         enable row level security;
alter table public.handovers              enable row level security;
alter table public.reviews                enable row level security;
alter table public.conversations          enable row level security;
alter table public.messages               enable row level security;
alter table public.user_blocks            enable row level security;
alter table public.user_reports           enable row level security;
alter table public.notifications          enable row level security;
alter table public.device_tokens          enable row level security;
alter table public.identity_verifications enable row level security;

-- profiles: semua pengguna login boleh melihat; hanya pemilik yang mengubah
drop policy if exists profiles_select on public.profiles;
create policy profiles_select on public.profiles for select to authenticated using (true);
drop policy if exists profiles_update_own on public.profiles;
create policy profiles_update_own on public.profiles for update to authenticated
  using (id = (select auth.uid())) with check (id = (select auth.uid()));

-- user_private: hanya pemilik
drop policy if exists user_private_select on public.user_private;
create policy user_private_select on public.user_private for select to authenticated
  using (user_id = (select auth.uid()));
drop policy if exists user_private_update on public.user_private;
create policy user_private_update on public.user_private for update to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));

-- categories: baca saja
drop policy if exists categories_select on public.categories;
create policy categories_select on public.categories for select to authenticated using (true);

-- reports
drop policy if exists reports_select on public.reports;
create policy reports_select on public.reports for select to authenticated
  using (status <> 'hidden' or reporter_id = (select auth.uid()));
drop policy if exists reports_insert on public.reports;
create policy reports_insert on public.reports for insert to authenticated
  with check (reporter_id = (select auth.uid()) and status = 'active');
drop policy if exists reports_update_own on public.reports;
create policy reports_update_own on public.reports for update to authenticated
  using (reporter_id = (select auth.uid()) and status = 'active')
  with check (reporter_id = (select auth.uid()) and status = 'active');

-- report_photos
drop policy if exists report_photos_select on public.report_photos;
create policy report_photos_select on public.report_photos for select to authenticated
  using (exists (select 1 from public.reports r where r.id = report_id));
drop policy if exists report_photos_insert on public.report_photos;
create policy report_photos_insert on public.report_photos for insert to authenticated
  with check (exists (select 1 from public.reports r
                       where r.id = report_id and r.reporter_id = (select auth.uid())));
drop policy if exists report_photos_delete on public.report_photos;
create policy report_photos_delete on public.report_photos for delete to authenticated
  using (exists (select 1 from public.reports r
                  where r.id = report_id and r.reporter_id = (select auth.uid())));

-- report_questions (publik) dan report_answer_keys (HANYA pemilik laporan)
drop policy if exists report_questions_select on public.report_questions;
create policy report_questions_select on public.report_questions for select to authenticated
  using (exists (select 1 from public.reports r where r.id = report_id));
drop policy if exists report_questions_insert on public.report_questions;
create policy report_questions_insert on public.report_questions for insert to authenticated
  with check (exists (select 1 from public.reports r
                       where r.id = report_id and r.reporter_id = (select auth.uid())));
drop policy if exists report_questions_delete on public.report_questions;
create policy report_questions_delete on public.report_questions for delete to authenticated
  using (exists (select 1 from public.reports r
                  where r.id = report_id and r.reporter_id = (select auth.uid())));

drop policy if exists report_answer_keys_select on public.report_answer_keys;
create policy report_answer_keys_select on public.report_answer_keys for select to authenticated
  using (exists (select 1 from public.report_questions q
                   join public.reports r on r.id = q.report_id
                  where q.id = question_id and r.reporter_id = (select auth.uid())));
drop policy if exists report_answer_keys_insert on public.report_answer_keys;
create policy report_answer_keys_insert on public.report_answer_keys for insert to authenticated
  with check (exists (select 1 from public.report_questions q
                        join public.reports r on r.id = q.report_id
                       where q.id = question_id and r.reporter_id = (select auth.uid())));
drop policy if exists report_answer_keys_delete on public.report_answer_keys;
create policy report_answer_keys_delete on public.report_answer_keys for delete to authenticated
  using (exists (select 1 from public.report_questions q
                   join public.reports r on r.id = q.report_id
                  where q.id = question_id and r.reporter_id = (select auth.uid())));

-- claims: dilihat pengklaim dan pemilik laporan. Perubahan status HANYA lewat RPC.
drop policy if exists claims_select on public.claims;
create policy claims_select on public.claims for select to authenticated
  using (claimant_id = (select auth.uid())
         or exists (select 1 from public.reports r
                     where r.id = report_id and r.reporter_id = (select auth.uid())));
drop policy if exists claims_insert on public.claims;
create policy claims_insert on public.claims for insert to authenticated
  with check (
    claimant_id = (select auth.uid())
    and status = 'pending'
    and exists (select 1 from public.reports r
                 where r.id = report_id
                   and r.reporter_id <> (select auth.uid())
                   and r.status = 'active')
  );

-- claim_answers & claim_evidence: pengklaim dan pemilik laporan
drop policy if exists claim_answers_select on public.claim_answers;
create policy claim_answers_select on public.claim_answers for select to authenticated
  using (exists (select 1 from public.claims c
                   join public.reports r on r.id = c.report_id
                  where c.id = claim_id
                    and (c.claimant_id = (select auth.uid()) or r.reporter_id = (select auth.uid()))));
drop policy if exists claim_answers_insert on public.claim_answers;
create policy claim_answers_insert on public.claim_answers for insert to authenticated
  with check (exists (select 1 from public.claims c
                       where c.id = claim_id and c.claimant_id = (select auth.uid())
                         and c.status = 'pending'));

drop policy if exists claim_evidence_select on public.claim_evidence;
create policy claim_evidence_select on public.claim_evidence for select to authenticated
  using (exists (select 1 from public.claims c
                   join public.reports r on r.id = c.report_id
                  where c.id = claim_id
                    and (c.claimant_id = (select auth.uid()) or r.reporter_id = (select auth.uid()))));
drop policy if exists claim_evidence_insert on public.claim_evidence;
create policy claim_evidence_insert on public.claim_evidence for insert to authenticated
  with check (exists (select 1 from public.claims c
                       where c.id = claim_id and c.claimant_id = (select auth.uid())
                         and c.status = 'pending'));

-- handovers: peserta boleh melihat status; token tidak bisa dibaca (lihat GRANT)
drop policy if exists handovers_select on public.handovers;
create policy handovers_select on public.handovers for select to authenticated
  using (exists (select 1 from public.claims c
                   join public.reports r on r.id = c.report_id
                  where c.id = claim_id
                    and (c.claimant_id = (select auth.uid()) or r.reporter_id = (select auth.uid()))));

-- reviews: terbuka untuk dibaca; hanya peserta klaim yang selesai boleh menulis
drop policy if exists reviews_select on public.reviews;
create policy reviews_select on public.reviews for select to authenticated using (true);
drop policy if exists reviews_insert on public.reviews;
create policy reviews_insert on public.reviews for insert to authenticated
  with check (
    reviewer_id = (select auth.uid())
    and exists (select 1 from public.claims c
                  join public.reports r on r.id = c.report_id
                 where c.id = claim_id
                   and c.status = 'completed'
                   and ((c.claimant_id = reviewer_id and r.reporter_id = reviewee_id)
                     or (r.reporter_id = reviewer_id and c.claimant_id = reviewee_id)))
  );

-- conversations: hanya dua peserta. Peserta boleh mengubah titik temu saat aktif.
drop policy if exists conversations_select on public.conversations;
create policy conversations_select on public.conversations for select to authenticated
  using ((select auth.uid()) in (reporter_id, claimant_id));
drop policy if exists conversations_update on public.conversations;
create policy conversations_update on public.conversations for update to authenticated
  using ((select auth.uid()) in (reporter_id, claimant_id) and status = 'active')
  with check ((select auth.uid()) in (reporter_id, claimant_id));

-- messages: hanya peserta; kirim hanya saat percakapan aktif dan tidak saling blokir
drop policy if exists messages_select on public.messages;
create policy messages_select on public.messages for select to authenticated
  using (exists (select 1 from public.conversations c
                  where c.id = conversation_id
                    and (select auth.uid()) in (c.reporter_id, c.claimant_id)));
drop policy if exists messages_insert on public.messages;
create policy messages_insert on public.messages for insert to authenticated
  with check (
    sender_id = (select auth.uid())
    and exists (select 1 from public.conversations c
                 where c.id = conversation_id
                   and c.status = 'active'
                   and (select auth.uid()) in (c.reporter_id, c.claimant_id)
                   and not public.is_blocked_between(c.reporter_id, c.claimant_id))
  );
drop policy if exists messages_mark_read on public.messages;
create policy messages_mark_read on public.messages for update to authenticated
  using (sender_id <> (select auth.uid())
         and exists (select 1 from public.conversations c
                      where c.id = conversation_id
                        and (select auth.uid()) in (c.reporter_id, c.claimant_id)))
  with check (sender_id <> (select auth.uid()));

-- user_blocks
drop policy if exists user_blocks_select on public.user_blocks;
create policy user_blocks_select on public.user_blocks for select to authenticated
  using (blocker_id = (select auth.uid()));
drop policy if exists user_blocks_insert on public.user_blocks;
create policy user_blocks_insert on public.user_blocks for insert to authenticated
  with check (blocker_id = (select auth.uid()));
drop policy if exists user_blocks_delete on public.user_blocks;
create policy user_blocks_delete on public.user_blocks for delete to authenticated
  using (blocker_id = (select auth.uid()));

-- user_reports: pelapor melihat dan membuat laporannya sendiri
drop policy if exists user_reports_select on public.user_reports;
create policy user_reports_select on public.user_reports for select to authenticated
  using (reporter_id = (select auth.uid()));
drop policy if exists user_reports_insert on public.user_reports;
create policy user_reports_insert on public.user_reports for insert to authenticated
  with check (reporter_id = (select auth.uid()) and reported_id <> (select auth.uid()));

-- notifications: milik sendiri; dibuat hanya oleh server
drop policy if exists notifications_select on public.notifications;
create policy notifications_select on public.notifications for select to authenticated
  using (user_id = (select auth.uid()));
drop policy if exists notifications_update on public.notifications;
create policy notifications_update on public.notifications for update to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));
drop policy if exists notifications_delete on public.notifications;
create policy notifications_delete on public.notifications for delete to authenticated
  using (user_id = (select auth.uid()));

-- device_tokens: milik sendiri
drop policy if exists device_tokens_select on public.device_tokens;
create policy device_tokens_select on public.device_tokens for select to authenticated
  using (user_id = (select auth.uid()));
drop policy if exists device_tokens_insert on public.device_tokens;
create policy device_tokens_insert on public.device_tokens for insert to authenticated
  with check (user_id = (select auth.uid()));
drop policy if exists device_tokens_update on public.device_tokens;
create policy device_tokens_update on public.device_tokens for update to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));
drop policy if exists device_tokens_delete on public.device_tokens;
create policy device_tokens_delete on public.device_tokens for delete to authenticated
  using (user_id = (select auth.uid()));

-- identity_verifications: pemilik membaca dan mengajukan; persetujuan oleh admin (service role)
drop policy if exists identity_select on public.identity_verifications;
create policy identity_select on public.identity_verifications for select to authenticated
  using (user_id = (select auth.uid()));
drop policy if exists identity_insert on public.identity_verifications;
create policy identity_insert on public.identity_verifications for insert to authenticated
  with check (user_id = (select auth.uid()) and status = 'pending');


-- ---------------------------------------------------------------------
-- 7. HAK AKSES TABEL (lapisan kedua di atas RLS, per kolom bila perlu)
--    anon tidak mendapat apa pun. Tabel baru yang dibuat belakangan perlu GRANT sendiri.
-- ---------------------------------------------------------------------
revoke all on all tables in schema public from anon;
revoke all on all tables in schema public from authenticated;

grant select on public.profiles, public.categories, public.report_photos,
                public.report_questions, public.report_answer_keys, public.claims,
                public.claim_answers, public.claim_evidence, public.reviews,
                public.conversations, public.messages, public.user_blocks,
                public.user_reports, public.notifications, public.device_tokens,
                public.identity_verifications, public.user_private
  to authenticated;
-- reports: semua kolom kecuali tidak ada yang rahasia
grant select on public.reports to authenticated;
-- handovers: SEMUA kolom kecuali qr_token
grant select (id, claim_id, status, qr_expires_at, scanned_by, completed_at, created_at)
  on public.handovers to authenticated;

grant update (full_name, avatar_path)                       on public.profiles     to authenticated;
grant update (phone, student_id, notify_push, notify_email) on public.user_private to authenticated;

-- Kolom id ikut diizinkan: aplikasi membuat UUID di sisi klien lebih dulu karena
-- path foto/bukti memuat id laporan/klaim (mis. <user_id>/<report_id>/foto.jpg).
grant insert (id, reporter_id, type, category_id, title, description, location_name,
              lat, lng, event_at, custody_note) on public.reports to authenticated;
grant update (category_id, title, description, location_name, lat, lng, event_at, custody_note)
  on public.reports to authenticated;

grant insert (report_id, storage_path, sort_order)   on public.report_photos      to authenticated;
grant delete                                         on public.report_photos      to authenticated;
grant insert (id, report_id, question, sort_order)   on public.report_questions   to authenticated;
grant delete                                         on public.report_questions   to authenticated;
grant insert (question_id, answer)                   on public.report_answer_keys to authenticated;
grant delete                                         on public.report_answer_keys to authenticated;

grant insert (id, report_id, claimant_id, message)   on public.claims             to authenticated;
grant insert (claim_id, question_id, answer)         on public.claim_answers      to authenticated;
grant insert (claim_id, storage_path)                on public.claim_evidence     to authenticated;

grant insert (claim_id, reviewer_id, reviewee_id, rating, comment)
  on public.reviews to authenticated;

grant update (meeting_name, meeting_lat, meeting_lng, meeting_at)
  on public.conversations to authenticated;
grant insert (conversation_id, sender_id, kind, body, media_path)
  on public.messages to authenticated;
grant update (read_at) on public.messages to authenticated;

grant insert (blocker_id, blocked_id) on public.user_blocks to authenticated;
grant delete                          on public.user_blocks to authenticated;
grant insert (reporter_id, reported_id, conversation_id, reason, details)
  on public.user_reports to authenticated;

grant update (is_read) on public.notifications to authenticated;
grant delete           on public.notifications to authenticated;

grant insert (user_id, token, platform) on public.device_tokens to authenticated;
grant update (token, platform)          on public.device_tokens to authenticated;
grant delete                            on public.device_tokens to authenticated;

grant insert (user_id, doc_type, doc_path, selfie_path)
  on public.identity_verifications to authenticated;


-- ---------------------------------------------------------------------
-- 8. STORAGE (bucket + kebijakan)
--    Konvensi path (kolom pertama = pemilik/identitas yang diperiksa kebijakan):
--      avatars         : <user_id>/<nama_file>
--      report-photos   : <user_id>/<report_id>/<nama_file>
--      claim-evidence  : <user_id_pengklaim>/<claim_id>/<nama_file>
--      chat-media      : <conversation_id>/<user_id_pengirim>/<nama_file>
--      identity-docs   : <user_id>/<nama_file>
-- ---------------------------------------------------------------------
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types) values
  ('avatars',        'avatars',        true,  2097152, array['image/jpeg','image/png','image/webp']),
  ('report-photos',  'report-photos',  true,  5242880, array['image/jpeg','image/png','image/webp']),
  ('claim-evidence', 'claim-evidence', false, 5242880, array['image/jpeg','image/png','image/webp']),
  ('chat-media',     'chat-media',     false, 5242880, array['image/jpeg','image/png','image/webp']),
  ('identity-docs',  'identity-docs',  false, 5242880, array['image/jpeg','image/png','image/webp'])
on conflict (id) do nothing;

-- avatars & report-photos: bisa dibaca semua pengguna login; tulis hanya di folder sendiri
drop policy if exists "temuin avatars read" on storage.objects;
create policy "temuin avatars read" on storage.objects for select to authenticated
  using (bucket_id = 'avatars');
drop policy if exists "temuin avatars write" on storage.objects;
create policy "temuin avatars write" on storage.objects for insert to authenticated
  with check (bucket_id = 'avatars' and (storage.foldername(name))[1] = (select auth.uid())::text);
drop policy if exists "temuin avatars update" on storage.objects;
create policy "temuin avatars update" on storage.objects for update to authenticated
  using (bucket_id = 'avatars' and (storage.foldername(name))[1] = (select auth.uid())::text);
drop policy if exists "temuin avatars delete" on storage.objects;
create policy "temuin avatars delete" on storage.objects for delete to authenticated
  using (bucket_id = 'avatars' and (storage.foldername(name))[1] = (select auth.uid())::text);

drop policy if exists "temuin report-photos read" on storage.objects;
create policy "temuin report-photos read" on storage.objects for select to authenticated
  using (bucket_id = 'report-photos');
drop policy if exists "temuin report-photos write" on storage.objects;
create policy "temuin report-photos write" on storage.objects for insert to authenticated
  with check (bucket_id = 'report-photos' and (storage.foldername(name))[1] = (select auth.uid())::text);
drop policy if exists "temuin report-photos delete" on storage.objects;
create policy "temuin report-photos delete" on storage.objects for delete to authenticated
  using (bucket_id = 'report-photos' and (storage.foldername(name))[1] = (select auth.uid())::text);

-- claim-evidence: pengklaim dan pemilik laporan
drop policy if exists "temuin claim-evidence read" on storage.objects;
create policy "temuin claim-evidence read" on storage.objects for select to authenticated
  using (
    bucket_id = 'claim-evidence'
    and ((storage.foldername(name))[1] = (select auth.uid())::text
         or exists (select 1 from public.claims c
                      join public.reports r on r.id = c.report_id
                     where c.id::text = (storage.foldername(name))[2]
                       and r.reporter_id = (select auth.uid())))
  );
drop policy if exists "temuin claim-evidence write" on storage.objects;
create policy "temuin claim-evidence write" on storage.objects for insert to authenticated
  with check (bucket_id = 'claim-evidence' and (storage.foldername(name))[1] = (select auth.uid())::text);
drop policy if exists "temuin claim-evidence delete" on storage.objects;
create policy "temuin claim-evidence delete" on storage.objects for delete to authenticated
  using (bucket_id = 'claim-evidence' and (storage.foldername(name))[1] = (select auth.uid())::text);

-- chat-media: hanya dua peserta percakapan
drop policy if exists "temuin chat-media read" on storage.objects;
create policy "temuin chat-media read" on storage.objects for select to authenticated
  using (
    bucket_id = 'chat-media'
    and exists (select 1 from public.conversations c
                 where c.id::text = (storage.foldername(name))[1]
                   and (select auth.uid()) in (c.reporter_id, c.claimant_id))
  );
drop policy if exists "temuin chat-media write" on storage.objects;
create policy "temuin chat-media write" on storage.objects for insert to authenticated
  with check (
    bucket_id = 'chat-media'
    and (storage.foldername(name))[2] = (select auth.uid())::text
    and exists (select 1 from public.conversations c
                 where c.id::text = (storage.foldername(name))[1]
                   and c.status = 'active'
                   and (select auth.uid()) in (c.reporter_id, c.claimant_id))
  );

-- identity-docs: hanya pemilik (admin memeriksa lewat dashboard/service role)
drop policy if exists "temuin identity-docs read" on storage.objects;
create policy "temuin identity-docs read" on storage.objects for select to authenticated
  using (bucket_id = 'identity-docs' and (storage.foldername(name))[1] = (select auth.uid())::text);
drop policy if exists "temuin identity-docs write" on storage.objects;
create policy "temuin identity-docs write" on storage.objects for insert to authenticated
  with check (bucket_id = 'identity-docs' and (storage.foldername(name))[1] = (select auth.uid())::text);
drop policy if exists "temuin identity-docs delete" on storage.objects;
create policy "temuin identity-docs delete" on storage.objects for delete to authenticated
  using (bucket_id = 'identity-docs' and (storage.foldername(name))[1] = (select auth.uid())::text);


-- ---------------------------------------------------------------------
-- 9. REALTIME (chat dan notifikasi langsung)
-- ---------------------------------------------------------------------
do $$
declare t text;
begin
  if exists (select 1 from pg_publication where pubname = 'supabase_realtime') then
    foreach t in array array['messages', 'notifications', 'conversations'] loop
      if not exists (select 1 from pg_publication_tables
                      where pubname = 'supabase_realtime'
                        and schemaname = 'public' and tablename = t) then
        execute format('alter publication supabase_realtime add table public.%I', t);
      end if;
    end loop;
  end if;
end $$;


-- ---------------------------------------------------------------------
-- 10. ISI ULANG PENGGUNA YANG SUDAH ADA (bila proyek sudah punya akun)
-- ---------------------------------------------------------------------
insert into public.profiles (id, full_name)
select u.id,
       left(coalesce(nullif(u.raw_user_meta_data->>'full_name', ''),
                     nullif(u.raw_user_meta_data->>'name', ''),
                     split_part(coalesce(u.email, ''), '@', 1)), 100)
  from auth.users u
on conflict (id) do nothing;

insert into public.user_private (user_id)
select u.id from auth.users u
on conflict (user_id) do nothing;

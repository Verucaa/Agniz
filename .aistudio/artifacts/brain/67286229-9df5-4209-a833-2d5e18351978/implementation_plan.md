# Aplikasi Musik Independen Berbasis Metrolist (Liquid Glass Edition)

Rencana kerja bertahap untuk mengimpor fondasi open-source `MetrolistGroup/Metrolist` dari GitHub, mengaudit dan mendokumentasikan arsitektur aktualnya, menyelaraskan build agar berjalan stabil di lingkungan Android AI Studio, lalu menghadirkan identitas brand baru dengan antarmuka **Liquid Glass** tanpa menghapus fitur maupun atribusi upstream.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> Sebelum kode sumber diubah atau diimpor, tinjau keputusan yang sudah dikonfirmasi berikut beserta tiga catatan teknis/lisensi penting di bawah ini. Setelah disetujui, eksekusi akan dimulai secara bertahap dari **Phase 1 (Impor & Audit Faktual)** lalu **Phase 2 (Dokumentasi)** sebelum masuk ke perubahan rebranding dan UI.

### Keputusan Terkonfirmasi (Dari Klarifikasi)
- **Fondasi Codebase:** Mengimpor langsung dari `https://github.com/MetrolistGroup/Metrolist.git` dan mempertahankan arsitektur serta fitur yang relevan (tidak membangun ulang dari nol).
- **Sumber Audio & Katalog:** Menggunakan library dan integrasi katalog/streaming yang sudah tersedia di source code upstream `Metrolist`.
- **Arah Visual & Tema:** **Liquid Glass** — permukaan kaca translusen berlapis dengan kedalaman blur, tepian spekular halus, dan pendaran warna adaptif dari sampul album.
- **Penyimpanan Data:** Mengikuti mekanisme persistensi bawaan upstream `Metrolist` (Room lokal untuk library, playlist, favorit, riwayat putar, metadata unduhan, dan cache) tanpa memaksakan backend baru.

### Catatan & Risiko Kritis yang Perlu Diketahui
> [!WARNING]
> **1. Penyesuaian Lingkungan Build & Struktur KMP:** Berdasarkan informasi upstream terbaru, `Metrolist` telah berkembang ke arsitektur **Kotlin Multiplatform (KMP)** dengan modul terpisah untuk logika bersama, target Android, target Desktop, protokol *Listen Together*, serta decoder native. Sementara itu, runtime Android AI Studio mewajibkan satu APK debug dari modul aplikasi utama standar tanpa product flavors, menggunakan toolchain tetap (Android SDK 36, AGP 9.1.1, Kotlin 2.4.21, keystore bawaan). Target non-Android atau komponen native NDK/CMake yang memblokir kompilasi akan diisolasi secara minimal agar build Android dapat berjalan di emulator tanpa membuang fitur inti.

> [!NOTE]
> **2. Akses GitHub & Dependensi Eksternal:** Pada awal eksekusi, agen akan mencoba menarik repository `MetrolistGroup/Metrolist` ke workspace. Jika lingkungan container membatasi akses kloning Git keluar atau gagal mengunduh artefak eksternal (seperti library JitPack `innertubex`/`quackjs`), impor perlu dilakukan lewat fitur impor GitHub/unggah arsip pada workspace AI Studio sebelum audit mendalam dilanjutkan.

> [!WARNING]
> **3. Lisensi GPL-3.0 & Kebijakan Distribusi Google Play:** `Metrolist` dirilis di bawah lisensi **GNU General Public License v3.0 (GPL-3.0)**. Seluruh pemberitahuan lisensi, hak cipta, dan atribusi upstream wajib dipertahankan di repository dan halaman About aplikasi. Selain itu, klien tidak resmi berbasis endpoint internal YouTube Music umumnya tidak lolos peninjauan Google Play Store; distribusi direkomendasikan sebagai rilis open-source/APK independen sesuai ketentuan GPL-3.0.

### Pilihan Terbuka (Dengan Default Rekomendasi)
- **Nama Brand & Identitas Baru (Phase 3):** Belum ditentukan. Default sementara yang disarankan adalah **Lumina** (atau **Auralis**) — Anda dapat menyebutkan nama aplikasi pilihan sendiri sebelum memasuki Phase 3.
- **Batas Persetujuan Antar-Fase:** Secara default, eksekusi tahap pertama setelah rencana ini disetujui mencakup **impor repository + laporan audit aktual berbasis source code nyata (Phase 1)** dan langsung dilanjutkan ke **dokumentasi proyek (Phase 2)** atau berhenti untuk konfirmasi sebelum **rebranding & refactor UI (Phase 3–4)**.

---

## 1. Overview & Core Concept

- **What It Does:** Menghadirkan aplikasi pemutar dan eksplorasi musik Android independen yang mempertahankan kapabilitas inti upstream `Metrolist`—pencarian katalog, beranda rekomendasi, pemutaran latar belakang berbasis Media3/ExoPlayer, antrean interaktif, lirik tersinkronisasi, manajemen playlist/favorit, serta riwayat dan caching offline—yang dibalut ulang dengan identitas brand tersendiri dan bahasa desain **Liquid Glass** yang modern dan tenang.
- **Target Audience / Persona:** Pendengar musik harian di Android yang menginginkan kontrol penuh atas perpustakaan lokal/playlist, tampilan penuh kedalaman visual yang bereaksi terhadap sampul album, serta proyek open-source terdokumentasi rapi yang mudah dikembangkan secara bertahap.
- **Key Value:** Memanfaatkan kematangan mesin pemutaran dan lapisan integrasi upstream tanpa kehilangan keterbacaan arsitektur—setiap fase terdokumentasi jelas, terukur dampaknya, dan mempertahankan kepatuhan penuh terhadap lisensi upstream.

---

## 2. User Experience & Visual Design

### Key User Flows
1. **Peluncuran Pertama & Beranda (Home):** Pengguna disambut splash screen minimalis bertema kaca gelap yang bertransisi halus ke beranda *edge-to-edge*. Latar belakang memancarkan gradien ambient halus; bagian atas memuat sapaan kontekstual serta filter mood berbentuk pil kaca translusen, diikuti grid *Quick Picks*, rilisan terbaru, dan rak album horizontal.
2. **Pencarian & Penemuan (Search):** Mengetuk ikon pencarian pada floating glass bottom bar membuka bilah cari mengambang dengan filter kategori (Lagu, Album, Artis, Playlist) serta riwayat pencarian lokal yang dapat dikelola atau dihapus dengan satu ketukan.
3. **Pemutaran & Mini Player Mengambang:** Mengetuk lagu langsung memutarnya melalui layanan Media3 latar belakang dan memunculkan **Floating Glass Mini Player** tepat di atas bilah navigasi (dengan padding aman terhadap gesture bar sistem). Pengguna dapat play/pause, melewati lagu, atau mengusap ke atas untuk membuka layar **Full Music Player**.
4. **Full Music Player, Antrean & Lirik:** Sampul album tampil besar sebagai pusat perhatian dengan pendaran warna dinamis (*ambient radial aura*) di belakangnya. Panel kontrol, scrubber durasi, tombol shuffle/repeat, serta sheet **Up Next (Antrean)** dan **Synced Lyrics** menggunakan permukaan kaca berlapis dengan keterbacaan teks tinggi dan guliran lirik otomatis mengikuti posisi lagu.
5. **Perpustakaan & Playlist (Library):** Menampilkan tab/chip koleksi tersimpan (Favorit, Playlist, Artis, Album, Riwayat Putar, Unduhan/Cache) yang dibaca langsung dari database Room upstream, lengkap dengan aksi membuat, mengedit urutan, dan menghapus playlist.
6. **Pengaturan & Halaman About (Settings):** Mengelompokkan pengaturan tampilan (intensitas efek kaca, mode gelap/AMOLED, aksen dinamis), audio & pemutaran, caching/penyimpanan, akun/sinkronisasi bawaan upstream, serta halaman **About** berisi informasi brand baru, versi, atribusi `MetrolistGroup/Metrolist`, dan ringkasan lisensi GPL-3.0.

### Visual Identity & Theme
- **Aesthetic Direction:** **Liquid Glass Atmospheric** — gelap yang jernih, cair, dan sinematik, menghindari kesan datar atau kartu abu-abu generik. Kedalaman dibangun melalui tumpukan bidang semi-transparan, refraksi/blur lembut, dan sorotan tepian tipis seolah cahaya melintas di atas lensa kaca buram.
- **Color Palette & Mood:** Dominasi latar gelap malam agar sampul album menjadi sumber cahaya utama, didukung palet semantik terpusat di tema Material 3:
  - *Canvas Utama (`--background` / deep obsidian):* Nada biru-arang sangat gelap untuk kedalaman tinggi (plus opsi hitam pekat AMOLED di Settings).
  - *Permukaan Kaca Lapis 1 & 2 (`--surface-container`, `--surface-glass`):* Lapisan putih/tint-sampul dengan opasitas terkalibrasi rendah (8%–18%) sehingga konten di belakang tetap terasa tanpa menurunkan kontras teks.
  - *Tepian Spekular (`--outline-variant` / glass rim):* Gradien garis tipis 1dp dari terang lembut di sudut kiri-atas ke transparan di kanan-bawah untuk meniru pantulan cahaya tepi kaca.
  - *Aksen Dinamis (`--primary`, `--secondary`, `--tertiary`):* Diekstraksi secara adaptif dari sampul album yang sedang diputar, dengan warna bawaan safir-sian dingin yang cerah saat belum ada lagu aktif.
  - *Teks & Ikon (`--on-background`, `--on-surface`, `--on-surface-variant`):* Putih lembut kontras tinggi (≥ 4.5:1) untuk judul dan lirik aktif; abu-abu translusen untuk metadata sekunder.
- **Typography & Hierarchy:** Memasangkan font display geometris-humanis yang tegas namun bersih (diunduh dan dibundel secara lokal sebagai aset font) untuk judul layar, header album, dan baris lirik aktif, dengan font sans-serif netral berjarak baca lega untuk daftar lagu, metadata artis, durasi (*tabular numerals* agar angka waktu tidak bergeser saat berdetak), dan label kontrol. Semua ukuran memakai skala `sp` agar ramah terhadap pengaturan ukuran huruf perangkat.
- **Component Styling & Layout:**
  - Floating bottom navigation bar berbentuk kapsul kaca membulat penuh dengan indikator pil aktif bercahaya lembut (beralih ke **Navigation Rail** kaca vertikal pada layar lebar/tablet/foldable).
  - Floating mini player terpisah dengan celah ritmis 8dp grid tepat di atas navigasi bawah.
  - Kartu album dan playlist dengan sudut membulat lembut, rim kaca tipis, dan hierarki vertikal yang lapang.
  - Seluruh elemen interaktif wajib memiliki target sentuh minimal **48dp × 48dp**, `contentDescription` deskriptif untuk TalkBack, serta menghormati `enableEdgeToEdge()` dan `WindowInsets` (status bar, notch, dan gesture navigation bar).

### Interactive Feedback & Motion
- Transisi antar-tab, buka/tutup mini player ke full player, serta sheet antrean dan lirik memakai **spring physics** responsif (di bawah 300ms untuk interaksi mikro).
- Perubahan sampul album memicu **crossfade warna ambient** yang halus agar mata tidak terkejut saat berganti lagu.
- Setiap ketukan memberikan umpan balik ripple/skala mikro yang jelas (tanpa tombol mati).
- Kondisi memuat (*loading*), daftar kosong (*empty state*), offline, dan kegagalan streaming dilengkapi skeleton kaca berkilau, ikon ilustratif, pesan yang mudah dipahami, dan tombol coba ulang.

---

## 3. Key Product Decisions & Trade-Offs

- **Import & Evolusi Bertahap vs Bangun Ulang dari Nol**
  - *Chosen Approach:* Mengimpor repository `MetrolistGroup/Metrolist` dan melakukan refactor bertahap hanya pada area yang diperlukan per fase.
  - *Why:* Sesuai prinsip proyek pengguna untuk mempertahankan engine playback, klien katalog, penyedia lirik, dan skema Room yang sudah teruji sambil meminimalkan risiko regresi.
  - *Alternatives Considered:* Membangun pemutar musik dari nol menggunakan template kosong; ditolak karena pengguna secara eksplisit meminta fondasi dan library upstream `Metrolist`.

- **Penyelarasan Struktur KMP Upstream ke Runtime Android AI Studio**
  - *Chosen Approach:* Mengaudit struktur modul aktual setelah impor, lalu menjaga seluruh logika inti Android tetap aktif sambil memastikan modul aplikasi utama tetap memproduksi APK pada jalur standar tanpa product flavors, serta mengisolasi target desktop/iOS atau blok native NDK bila menghambat kompilasi container.
  - *Why:* Toolchain AI Studio hanya membangun dan memasang APK Android dari jalur tetap dengan keystore bawaan; menyelaraskan hanya lapisan pembungkus build menjaga kode inti tetap dekat dengan upstream.
  - *Alternatives Considered:* Memaksa kompilasi penuh multiplatform (desktop JAR/Skiko/native iOS) di dalam container Android; tidak didukung oleh lingkungan runtime.

- **Strategi Rendering Liquid Glass Lintas Versi Android**
  - *Chosen Approach:* Membuat lapisan komponen kaca abstrak terpusat—menggunakan efek blur grafis nyata berbasis `RenderEffect` pada Android 12+ (API 31+), dan *fallback* frosted translucency (gradien berlapis + opasitas lebih rapat + specular border halus) pada Android 7–11 (API 24–30).
  - *Why:* Menjamin estetika Liquid Glass tetap autentik di perangkat modern sekaligus menjaga performa halus (tanpa frame drop atau crash) dan keterbacaan tinggi di perangkat lama (`minSdk 24`).
  - *Alternatives Considered:* Menggunakan blur CPU berat pada semua API level; ditolak karena boros baterai dan menyebabkan lag saat menggulir daftar panjang.

- **Persistensi Data Menggunakan Skema Room Upstream**
  - *Chosen Approach:* Mempertahankan database Room dan preferensi DataStore/settings yang sudah digunakan di `Metrolist`.
  - *Why:* Menghindari migrasi destruktif, menjaga kompatibilitas fitur riwayat/playlist/cache bawaan, dan sesuai jawaban klarifikasi pengguna.
  - *Alternatives Considered:* Mengganti penyimpanan ke Firebase Firestore dengan login Google; ditolak karena pengguna memilih mengikuti source code upstream.

- **Kepatuhan Lisensi & Manajemen Risiko Perubahan**
  - *Chosen Approach:* Menyimpan utuh lisensi GPL-3.0 dan kredit upstream sejak hari pertama, tidak melakukan penghapusan fitur tanpa alasan teknis tertulis, dan menjalankan tiap fase secara terisolasi.
  - *Why:* Memenuhi kewajiban hukum open-source GPL-3.0 serta memudahkan review dan sinkronisasi patch upstream di masa depan.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram
Model arsitektur target setelah impor dan adaptasi (akan diverifikasi serta diperbarui dengan kondisi persis di Phase 1–2):

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    Presentation Layer (Jetpack Compose)                 │
│  ┌───────────────────────────────────────────────────────────────────┐  │
│  │ Liquid Glass Design System (Theme, GlassSurface, AmbientBackdrop, │  │
│  │ Dynamic Album Palette, Bundled Typography, Adaptive Window Size)  │  │
│  └───────────────────────────────────────────────────────────────────┘  │
│    Home   │   Search   │   Library   │   Playlist   │   Settings/About  │
│  ┌───────────────────────────────────────────────────────────────────┐  │
│  │ Floating Glass Mini Player  <── expand ──>  Full Player / Lyrics  │  │
│  └───────────────────────────────────────────────────────────────────┘  │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │ StateFlow / UI Events
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                 State & Orchestration (ViewModels / DI)                 │
│     HomeVM   │   SearchVM   │   LibraryVM   │   PlayerConnection        │
└──────────────────┬───────────────────────────────────┬──────────────────┘
                   │                                   │
                   ▼                                   ▼
┌────────────────────────────────────┐  ┌─────────────────────────────────┐
│     Domain & Media Engine          │  │     Upstream Data Layer         │
│  ┌──────────────────────────────┐  │  │  ┌───────────────────────────┐  │
│  │ Media3 / ExoPlayer Service   │  │  │  │ Room Database (Upstream)  │  │
│  │ MediaSession · Queue · Focus │  │  │  │ Songs · Albums · Artists  │  │
│  │ Audio Cache & Offline State  │  │  │  │ Playlists · History       │  │
│  └──────────────────────────────┘  │  │  └───────────────────────────┘  │
│  ┌──────────────────────────────┐  │  │  ┌───────────────────────────┐  │
│  │ Lyrics Aggregator            │  │  │  │ Preferences / Settings    │  │
│  │ (Provider bawaan upstream)   │  │  │  │ Theme · Glass · Audio     │  │
│  └──────────────────────────────┘  │  │  └───────────────────────────┘  │
└──────────────────┬─────────────────┘  └────────────────┬────────────────┘
                   │                                     │
                   └──────────────────┬──────────────────┘
                                      ▼
┌─────────────────────────────────────────────────────────────────────────┐
│               External Upstream Client Libraries                        │
│      InnerTube / InnerTubeX API Client   ·   External Lyrics APIs       │
└─────────────────────────────────────────────────────────────────────────┘
```

### Data Model & State (Tingkat Konseptual)
Mengikuti entitas inti bawaan upstream `Metrolist` (detail kolom, relasi, dan indeks aktual akan didokumentasikan pada dokumen Struktur Database di Phase 2 setelah inspeksi kode nyata):
- **Media Entities:** Entitas lagu, album, artis, dan tabel relasi silang (many-to-many) untuk metadata katalog serta status favorit/disukai.
- **Playlist Entities:** Header playlist (lokal maupun tersinkronisasi upstream) beserta entitas pemetaan posisi urutan lagu.
- **Playback History & Search History:** Log pemutaran untuk statistik/rekomendasi cepat dan riwayat kata kunci pencarian lokal.
- **Format & Cache Metadata:** Informasi stream/format audio, status unduhan lokal, dan entitas lirik yang sudah di-cache agar dapat tampil ulang secara cepat.
- **User Preferences:** Pengaturan persisten untuk mode tema, intensitas transparansi/efek Liquid Glass, kualitas audio, opsi lirik, serta preferensi pemutaran.

### Interactive Component & State Mapping
- **Navigation Shell (Floating Glass Bar / Navigation Rail):** Memetakan destinasi utama (`Home`, `Search`, `Library`) dan menangani backstack secara aman dengan inset navigasi sistem.
- **Discovery Feeds & Mood Chips (Home):** Memilih chip memicu permintaan filter ulang ke client upstream dengan status `Loading`, `Success`, dan `Error` + aksi muat ulang tanpa menghapus data cache sebelum respons baru berhasil.
- **Search Input & Filter Tabs (Search):** Input teks dengan *debounce* memicu kueri pencarian upstream dan menyimpan riwayat pencarian ke Room saat dieksekusi; tombol hapus memperbarui daftar secara reaktif.
- **Track & Playlist Actions (Lists / Library / Context Sheet):** Mengetuk item mengirim antrean ke `PlayerConnection` (Media3); menu aksi mengelola tambah ke antrean, toggle favorit, simpan ke playlist, buat playlist baru, dan buka detail artis/album.
- **Floating Mini Player & Full Player Sheet:** Berlangganan aliran state pemutaran Media3 (lagu aktif, status play/pause, buffering, posisi, durasi, shuffle/repeat). Gestur seek, skip, dan reorder antrean langsung memperbarui controller Media3 tanpa manipulasi state palsu.
- **Lyrics Panel:** Otomatis mencocokkan lagu aktif dengan cache lirik lokal lalu provider lirik upstream; menyorot baris aktif secara sinkron berdasarkan timestamp pemutaran dan mendukung *tap-to-seek* bila lirik bertanda waktu tersedia.
- **Settings & Liquid Glass Controls:** Toggle preferensi langsung tersimpan secara persisten dan memperbarui token tampilan (blur/opasitas, mode gelap/AMOLED, aksen dinamis) secara real-time di seluruh aplikasi.

### Alur Eksekusi Bertahap (Phase 1 → Phase 7)

```
┌──────────────────┐   ┌──────────────────┐   ┌──────────────────┐
│ PHASE 1          │──▶│ PHASE 2          │──▶│ PHASE 3          │
│ Import Repo &    │   │ 7 Dokumen Proyek │   │ Adaptasi Build & │
│ Audit Aktual     │   │ (Berbasis Fakta) │   │ Rebranding +     │
│ (Zero Asumsi)    │   │                  │   │ Atribusi GPL-3.0 │
└──────────────────┘   └──────────────────┘   └────────┬─────────┘
                                                       │
┌──────────────────┐   ┌──────────────────┐   ┌────────▼─────────┐
│ PHASE 6          │◀──│ PHASE 5          │◀──│ PHASE 4          │
│ Build Check &    │   │ Stabilisasi      │   │ Sistem Desain &  │
│ JVM/Robolectric  │   │ Fitur, Error &   │   │ UI/UX Liquid     │
│ Regression Test  │   │ Performa Blur    │   │ Glass            │
└────────┬─────────┘   └──────────────────┘   └──────────────────┘
         │
         ▼
┌──────────────────┐
│ PHASE 7          │
│ Release Prep,    │
│ Changelog &      │
│ Panduan CI/CD    │
└──────────────────┘
```

- **Deliverable Dokumentasi (Phase 2):** Ringkasan Proyek, Arsitektur Sistem, Analisis Codebase, Struktur Database, Dokumentasi API & Integrasi, Roadmap Fitur, dan Panduan Pengembangan (seluruhnya diisi dari hasil inspeksi nyata kode `Metrolist` hasil impor, bukan perkiraan).
- **Verifikasi Lingkungan (Phase 6):** Kompilasi via `compile_applet`, pengujian unit/JVM (Robolectric) untuk alur dan state utama, serta pemeriksaan kepatuhan aksesibilitas dan safe-area insets. Pengujian instrumented/ADB tidak dijalankan karena tidak tersedia di lingkungan cloud ini.

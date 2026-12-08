# KMID Mobile

Aplikasi Android untuk pengunjung dan pendaftar Komunitas Mahasiswa Inovasi Digital (KMID) UGM. Proyek UAS Praktikum Pemrograman Perangkat Bergerak Dasar, kelas B2.

Admin dan staf manajerial tetap memakai website KMID (Laravel). Aplikasi ini mengambil data dari API website tersebut.

## Fitur
**Pengunjung (tanpa login)**
- Beranda, About (struktur kepengurusan dari server), Activities (simpan agenda ke kalender), Impact
- Information, daftar berita dengan filter kategori, tag, dan pencarian, detail berita
- Join KMID dan unduh guidebook

**Pendaftar**
- Daftar akun dengan email UGM dan verifikasi kode OTP, masuk, lupa kata sandi
- Formulir open recruitment tiga langkah: data diri, pilihan divisi, berkas dan kontak (unggah CV)
- Status pendaftaran, pilih slot wawancara, pengumuman, unggah surat komitmen, riwayat, konfirmasi lewat WhatsApp

## Teknologi
Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel + StateFlow, Retrofit + OkHttp + Gson, Coil. Autentikasi memakai token Laravel Sanctum.

## Cara menjalankan
1. Jalankan backend website KMID di laptop: `php artisan serve` (port 8000).
2. Buka folder proyek ini di Android Studio, tunggu Gradle sync.
3. Run di emulator. Alamat API sudah diatur ke `http://10.0.2.2:8000/api/v1/` di `app/build.gradle.kts` (`BASE_URL`).
4. Untuk HP fisik, ganti `BASE_URL` ke IP laptop di jaringan yang sama.

## Struktur
```
app/src/main/java/com/pad24/kmidmobile/
  MainActivity.kt        drawer + NavHost
  data/remote/           KmidApi, ApiClient, ApiModels, TokenStore
  ui/viewmodel/          AuthViewModel, BeritaViewModel, KontenViewModel, OprecViewModel, UiState
  ui/screens/            layar pengunjung, auth/, PortalPendaftarScreen
  ui/components/         komponen yang dipakai ulang
  ui/theme/Theme.kt      warna dan tipografi
```

## Tautan
- Video demo: https://youtu.be/CtxMvamJylw
- APK: lihat halaman Releases repo ini

## Tim
| Nama | NIM | Peran |
|---|---|---|
| Muhammad Ardra Wirya Krisnayadi Putra | 25/555857/SV/25856 | Project Manager |
| Ahmad Tariq Hifzhillah | 25/564644/SV/26849 | UI/UX |
| Kenzie Ahmad Haidar | 25/566597/SV/27101 | Front End |
| Ganendra Allexa Sava | 25/567684/SV/27231 | Back End |

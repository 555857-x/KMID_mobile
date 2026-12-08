package com.pad24.kmidmobile.data.remote

import com.google.gson.annotations.SerializedName

/*
 * Bentuk JSON dari API Laravel (routes/api.php, prefix /api/v1).
 * Semua field dibuat nullable/default supaya aman kalau backend menambah atau mengosongkan field.
 */

// ---------- Auth ----------

data class UserDto(
    val id: Long = 0,
    val name: String? = null,
    val email: String = "",
    val role: String = "pendaftar",
)

data class LoginRequest(
    val email: String,
    val password: String,
    @SerializedName("device_name") val deviceName: String = "android",
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
)

data class EmailRequest(val email: String)

data class OtpVerifyRequest(val email: String, val code: String)

data class ResendRequest(val email: String, val purpose: String) // "register" | "reset"

data class ResetPasswordRequest(
    @SerializedName("reset_token") val resetToken: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
)

data class TokenResponse(
    val token: String,
    val user: UserDto,
    val message: String? = null,
)

data class OtpSentResponse(
    val message: String? = null,
    val email: String = "",
    @SerializedName("masked_email") val maskedEmail: String? = null,
    @SerializedName("ttl_minutes") val ttlMinutes: Int = 5,
    @SerializedName("resend_wait") val resendWait: Int = 60,
)

data class ResetTokenResponse(
    val message: String? = null,
    @SerializedName("reset_token") val resetToken: String,
)

data class MeResponse(val user: UserDto)

data class MessageResponse(
    val message: String? = null,
    @SerializedName("resend_wait") val resendWait: Int? = null,
)

/** Bentuk error Laravel: {"message": "...", "errors": {"email": ["..."]}} */
data class ApiErrorBody(
    val message: String? = null,
    val errors: Map<String, List<String>>? = null,
)

// ---------- Berita & konten ----------

data class BeritaDto(
    val id: Long = 0,
    val slug: String = "",
    val judul: String = "",
    val kategori: String = "",
    @SerializedName("kategori_label") val kategoriLabel: String = "",
    val badge: String = "",
    val lokasi: String? = null,
    val ringkasan: String? = null,
    @SerializedName("cover_url") val coverUrl: String? = null,
    val tags: List<String> = emptyList(),
    @SerializedName("is_featured") val isFeatured: Boolean = false,
    val tanggal: String = "",
    @SerializedName("menit_baca") val menitBaca: Int = 1,
    val isi: String? = null,
    val paragraf: List<String>? = null,
)

data class PageMeta(
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page") val lastPage: Int = 1,
    @SerializedName("per_page") val perPage: Int = 10,
    val total: Int = 0,
)

data class KategoriDto(val key: String, val label: String)

data class BeritaListResponse(
    val data: List<BeritaDto> = emptyList(),
    val meta: PageMeta = PageMeta(),
    val kategori: List<KategoriDto> = emptyList(),
    @SerializedName("popular_tags") val popularTags: List<String> = emptyList(),
)

data class BeritaDetailResponse(
    val data: BeritaDto,
    val related: List<BeritaDto> = emptyList(),
)

data class InformationResponse(
    val carousel: List<BeritaDto> = emptyList(),
    val kompetisi: List<BeritaDto> = emptyList(),
    @SerializedName("kompetisi_meta") val kompetisiMeta: PageMeta = PageMeta(),
    @SerializedName("info_kompetisi") val infoKompetisi: List<InfoKompetisiDto> = emptyList(),
)

/** Info kompetisi nasional (dikelola admin web, menu Info Kompetisi). */
data class InfoKompetisiDto(
    val id: Long = 0,
    val title: String = "",
    val description: String? = null,
    val organizer: String? = null,
    val year: Int? = null,
    val deadline: String? = null,
    val notes: String? = null,
    val link: String? = null,
    @SerializedName("link_label") val linkLabel: String? = null,
)

data class ActivitiesResponse(
    val galeri: List<BeritaDto> = emptyList(),
    @SerializedName("galeri_meta") val galeriMeta: PageMeta = PageMeta(),
)

data class ImpactResponse(
    val prestasi: List<BeritaDto> = emptyList(),
    @SerializedName("prestasi_meta") val prestasiMeta: PageMeta = PageMeta(),
    @SerializedName("prestasi_lidm") val prestasiLidm: List<PrestasiLidmDto> = emptyList(),
)

/** Prestasi LIDM (dikelola admin web, menu Prestasi LIDM). */
data class PrestasiLidmDto(
    val id: Long = 0,
    val title: String = "",
    val description: String? = null,
    val medal: String? = null,
    val year: Int? = null,
    val division: String? = null,
    @SerializedName("team_name") val teamName: String? = null,
    @SerializedName("team_members") val teamMembers: String? = null,
    val supervisor: String? = null,
)

/** Divisi aktif + persyaratan per divisi (GET /divisi). */
data class DivisiDto(
    val nama: String = "",
    val ringkasan: String? = null,
    val detail: String? = null,
)

data class GuidebookDto(
    val title: String = "",
    val version: String? = null,
    @SerializedName("file_name") val fileName: String? = null,
    @SerializedName("file_size") val fileSize: String? = null,
    val url: String? = null,
)

data class DivisiResponse(
    val divisi: List<DivisiDto> = emptyList(),
    val guidebook: GuidebookDto? = null,
)

data class PeriodeDto(val label: String, @SerializedName("start_year") val startYear: Int?)

data class PengurusDto(
    val id: Long = 0,
    val name: String = "",
    val email: String? = null,
    val department: String? = null,
    val position: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null,
)

data class KepengurusanResponse(
    val periods: List<PeriodeDto> = emptyList(),
    @SerializedName("selected_period") val selectedPeriod: String? = null,
    val pembina: List<PengurusDto> = emptyList(),
    val bph: List<PengurusDto> = emptyList(),
    val kadiv: List<PengurusDto> = emptyList(),
)

// ---------- Oprec ----------

data class PengaturanDto(
    @SerializedName("is_open") val isOpen: Boolean = false,
    val berlangsung: Boolean = false,
    @SerializedName("alasan_tutup") val alasanTutup: String? = null,
    @SerializedName("tanggal_mulai") val tanggalMulai: String? = null,
    @SerializedName("tanggal_selesai") val tanggalSelesai: String? = null,
    @SerializedName("tanggal_selesai_label") val tanggalSelesaiLabel: String? = null,
    val persyaratan: List<String> = emptyList(),
)

data class PendaftarDto(
    val id: Long = 0,
    @SerializedName("nama_lengkap") val namaLengkap: String = "",
    val nim: String = "",
    @SerializedName("asal_prodi") val asalProdi: String = "",
    val email: String = "",
    @SerializedName("no_whatsapp") val noWhatsapp: String? = null,
    val divisi: String = "",
    val alasan: String? = null,
    @SerializedName("divisi_2") val divisi2: String? = null,
    @SerializedName("alasan_2") val alasan2: String? = null,
    @SerializedName("status_divisi_1") val statusDivisi1: String? = null,
    @SerializedName("status_divisi_2") val statusDivisi2: String? = null,
    val status: String = "Mendaftar",
    @SerializedName("cv_url") val cvUrl: String? = null,
    @SerializedName("portfolio_url") val portfolioUrl: String? = null,
    @SerializedName("interview_date") val interviewDate: String? = null,
    @SerializedName("interview_time") val interviewTime: String? = null,
)

data class SlotDto(
    val id: Long,
    val tanggal: String? = null,
    @SerializedName("tanggal_label") val tanggalLabel: String = "",
    val jam: String = "",
    @SerializedName("durasi_menit") val durasiMenit: Int = 15,
    val mode: String? = null,
    val lokasi: String? = null,
    val dipilih: Boolean = false,
)

data class RiwayatDto(
    val id: Long = 0,
    val judul: String = "",
    val keterangan: String? = null,
    val status: String? = null,
    val divisi: String? = null,
    val waktu: String? = null,
    @SerializedName("waktu_label") val waktuLabel: String? = null,
)

/** Hanya terisi kalau status pendaftar Lolos Wawancara / Diterima (sama dengan halaman /lolos web). */
data class LolosDto(
    @SerializedName("divisi_diterima") val divisiDiterima: String? = null,
    @SerializedName("surat_komitmen_terunggah") val suratKomitmenTerunggah: Boolean = false,
    @SerializedName("template_surat_url") val templateSuratUrl: String? = null,
    @SerializedName("whatsapp_url") val whatsappUrl: String? = null,
)

data class OprecResponse(
    val message: String? = null,
    val pengaturan: PengaturanDto = PengaturanDto(),
    val pendaftar: PendaftarDto? = null,
    @SerializedName("divisi_options") val divisiOptions: List<String> = emptyList(),
    val lolos: LolosDto? = null,
    val riwayat: List<RiwayatDto> = emptyList(),
    @SerializedName("bisa_diubah") val bisaDiubah: Boolean = false,
    @SerializedName("is_berkas_diterima") val isBerkasDiterima: Boolean = false,
    val slots: List<SlotDto> = emptyList(),
)

data class JadwalRequest(@SerializedName("jadwal_id") val jadwalId: Long)

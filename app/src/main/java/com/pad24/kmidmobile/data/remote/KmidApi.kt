package com.pad24.kmidmobile.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

/** Daftar endpoint API Laravel. Base URL diatur di BuildConfig.BASE_URL (diakhiri "/api/v1/"). */
interface KmidApi {

    // ---------- Auth ----------
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): OtpSentResponse

    @POST("auth/register/verify")
    suspend fun verifyRegister(@Body body: OtpVerifyRequest): TokenResponse

    @POST("auth/forgot")
    suspend fun forgot(@Body body: EmailRequest): OtpSentResponse

    @POST("auth/forgot/verify")
    suspend fun verifyForgot(@Body body: OtpVerifyRequest): ResetTokenResponse

    @POST("auth/reset")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): MessageResponse

    @POST("auth/otp/resend")
    suspend fun resendOtp(@Body body: ResendRequest): MessageResponse

    @GET("auth/me")
    suspend fun me(): MeResponse

    @POST("auth/logout")
    suspend fun logout(): MessageResponse

    // ---------- Konten publik ----------
    @GET("berita")
    suspend fun berita(
        @Query("kategori") kategori: String? = null,
        @Query("tag") tag: String? = null,
        @Query("q") q: String? = null,
        @Query("page") page: Int = 1,
    ): BeritaListResponse

    @GET("berita/{slug}")
    suspend fun beritaDetail(@Path("slug") slug: String): BeritaDetailResponse

    @GET("information")
    suspend fun information(): InformationResponse

    @GET("activities")
    suspend fun activities(@Query("page") page: Int = 1): ActivitiesResponse

    @GET("impact")
    suspend fun impact(@Query("page") page: Int = 1): ImpactResponse

    @GET("kepengurusan")
    suspend fun kepengurusan(@Query("periode") startYear: Int? = null): KepengurusanResponse

    @GET("pendaftaran/pengaturan")
    suspend fun pengaturanPendaftaran(): PengaturanDto

    @GET("divisi")
    suspend fun divisi(): DivisiResponse

    // ---------- Oprec (butuh token) ----------
    @GET("oprec")
    suspend fun oprec(): OprecResponse

    @Multipart
    @POST("oprec")
    suspend fun kirimOprec(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part fileCv: MultipartBody.Part?,
        @Part filePorto: MultipartBody.Part?,
    ): OprecResponse

    @DELETE("oprec")
    suspend fun batalOprec(): OprecResponse

    @POST("oprec/jadwal")
    suspend fun pilihJadwal(@Body body: JadwalRequest): OprecResponse

    @Multipart
    @POST("oprec/surat-komitmen")
    suspend fun uploadSuratKomitmen(@Part surat: MultipartBody.Part): OprecResponse
}

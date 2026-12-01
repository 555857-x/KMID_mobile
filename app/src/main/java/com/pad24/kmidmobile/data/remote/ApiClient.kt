package com.pad24.kmidmobile.data.remote

import android.content.Context
import com.google.gson.Gson
import com.pad24.kmidmobile.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Satu-satunya pintu ke backend. Panggil ApiClient.init(context) sekali di MainActivity.onCreate.
 * - Header Accept: application/json  -> Laravel balas JSON (bukan redirect HTML) saat error.
 * - Header Authorization: Bearer <token> kalau sudah login.
 * - Respons 401 -> token dihapus, loggedIn jadi false.
 */
object ApiClient {
    lateinit var tokens: TokenStore
        private set
    lateinit var api: KmidApi
        private set

    private val _loggedIn = MutableStateFlow(false)
    val loggedIn: StateFlow<Boolean> = _loggedIn

    private val gson = Gson()

    fun init(context: Context) {
        if (::api.isInitialized) return
        tokens = TokenStore(context.applicationContext)
        _loggedIn.value = tokens.isLoggedIn

        val headers = Interceptor { chain ->
            val builder = chain.request().newBuilder().header("Accept", "application/json")
            tokens.token?.let { builder.header("Authorization", "Bearer $it") }
            val response = chain.proceed(builder.build())
            if (response.code == 401 && tokens.isLoggedIn) {
                tokens.clear()
                _loggedIn.value = false
            }
            response
        }

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(headers)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)  // upload CV/portofolio bisa lama
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        api = Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(KmidApi::class.java)
    }

    fun onLogin(response: TokenResponse) {
        tokens.save(response)
        _loggedIn.value = true
    }

    fun onLogout() {
        tokens.clear()
        _loggedIn.value = false
    }

    /** Ubah exception jadi pesan yang bisa ditampilkan ke user (bahasa Indonesia, dari Laravel kalau ada). */
    fun errorOf(e: Throwable): ApiError = when (e) {
        is HttpException -> {
            val body = runCatching {
                gson.fromJson(e.response()?.errorBody()?.string(), ApiErrorBody::class.java)
            }.getOrNull()
            val first = body?.errors?.values?.firstOrNull()?.firstOrNull()
            ApiError(
                code = e.code(),
                message = first ?: body?.message ?: "Terjadi kesalahan server (${e.code()}).",
                fields = body?.errors?.mapValues { it.value.firstOrNull().orEmpty() } ?: emptyMap(),
            )
        }
        is IOException -> ApiError(0, "Tidak bisa terhubung ke server. Cek internet / alamat BASE_URL.")
        else -> ApiError(-1, e.message ?: "Terjadi kesalahan.")
    }
}

data class ApiError(
    val code: Int,
    val message: String,
    val fields: Map<String, String> = emptyMap(),
)

/** Jalankan panggilan API, hasilnya Result.success / Result.failure(ApiException). */
suspend fun <T> apiCall(block: suspend KmidApi.() -> T): Result<T> =
    try {
        Result.success(ApiClient.api.block())
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        Result.failure(ApiException(ApiClient.errorOf(e)))
    }

class ApiException(val error: ApiError) : Exception(error.message)

val Throwable.apiError: ApiError
    get() = (this as? ApiException)?.error ?: ApiClient.errorOf(this)

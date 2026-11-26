package br.com.concierge.viagens.repositories

import br.com.concierge.viagens.BuildConfig
import br.com.concierge.viagens.authentication.SessionStore
import br.com.concierge.viagens.models.*
import br.com.concierge.viagens.services.ConciergeApi
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface ConciergeRepository {
    suspend fun register(request: RegistrationRequest): AuthResponse

    suspend fun login(request: CredentialsRequest): AuthResponse

    suspend fun me(): UserProfile

    suspend fun preferences(request: PreferenceRequest): UserPreferences

    suspend fun trips(): List<TripDto>

    suspend fun create(request: TripRequest): TripDto

    suspend fun plan(id: String): TripDto

    suspend fun get(id: String): TripDto

    suspend fun update(
        id: String,
        request: TripRequest,
    ): TripDto

    suspend fun delete(id: String)
}

class RetrofitConciergeRepository(private val remote: ConciergeApi) : ConciergeRepository {
    override suspend fun register(request: RegistrationRequest) = remote.register(request)

    override suspend fun login(request: CredentialsRequest) = remote.login(request)

    override suspend fun me() = remote.me()

    override suspend fun preferences(request: PreferenceRequest) = remote.preferences(request)

    override suspend fun trips() = remote.trips()

    override suspend fun create(request: TripRequest) = remote.create(request)

    override suspend fun plan(id: String) = remote.plan(id)

    override suspend fun get(id: String) = remote.get(id)

    override suspend fun update(
        id: String,
        request: TripRequest,
    ) = remote.update(id, request)

    override suspend fun delete(id: String) = remote.delete(id)
}

fun api(store: SessionStore): ConciergeRepository {
    val client =
        OkHttpClient.Builder().addInterceptor(
            Interceptor { chain ->
                val token = store.readToken()
                chain.proceed(
                    chain.request().newBuilder().apply { if (token.isNotBlank()) header("Authorization", "Bearer $token") }.build(),
                )
            },
        ).build()
    val remote =
        Retrofit.Builder().baseUrl(
            BuildConfig.API_BASE_URL,
        ).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(ConciergeApi::class.java)
    return RetrofitConciergeRepository(remote)
}

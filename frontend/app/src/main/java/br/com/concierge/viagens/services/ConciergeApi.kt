package br.com.concierge.viagens.services

import br.com.concierge.viagens.models.*
import retrofit2.http.*

interface ConciergeApi {
    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegistrationRequest,
    ): AuthResponse

    @POST("api/auth/login")
    suspend fun login(
        @Body request: CredentialsRequest,
    ): AuthResponse

    @GET("api/auth/me")
    suspend fun me(): UserProfile

    @PUT("api/auth/preferences")
    suspend fun preferences(
        @Body request: PreferenceRequest,
    ): UserPreferences

    @GET("api/trips")
    suspend fun trips(): List<TripDto>

    @POST("api/trips")
    suspend fun create(
        @Body request: TripRequest,
    ): TripDto

    @POST("api/trips/{id}/plan")
    suspend fun plan(
        @Path("id") id: String,
    ): TripDto

    @GET("api/trips/{id}")
    suspend fun get(
        @Path("id") id: String,
    ): TripDto

    @PUT("api/trips/{id}")
    suspend fun update(
        @Path("id") id: String,
        @Body request: TripRequest,
    ): TripDto

    @DELETE("api/trips/{id}")
    suspend fun delete(
        @Path("id") id: String,
    )
}

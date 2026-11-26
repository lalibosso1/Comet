package br.com.concierge.viagens.models

data class CredentialsRequest(val email: String, val password: String)

data class RegistrationRequest(val name: String, val email: String, val password: String)

data class AuthResponse(val accessToken: String, val user: Profile)

data class Profile(val id: String, val email: String, val name: String)

data class UserPreferences(val budget: Double?, val accommodationCategory: String, val transportPreference: String, val activityPreferences: String)

data class UserProfile(val id: String, val email: String, val name: String, val preferences: UserPreferences?)

data class PreferenceRequest(val budget: Double?, val accommodationCategory: String, val transportPreference: String, val activityPreferences: String)

data class CommitmentDto(val title: String, val address: String, val startsAt: String, val durationMinutes: Int = 60)

data class TripRequest(val originCity: String, val destination: String, val arrivalDate: String, val returnDate: String, val stayDays: Int, val budget: Double?, val accommodationPreference: String, val transportPreference: String, val activityPreferences: String, val additionalNeeds: String?, val commitments: List<CommitmentDto>)

data class ActivityDto(val title: String, val description: String, val startsAt: String, val endsAt: String, val category: String, val isDemo: Boolean = true)

data class DayDto(val date: String, val activities: List<ActivityDto>)

data class AccommodationDto(val name: String, val address: String, val distanceToCommitmentKm: Double, val estimatedTravelMinutes: Int, val estimatedNightlyCost: Double?, val category: String, val isDemo: Boolean)

data class TripDto(val id: String, val originCity: String, val destination: String, val arrivalDate: String, val returnDate: String, val stayDays: Int, val budget: Double?, val accommodationPreference: String, val transportPreference: String, val activityPreferences: String, val commitments: List<CommitmentDto>?, val transportation: List<Map<String, Any>>?, val terminals: List<Map<String, Any>>?, val accommodations: List<AccommodationDto>?, val itinerary: ItineraryDto?)

data class ItineraryDto(val days: List<DayDto>?)

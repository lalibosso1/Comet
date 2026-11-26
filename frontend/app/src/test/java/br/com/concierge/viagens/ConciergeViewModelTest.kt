package br.com.concierge.viagens

import br.com.concierge.viagens.authentication.SessionRepository
import br.com.concierge.viagens.models.AuthResponse
import br.com.concierge.viagens.models.CredentialsRequest
import br.com.concierge.viagens.models.PreferenceRequest
import br.com.concierge.viagens.models.Profile
import br.com.concierge.viagens.models.RegistrationRequest
import br.com.concierge.viagens.models.TripDto
import br.com.concierge.viagens.models.TripRequest
import br.com.concierge.viagens.models.UserPreferences
import br.com.concierge.viagens.models.UserProfile
import br.com.concierge.viagens.repositories.ConciergeRepository
import br.com.concierge.viagens.viewmodels.ConciergeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConciergeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun createTripPlansAndPublishesSavedTrip() =
        runTest(dispatcher) {
            val session = FakeSession()
            val service = FakeApi()
            val viewModel = ConciergeViewModel(session, service)
            var navigated = false
            val request =
                TripRequest(
                    "Campinas", "Sao Paulo", "2030-11-20", "2030-11-22", 3, 800.0,
                    "Economica", "Onibus", "Cultura", null, emptyList(),
                )

            viewModel.create(request) { navigated = true }
            advanceUntilIdle()

            assertEquals("trip-1", viewModel.selected?.id)
            assertEquals(true, navigated)
            assertEquals(1, service.createCalls)
            assertEquals(1, service.planCalls)
        }

    private class FakeSession : SessionRepository {
        override val token: Flow<String> = flowOf("")
        override val name: Flow<String> = flowOf("")

        override suspend fun save(
            token: String,
            name: String,
        ) = Unit

        override suspend fun clear() = Unit
    }

    private class FakeApi : ConciergeRepository {
        var createCalls = 0
        var planCalls = 0
        private val trip =
            TripDto(
                "trip-1", "Campinas", "Sao Paulo", "2030-11-20", "2030-11-22", 3, 800.0,
                "Economica", "Onibus", "Cultura", emptyList(), emptyList(), emptyList(), emptyList(), null,
            )

        override suspend fun register(request: RegistrationRequest) = authResponse()

        override suspend fun login(request: CredentialsRequest) = authResponse()

        private fun authResponse() = AuthResponse("token", Profile("user-1", "test@example.com", "Test"))

        override suspend fun me() = UserProfile("user-1", "test@example.com", "Test", null)

        override suspend fun preferences(request: PreferenceRequest) =
            UserPreferences(
                request.budget,
                request.accommodationCategory,
                request.transportPreference,
                request.activityPreferences,
            )

        override suspend fun trips() = listOf(trip)

        override suspend fun create(request: TripRequest): TripDto {
            createCalls++
            return trip
        }

        override suspend fun plan(id: String): TripDto {
            planCalls++
            return trip
        }

        override suspend fun get(id: String) = trip

        override suspend fun update(
            id: String,
            request: TripRequest,
        ) = trip

        override suspend fun delete(id: String) = Unit
    }
}

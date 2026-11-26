package br.com.concierge.viagens.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.concierge.viagens.authentication.SessionRepository
import br.com.concierge.viagens.models.*
import br.com.concierge.viagens.repositories.ConciergeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ConciergeViewModel(private val store: SessionRepository, private val api: ConciergeRepository) : ViewModel() {
    var token by mutableStateOf("")
    var displayName by mutableStateOf("")
    var trips by mutableStateOf<List<TripDto>>(emptyList())
    var selected by mutableStateOf<TripDto?>(null)
    var profile by mutableStateOf<UserProfile?>(null)
    var loading by mutableStateOf(false)
    var error by mutableStateOf("")
    var success by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            loading = true
            runCatching { api.trips() }.onSuccess { trips = it }.onFailure { error = it.message ?: "Falha ao carregar viagens" }
            loading = false
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            runCatching { api.me() }.onSuccess {
                profile = it
                displayName = it.name
            }.onFailure { error = it.message ?: "Falha ao carregar perfil" }
        }
    }

    fun savePreferences(request: PreferenceRequest) {
        viewModelScope.launch {
            loading = true
            runCatching { api.preferences(request) }.onSuccess { prefs ->
                profile = profile?.copy(preferences = prefs)
                success = "Preferências salvas"
            }.onFailure { error = it.message ?: "Falha ao salvar preferências" }
            loading = false
        }
    }

    fun login(
        email: String,
        password: String,
    ) {
        viewModelScope.launch { authenticate({ api.login(CredentialsRequest(email.trim(), password)) }, "E-mail ou senha invalidos.") }
    }

    fun register(
        name: String,
        email: String,
        password: String,
    ) {
        viewModelScope.launch {
            authenticate({
                api.register(RegistrationRequest(name.trim(), email.trim(), password))
            }, "Nao foi possivel criar a conta. Verifique os dados ou tente outro e-mail.")
        }
    }

    private suspend fun authenticate(
        request: suspend () -> AuthResponse,
        failureMessage: String,
    ) {
        loading = true
        error = ""
        try {
            acceptAuth(request())
        } catch (
            cancelled: CancellationException,
        ) {
            throw cancelled
        } catch (_: Exception) {
            error = failureMessage
        } finally {
            loading = false
        }
    }

    private suspend fun acceptAuth(response: AuthResponse) {
        store.save(response.accessToken, response.user.name)
        token = response.accessToken
        displayName = response.user.name
        profile = UserProfile(response.user.id, response.user.email, response.user.name, null)
        load()
        refreshProfile()
    }

    fun create(
        request: TripRequest,
        onSaved: () -> Unit,
    ) {
        viewModelScope.launch {
            loading = true
            runCatching { api.plan(api.create(request).id) }.onSuccess {
                selected = it
                success = "Viagem salva e roteiro gerado"
                load()
                onSaved()
            }.onFailure { error = "Falha ao planejar: ${it.message}" }
            loading = false
        }
    }

    fun update(
        id: String,
        request: TripRequest,
        onSaved: () -> Unit,
    ) {
        viewModelScope.launch {
            loading = true
            runCatching { api.plan(api.update(id, request).id) }.onSuccess {
                selected = it
                success = "Viagem atualizada e roteiro reorganizado"
                load()
                onSaved()
            }.onFailure { error = "Falha ao atualizar: ${it.message}" }
            loading = false
        }
    }

    fun replan(id: String) {
        viewModelScope.launch {
            loading = true
            runCatching { api.plan(id) }.onSuccess {
                selected = it
                success = "Roteiro reorganizado"
                load()
            }.onFailure { error = it.message ?: "Falha ao reorganizar" }
            loading = false
        }
    }

    fun delete(
        id: String,
        onDeleted: () -> Unit,
    ) {
        viewModelScope.launch {
            loading = true
            runCatching { api.delete(id) }.onSuccess {
                selected = null
                load()
                onDeleted()
            }.onFailure { error = it.message ?: "Falha ao excluir viagem" }
            loading = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            store.clear()
            token = ""
            displayName = ""
            trips = emptyList()
            selected = null
            profile = null
        }
    }
}

package br.com.concierge.viagens.viewmodels

import br.com.concierge.viagens.authentication.SessionRepository
import br.com.concierge.viagens.models.*
import br.com.concierge.viagens.repositories.ConciergeRepository
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ConciergeViewModel(private val store: SessionRepository, private val api: ConciergeRepository) : ViewModel() {
    var token by mutableStateOf(""); var displayName by mutableStateOf(""); var trips by mutableStateOf<List<TripDto>>(emptyList())
    var selected by mutableStateOf<TripDto?>(null); var profile by mutableStateOf<UserProfile?>(null); var loading by mutableStateOf(false); var error by mutableStateOf(""); var success by mutableStateOf("")
    fun load() { viewModelScope.launch { loading = true; runCatching { api.trips() }.onSuccess { trips = it }.onFailure { error = it.message ?: "Falha ao carregar viagens" }; loading = false } }
    fun refreshProfile() { viewModelScope.launch { runCatching { api.me() }.onSuccess { profile = it; displayName = it.name }.onFailure { error = it.message ?: "Falha ao carregar perfil" } } }
    fun savePreferences(request: PreferenceRequest) { viewModelScope.launch { loading = true; runCatching { api.preferences(request) }.onSuccess { prefs -> profile = profile?.copy(preferences = prefs); success = "Preferências salvas" }.onFailure { error = it.message ?: "Falha ao salvar preferências" }; loading = false } }
    fun login(idToken: String) { viewModelScope.launch { loading = true; runCatching { api.google(AuthRequest(idToken)) }.onSuccess { store.save(it.accessToken, it.user.name); token = it.accessToken; displayName = it.user.name; profile = UserProfile(it.user.id,it.user.email,it.user.name,it.user.pictureUrl,null); load(); refreshProfile() }.onFailure { error = "Não foi possível autenticar: ${it.message}" }; loading = false } }
    fun create(request: TripRequest, onSaved: () -> Unit) { viewModelScope.launch { loading = true; runCatching { api.plan(api.create(request).id) }.onSuccess { selected = it; success = "Viagem salva e roteiro gerado"; load(); onSaved() }.onFailure { error = "Falha ao planejar: ${it.message}" }; loading = false } }
    fun update(id: String, request: TripRequest, onSaved: () -> Unit) { viewModelScope.launch { loading = true; runCatching { api.plan(api.update(id, request).id) }.onSuccess { selected = it; success = "Viagem atualizada e roteiro reorganizado"; load(); onSaved() }.onFailure { error = "Falha ao atualizar: ${it.message}" }; loading = false } }
    fun replan(id: String) { viewModelScope.launch { loading = true; runCatching { api.plan(id) }.onSuccess { selected = it; success = "Roteiro reorganizado"; load() }.onFailure { error = it.message ?: "Falha ao reorganizar" }; loading = false } }
    fun delete(id: String, onDeleted: () -> Unit) { viewModelScope.launch { loading = true; runCatching { api.delete(id) }.onSuccess { selected = null; load(); onDeleted() }.onFailure { error = it.message ?: "Falha ao excluir viagem" }; loading = false } }
    fun signOut() { viewModelScope.launch { store.clear(); token = ""; displayName = ""; trips = emptyList(); selected = null; profile = null } }
}

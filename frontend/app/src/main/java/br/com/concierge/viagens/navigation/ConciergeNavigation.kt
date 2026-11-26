package br.com.concierge.viagens.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.concierge.viagens.*
import br.com.concierge.viagens.authentication.SessionStore
import br.com.concierge.viagens.repositories.api
import br.com.concierge.viagens.screens.*
import br.com.concierge.viagens.viewmodels.ConciergeViewModel
import kotlinx.coroutines.flow.first

@Composable fun ConciergeNavigation() {
    val context = LocalContext.current
    val store = remember { SessionStore(context) }
    val repository = remember { api(store) }
    val vm: ConciergeViewModel =
        viewModel(
            factory =
                object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return ConciergeViewModel(store, repository) as T
                    }
                },
        )
    var boot by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        vm.token = store.token.first()
        vm.displayName = store.name.first()
        if (vm.token.isNotBlank()) {
            vm.load()
            vm.refreshProfile()
        }
        boot = false
    }
    if (boot) {
        Box(Modifier.fillMaxSize(), androidx.compose.ui.Alignment.Center) { CircularProgressIndicator() }
    } else if (vm.token.isBlank()) {
        LoginScreen(vm)
    } else {
        val nav = rememberNavController()
        NavHost(navController = nav, startDestination = "home") {
            composable("home") {
                HomeScreen(vm, onNew = { nav.navigate("new") }, onOpen = {
                    vm.selected = it
                    nav.navigate("detail")
                }, onProfile = { nav.navigate("profile") })
            }
            composable("profile") { ProfileScreen(vm, onBack = { nav.popBackStack() }) }
            composable("new") {
                TripForm(vm, onBack = { nav.popBackStack() }, onSaved = {
                    nav.popBackStack()
                    nav.navigate("detail")
                })
            }
            composable("edit") { vm.selected?.let { TripForm(vm, it, onBack = { nav.popBackStack() }, onSaved = { nav.popBackStack() }) } }
            composable(
                "detail",
            ) { vm.selected?.let { TripDetail(it, vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("edit") }) } }
        }
    }
}

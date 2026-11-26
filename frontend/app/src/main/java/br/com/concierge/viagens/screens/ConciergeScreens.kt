@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package br.com.concierge.viagens.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.concierge.viagens.*
import br.com.concierge.viagens.R
import br.com.concierge.viagens.components.*
import br.com.concierge.viagens.models.*
import br.com.concierge.viagens.utils.tripRouteUri
import br.com.concierge.viagens.viewmodels.ConciergeViewModel

@Composable fun LoginScreen(vm: ConciergeViewModel) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.hero_rio),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x220A192F), Color(0x440A192F), Color(0x880A192F)))))
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().weight(0.4f)) {
                Icon(
                    Icons.Default.Explore,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.09f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 28.dp, end = 20.dp).size(190.dp),
                )
                Column(
                    Modifier.align(Alignment.BottomStart).padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White.copy(alpha = 0.22f)) {
                        Icon(
                            Icons.Default.Explore,
                            contentDescription = "Concierge de viagens",
                            tint = Color.White,
                            modifier = Modifier.padding(11.dp).size(24.dp),
                        )
                    }
                    Text(
                        "Seu concierge\nde viagens",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        lineHeight = 36.sp,
                    )
                    Text(
                        "Roteiro, transporte e hospedagem em um so lugar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth().weight(0.6f),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                color = Color(0xDDF4F7F9),
            ) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    Text(if (isRegister) "Criar sua conta" else "Acesse sua conta", style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (isRegister) "Cadastre-se para organizar suas viagens." else "Entre com seu e-mail e senha.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (isRegister) {
                        OutlinedTextField(value = name, onValueChange = {
                            name = it
                        }, label = { Text("Nome") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                        },
                        label = {
                            Text("E-mail")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions =
                            androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Email,
                            ),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                        },
                        label = {
                            Text("Senha")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions =
                            androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Password,
                            ),
                    )
                    if (isRegister) {
                        Text(
                            "Use uma senha com pelo menos 8 caracteres.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = {
                            if (isRegister) vm.register(name, email, password) else vm.login(email, password)
                        },
                        enabled = !vm.loading && email.isNotBlank() && password.length >= 8 && (!isRegister || name.isNotBlank()),
                        modifier =
                            Modifier.fillMaxWidth().height(
                                54.dp,
                            ),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        if (vm.loading) {
                            CircularProgressIndicator(
                                Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(if (isRegister) Icons.Default.PersonAdd else Icons.Default.Login, contentDescription = null)
                        }
                        Spacer(Modifier.width(9.dp))
                        Text(if (isRegister) "Criar conta" else "Entrar")
                    }
                    TextButton(onClick = {
                        isRegister = !isRegister
                        vm.error = ""
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (isRegister) "Ja tenho uma conta" else "Criar nova conta")
                    }
                    ErrorText(vm)
                }
            }
        }
    }
}

@Composable private fun ChoiceChips(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(selected = selected == option, onClick = { onSelect(option) }, label = { Text(option) })
            }
        }
    }
}

@Composable private fun MetaBadge(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
    }
}

private fun oceanBrush() = Brush.linearGradient(listOf(Color(0xFF0C2340), Color(0xFF1A4A6E), Color(0xFF2D8A9E)))

@Composable fun HomeScreen(
    vm: ConciergeViewModel,
    onNew: () -> Unit,
    onOpen: (TripDto) -> Unit,
    onProfile: () -> Unit,
) {
    val nextTrip = vm.trips.firstOrNull()
    val otherTrips = vm.trips.drop(1)
    Scaffold(floatingActionButton = {
        ExtendedFloatingActionButton(onClick = onNew, icon = {
            Icon(Icons.Default.Add, contentDescription = null)
        }, text = { Text("Planejar viagem") })
    }) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 22.dp, top = 18.dp, end = 22.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            greetingForTime(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            vm.displayName.substringBefore(' ').ifBlank {
                                "Viajante"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Row {
                        IconButton(onClick = onProfile) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Perfil", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(
                            onClick = vm::signOut,
                        ) { Icon(Icons.Default.Logout, contentDescription = "Sair", tint = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
            if (vm.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (vm.error.isNotBlank() || vm.success.isNotBlank()) item { ErrorText(vm) }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Sua próxima jornada", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (nextTrip != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Row(
                                Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text(
                                    if (nextTrip.itinerary?.days.isNullOrEmpty()) "Em planejamento" else "✦ Roteiro pronto",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            if (nextTrip == null) {
                item {
                    Card(Modifier.fillMaxWidth().height(270.dp)) {
                        Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                                Icon(
                                    Icons.Default.Explore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(18.dp).size(48.dp),
                                )
                            }
                            Spacer(Modifier.height(18.dp))
                            Text("Ainda sem viagens", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Planeje uma jornada e conecte terminal, hospedagem e compromisso.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                item { FeaturedTripCard(nextTrip, onClick = { onOpen(nextTrip) }) }
                if (otherTrips.isNotEmpty()) {
                    item { Text("Outras viagens", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
                    items(otherTrips, key = { it.id }) { trip -> CompactTripCard(trip) { onOpen(trip) } }
                }
            }
        }
    }
}

@Composable private fun FeaturedTripCard(
    trip: TripDto,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(240.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A192F)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.hero_rio),
                contentDescription = trip.destination,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x330A192F), Color(0xCC0A192F)))))
            IconButton(
                onClick = onClick,
                modifier =
                    Modifier.align(
                        Alignment.TopEnd,
                    ).padding(12.dp).size(40.dp).background(Color.White.copy(alpha = 0.2f), CircleShape),
            ) {
                Icon(Icons.Default.NorthEast, contentDescription = "Abrir roteiro", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Column(
                Modifier.align(Alignment.BottomStart).padding(horizontal = 18.dp, vertical = 17.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    "${trip.originCity.uppercase()} →",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD1E7E9),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1f.sp,
                )
                Text(
                    trip.destination,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Spacer(Modifier.height(7.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PhotoBadge(dateRangeLabel(trip.arrivalDate, trip.returnDate))
                    PhotoBadge("${trip.stayDays} dias")
                    val commitmentCount = trip.commitments?.size ?: 0
                    PhotoBadge("$commitmentCount ${if (commitmentCount == 1) "compromisso" else "compromissos"}")
                }
            }
        }
    }
}

@Composable private fun PhotoBadge(label: String) {
    Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.2f), contentColor = Color.White) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable private fun CompactTripCard(
    trip: TripDto,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.thumb_city),
                contentDescription = trip.destination,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "${trip.originCity} → ${trip.destination}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "${dateRangeLabel(trip.arrivalDate, trip.returnDate)} · ${trip.stayDays} dias",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            Icon(
                Icons.Default.NorthEast,
                contentDescription = "Abrir viagem",
                modifier = Modifier.size(19.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun dateRangeLabel(
    start: String,
    end: String,
): String =
    try {
        val first = java.time.LocalDate.parse(start)
        val last = java.time.LocalDate.parse(end)
        val locale = java.util.Locale("pt", "BR")
        val monthFormatter = java.time.format.DateTimeFormatter.ofPattern("MMM", locale)
        val shortMonth = first.format(monthFormatter).removeSuffix(".")
        if (first.year == last.year && first.month == last.month) {
            "${first.dayOfMonth}–${last.dayOfMonth} $shortMonth"
        } else {
            val firstLabel = "${first.dayOfMonth} $shortMonth"
            val lastLabel = "${last.dayOfMonth} ${last.format(monthFormatter).removeSuffix(".")}"
            if (first.year == last.year) "$firstLabel–$lastLabel" else "$firstLabel ${first.year}–$lastLabel ${last.year}"
        }
    } catch (_: Exception) {
        "$start – $end"
    }

private fun greetingForTime(): String =
    when (java.time.LocalTime.now().hour) {
        in 5..11 -> "Bom dia,"
        in 12..17 -> "Boa tarde,"
        else -> "Boa noite,"
    }

@Composable fun ProfileScreen(
    vm: ConciergeViewModel,
    onBack: () -> Unit,
) {
    val profile = vm.profile
    var budget by remember(profile) { mutableStateOf(profile?.preferences?.budget?.toString().orEmpty()) }
    var accommodation by remember(profile) { mutableStateOf(profile?.preferences?.accommodationCategory ?: "Econômica") }
    var transport by remember(profile) { mutableStateOf(profile?.preferences?.transportPreference ?: "Ônibus") }
    var activities by remember(profile) { mutableStateOf(profile?.preferences?.activityPreferences ?: "") }
    Scaffold(topBar = {
        TopAppBar(title = {
            Text("Perfil e preferências")
        }, navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Voltar")
            }
        }, actions = { IconButton(onClick = vm::signOut) { Icon(Icons.Default.Logout, "Sair") } })
    }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(profile?.name ?: vm.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(profile?.email ?: "Carregando perfil…")
            Text("Preferências usadas ao organizar suas próximas viagens", style = MaterialTheme.typography.titleMedium)
            Field(budget, { budget = it }, "Orçamento padrão (R$)")
            Field(accommodation, { accommodation = it }, "Categoria de hospedagem")
            ChoiceChips("Escolha uma categoria", accommodation, listOf("Econômica", "Conforto", "Executiva")) { accommodation = it }
            Field(transport, { transport = it }, "Transporte preferido")
            ChoiceChips("Escolha um transporte", transport, listOf("Ônibus", "Avião", "Carro")) { transport = it }
            Field(activities, { activities = it }, "Atividades de interesse")
            Button(onClick = {
                vm.savePreferences(PreferenceRequest(budget.toDoubleOrNull(), accommodation, transport, activities))
            }, enabled = !vm.loading, modifier = Modifier.fillMaxWidth()) { Text("Salvar preferências") }
            ErrorText(vm)
        }
    }
}

@Composable fun TripForm(
    vm: ConciergeViewModel,
    trip: TripDto? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    var origin by remember(trip) { mutableStateOf(trip?.originCity.orEmpty()) }
    var destination by remember(trip) { mutableStateOf(trip?.destination.orEmpty()) }
    var title by remember(trip) { mutableStateOf(trip?.commitments?.firstOrNull()?.title.orEmpty()) }
    var address by remember(trip) { mutableStateOf(trip?.commitments?.firstOrNull()?.address.orEmpty()) }
    var date by remember(trip) { mutableStateOf(trip?.arrivalDate.orEmpty()) }
    var time by remember(trip) { mutableStateOf(trip?.commitments?.firstOrNull()?.startsAt?.substringAfter('T')?.take(5) ?: "10:00") }
    var days by remember(trip) { mutableStateOf((trip?.stayDays ?: 3).toString()) }
    var budget by remember(trip) { mutableStateOf(trip?.budget?.toString().orEmpty()) }
    var accommodation by remember(trip) { mutableStateOf(trip?.accommodationPreference ?: "Econômica") }
    var activities by remember(trip) { mutableStateOf(trip?.activityPreferences ?: "Cultura e gastronomia") }
    var transport by remember(trip) { mutableStateOf(trip?.transportPreference ?: "Ônibus") }
    val stepTitles = listOf("Para onde vamos?", "Qual é o compromisso?", "Quanto tempo vai ficar?", "Como prefere viajar?")
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Column(
                Modifier.fillMaxWidth().background(oceanBrush()).padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.14f), onClick = onBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White,
                        modifier = Modifier.padding(11.dp).size(19.dp),
                    )
                }
                Text(
                    "${if (trip == null) "PLANEJAR VIAGEM" else "EDITAR VIAGEM"}  ·  ${step + 1}/4",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9DDFD7),
                    letterSpacing = 1.2.sp,
                )
                Text(stepTitles[step], style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(
                    "Conte o essencial. O concierge cuida do resto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f),
                )
                LinearProgressIndicator(progress = {
                    (step + 1) / 4f
                }, modifier = Modifier.fillMaxWidth(), color = Color(0xFF5CBDB9), trackColor = Color.White.copy(alpha = 0.2f))
            }
            Column(
                Modifier.fillMaxSize().weight(
                    1f,
                ).offset(
                    y = (-22).dp,
                ).clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (step) {
                    0 -> {
                        Text("Seu percurso", style = MaterialTheme.typography.titleMedium)
                        Field(origin, { origin = it }, "Saindo de")
                        Field(destination, { destination = it }, "Indo para")
                    }
                    1 -> {
                        Text("O que não pode faltar?", style = MaterialTheme.typography.titleMedium)
                        Field(title, { title = it }, "Nome do compromisso")
                        Field(address, { address = it }, "Endereço")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.weight(1.2f)) { Field(date, { date = it }, "Data · AAAA-MM-DD") }
                            Box(Modifier.weight(0.8f)) { Field(time, { time = it }, "Horário") }
                        }
                    }
                    2 -> {
                        Text("Organize seu calendário", style = MaterialTheme.typography.titleMedium)
                        Field(days, { days = it }, "Dias de permanência")
                        InfoCard(
                            "Roteiro dia a dia",
                            "As atividades serão sugeridas para cada data e organizadas ao redor do compromisso.",
                            Icons.Default.CalendarMonth,
                        )
                    }
                    else -> {
                        Text("Ajuste suas preferências", style = MaterialTheme.typography.titleMedium)
                        Field(budget, { budget = it }, "Orçamento total (R$)")
                        Field(accommodation, { accommodation = it }, "Estilo de hospedagem")
                        ChoiceChips(
                            "Categoria de hospedagem",
                            accommodation,
                            listOf("Econômica", "Conforto", "Executiva"),
                        ) { accommodation = it }
                        ChoiceChips("Como prefere ir?", transport, listOf("Ônibus", "Avião", "Carro")) { transport = it }
                        Field(activities, { activities = it }, "Atividades de interesse")
                        Text(
                            "Sugestões externas são demonstrativas e não confirmam disponibilidade.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                ErrorText(vm)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier.height(52.dp),
                            shape = RoundedCornerShape(15.dp),
                        ) { Text("Voltar") }
                    }
                    Button(
                        onClick = {
                            if (step < 3) {
                                if (step == 0 && (origin.isBlank() || destination.isBlank())) {
                                    vm.error = "Informe origem e destino."
                                } else if (step == 1 && (title.isBlank() || address.isBlank() || runCatching { java.time.LocalDate.parse(date) }.isFailure)) {
                                    vm.error = "Preencha compromisso, endereço e data válida."
                                } else {
                                    vm.error = ""
                                    step++
                                }
                            } else {
                                val stay = days.toIntOrNull()
                                if (stay == null || stay < 1 || date.isBlank()) {
                                    vm.error = "Informe duração válida."
                                } else {
                                    runCatching {
                                        val day = java.time.LocalDate.parse(date)
                                        val hour = java.time.LocalTime.parse(time)
                                        val firstCommitment =
                                            CommitmentDto(
                                                title,
                                                address,
                                                day.atTime(hour).atZone(java.time.ZoneId.systemDefault()).toOffsetDateTime().toString(),
                                            )
                                        val commitments =
                                            if (trip == null || trip.commitments.isNullOrEmpty()) {
                                                listOf(firstCommitment)
                                            } else {
                                                trip.commitments.mapIndexed {
                                                        index,
                                                        existing,
                                                    ->
                                                    if (index == 0) firstCommitment else existing
                                                }
                                            }
                                        val request =
                                            TripRequest(
                                                origin, destination, day.toString(),
                                                day.plusDays(
                                                    stay.toLong() - 1,
                                                ).toString(),
                                                stay, budget.toDoubleOrNull(), accommodation, transport, activities, null, commitments,
                                            )
                                        if (trip == null) vm.create(request, onSaved) else vm.update(trip.id, request, onSaved)
                                    }.onFailure { vm.error = "Data, horário ou duração inválidos." }
                                }
                            }
                        },
                        enabled = !vm.loading,
                        modifier =
                            Modifier.weight(
                                1f,
                            ).height(
                                52.dp,
                            ),
                        shape =
                            RoundedCornerShape(
                                15.dp,
                            ),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        if (vm.loading) {
                            CircularProgressIndicator(
                                Modifier.size(19.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(if (step < 3) Icons.Default.ArrowForward else Icons.Default.AutoAwesome, contentDescription = null)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (step < 3) {
                                "Continuar"
                            } else if (trip == null) {
                                "Gerar roteiro"
                            } else {
                                "Salvar e reorganizar"
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable fun TripDetail(
    trip: TripDto,
    vm: ConciergeViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val context = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    var activeDay by remember(trip.id) { mutableIntStateOf(0) }
    val days = trip.itinerary?.days.orEmpty()
    val selectedDay = days.getOrNull(activeDay.coerceIn(0, (days.size - 1).coerceAtLeast(0)))
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Excluir esta viagem?") },
            text = { Text("O roteiro salvo também será removido. Essa ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.delete(trip.id, onBack)
                }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
        )
    }
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { TripDetailHero(trip, onBack, vm::signOut) }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onEdit,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 9.dp),
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Editar")
                    }
                    FilledTonalButton(
                        onClick = {
                            vm.replan(trip.id)
                        },
                        enabled = !vm.loading,
                        modifier =
                            Modifier.weight(
                                1.15f,
                            ).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 9.dp),
                    ) {
                        if (vm.loading) {
                            CircularProgressIndicator(
                                Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(Icons.Default.SwapVert, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(5.dp))
                        Text("Reorganizar")
                    }
                    IconButton(onClick = { confirmDelete = true }, modifier = Modifier.size(46.dp)) {
                        Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFFFE9E7)) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Excluir viagem",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(11.dp).size(22.dp),
                            )
                        }
                    }
                }
            }
            if (trip.commitments.orEmpty().isNotEmpty()) {
                item { SectionHeading("Compromissos", modifier = Modifier.padding(horizontal = 20.dp)) }
                items(trip.commitments.orEmpty()) { c ->
                    CommitmentSummary(c.title, c.address, c.startsAt, Modifier.padding(horizontal = 18.dp))
                }
            }
            if (trip.transportation.orEmpty().isNotEmpty() || trip.accommodations.orEmpty().isNotEmpty() || trip.terminals.orEmpty().isNotEmpty()) {
                item { SectionHeading("Visão geral", modifier = Modifier.padding(horizontal = 20.dp)) }
                trip.transportation.orEmpty().forEach { option ->
                    item {
                        OverviewTile(
                            label = "Transporte",
                            title = option["label"]?.toString() ?: "Transporte",
                            lines =
                                listOfNotNull(
                                    "${option["originTerminal"] ?: ""} → ${option["destinationTerminal"] ?: ""}".takeIf {
                                        it != " → "
                                    },
                                    option["estimatedCost"]?.let { "Custo estimado · R$ $it" },
                                ),
                            icon = Icons.Default.DirectionsBus,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                            estimated = option["isDemo"] == true,
                        )
                    }
                }
                trip.accommodations.orEmpty().forEach { stay ->
                    item {
                        OverviewTile(
                            label = "Hospedagem",
                            title = stay.name,
                            lines = listOf(stay.address, "${stay.distanceToCommitmentKm} km · ${stay.estimatedTravelMinutes} min"),
                            icon = Icons.Default.Hotel,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                            estimated = stay.isDemo,
                        )
                    }
                }
                trip.terminals.orEmpty().forEach { terminal ->
                    item {
                        OverviewTile(
                            label = "Terminal",
                            title = terminal["name"]?.toString() ?: "Terminal",
                            lines = listOfNotNull(terminal["address"]?.toString(), terminal["distanceKm"]?.let { "$it km de distância" }),
                            icon = Icons.Default.LocationOn,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                            estimated = terminal["isDemo"] == true,
                        )
                    }
                }
            }
            item { SectionHeading("Roteiro dia a dia", modifier = Modifier.padding(horizontal = 20.dp)) }
            if (days.isEmpty()) {
                item {
                    InfoCard(
                        "Roteiro ainda não gerado",
                        "Toque em Reorganizar para gerar o planejamento desta viagem.",
                        Icons.Default.AutoAwesome,
                    )
                }
            } else {
                item {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        days.forEachIndexed { index, day ->
                            val (weekday, dayNumber) = dayLabel(day.date)
                            val selected = index == activeDay.coerceIn(0, days.lastIndex)
                            Surface(
                                onClick = { activeDay = index },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                shadowElevation = if (selected) 2.dp else 1.dp,
                            ) {
                                Column(
                                    Modifier.widthIn(min = 68.dp).padding(horizontal = 13.dp, vertical = 9.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(weekday.uppercase(), style = MaterialTheme.typography.labelSmall)
                                    Text(dayNumber, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                    Text("Dia ${index + 1}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
                if (selectedDay != null) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            selectedDay.activities.orEmpty().forEachIndexed { index, activity ->
                                TimelineActivity(
                                    time = activity.startsAt.substringAfter('T').take(5),
                                    title = activity.title,
                                    detail = activity.description,
                                    category = activity.category,
                                    estimated = activity.isDemo,
                                    last = index == selectedDay.activities.orEmpty().lastIndex,
                                )
                            }
                        }
                    }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Locais e estimativas são demonstrativos. Consulte o mapa para rotas atualizadas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, tripRouteUri(trip))) } },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp),
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ver trajeto no mapa")
                    }
                    ErrorText(vm)
                }
            }
        }
    }
}

@Composable private fun TripDetailHero(
    trip: TripDto,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    Box(Modifier.fillMaxWidth().height(280.dp).background(oceanBrush())) {
        Icon(
            Icons.Default.Public,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.08f),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(220.dp),
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            GlassIconButton(Icons.Default.ArrowBack, "Voltar", onBack)
            GlassIconButton(Icons.Default.Logout, "Sair", onSignOut)
        }
        Column(
            Modifier.align(Alignment.BottomStart).padding(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                "${trip.originCity.uppercase()}  →",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF9DDFD7),
                letterSpacing = 1.3.sp,
            )
            Text(trip.destination, style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text(
                "${dateRangeLabel(trip.arrivalDate, trip.returnDate)} · ${trip.stayDays} dias · ${trip.accommodationPreference}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.82f),
            )
        }
    }
}

@Composable private fun GlassIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.15f), onClick = onClick) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.padding(11.dp).size(19.dp))
    }
}

@Composable private fun SectionHeading(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(title, modifier = modifier, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable private fun CommitmentSummary(
    title: String,
    address: String,
    startsAt: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Icon(Icons.Default.Event, contentDescription = null, tint = Color(0xFF9DDFD7), modifier = Modifier.size(17.dp))
                Text("COMPROMISSO", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9DDFD7), letterSpacing = 1.sp)
            }
            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(address, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.78f))
            PhotoBadge(dateTimeLabel(startsAt))
        }
    }
}

private fun dayLabel(date: String): Pair<String, String> =
    try {
        val parsed = java.time.LocalDate.parse(date)
        parsed.format(java.time.format.DateTimeFormatter.ofPattern("EEE", java.util.Locale("pt", "BR"))) to parsed.dayOfMonth.toString()
    } catch (_: Exception) {
        date to date.takeLast(2)
    }

private fun dateTimeLabel(value: String): String =
    try {
        val parsed = java.time.OffsetDateTime.parse(value)
        parsed.format(java.time.format.DateTimeFormatter.ofPattern("d MMM · HH:mm", java.util.Locale("pt", "BR")))
    } catch (_: Exception) {
        value.replace('T', ' ').take(16)
    }

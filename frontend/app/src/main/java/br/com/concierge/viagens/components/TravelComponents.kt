package br.com.concierge.viagens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.concierge.viagens.viewmodels.ConciergeViewModel

@Composable fun Field(
    value: String,
    change: (String) -> Unit,
    label: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = change,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
    )
}

@Composable fun InfoCard(
    title: String,
    body: String,
    icon: ImageVector? = null,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            if (icon != null) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp).size(19.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable fun CategoryBadge(
    label: String,
    icon: ImageVector? = null,
) {
    val tone = categoryTone(label)
    Surface(shape = RoundedCornerShape(50), color = tone.first, contentColor = tone.second) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            icon?.let { Icon(it, contentDescription = null, modifier = Modifier.size(13.dp)) }
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable fun OverviewTile(
    label: String,
    title: String,
    lines: List<String>,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    estimated: Boolean = false,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Surface(shape = RoundedCornerShape(11.dp), color = categoryTone(label).first) {
                Icon(icon, contentDescription = null, tint = categoryTone(label).second, modifier = Modifier.padding(9.dp).size(17.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.7.sp,
                )
                if (estimated) CategoryBadge("Estimativa")
            }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            lines.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable fun TimelineActivity(
    time: String,
    title: String,
    detail: String,
    category: String,
    estimated: Boolean,
    last: Boolean,
) {
    val tone = categoryTone(category)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.width(56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = RoundedCornerShape(15.dp), color = tone.first, modifier = Modifier.size(52.dp)) {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(categoryIcon(category), contentDescription = null, tint = tone.second, modifier = Modifier.size(17.dp))
                    Text(time, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = tone.second, maxLines = 1)
                }
            }
            if (!last) Spacer(Modifier.padding(top = 5.dp).width(1.dp).height(20.dp).background(MaterialTheme.colorScheme.outlineVariant))
        }
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (estimated) CategoryBadge("Estimativa")
                }
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                CategoryBadge(category)
            }
        }
    }
}

@Composable private fun categoryTone(label: String): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when {
        label.contains("compromisso", true) -> scheme.primary to scheme.onPrimary
        label.contains("transporte", true) -> scheme.secondary to scheme.onSecondary
        label.contains("terminal", true) -> scheme.secondaryContainer to scheme.onSecondaryContainer
        label.contains("hospedagem", true) -> Color(0xFF1A4A6E) to Color.White
        label.contains("refei", true) -> Color(0xFFF4EBDD) to Color(0xFF765B32)
        else -> Color(0xFFE3F1EF) to Color(0xFF2D7F84)
    }
}

private fun categoryIcon(label: String): ImageVector =
    when {
        label.contains("compromisso", true) -> Icons.Default.Event
        label.contains("transporte", true) -> Icons.Default.DirectionsBus
        label.contains("terminal", true) -> Icons.Default.LocationOn
        label.contains("hospedagem", true) -> Icons.Default.Hotel
        label.contains("refei", true) -> Icons.Default.Restaurant
        label.contains("passeio", true) -> Icons.Default.Landscape
        else -> Icons.Default.LocalActivity
    }

@Composable fun ErrorText(vm: ConciergeViewModel) {
    if (vm.error.isNotBlank()) Text(vm.error, color = MaterialTheme.colorScheme.error)
    if (vm.success.isNotBlank()) Text(vm.success, color = MaterialTheme.colorScheme.primary)
}

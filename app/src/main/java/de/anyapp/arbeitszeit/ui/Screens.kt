*** End Patch
package de.anyapp.arbeitszeit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.anyapp.arbeitszeit.domain.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun StartScreen(vm: MainViewModel) {
    val today = LocalDate.now()
    val result = remember(vm.bookings.collectAsState().value, vm.schedule, vm.absences.collectAsState().value) {
        vm.calculate(today)
    }
    val status = vm.bookings.collectAsState().value.lastOrNull()?.kind
    val statusText = when (status) {
        BookingKind.WORK_START -> "Arbeitszeit läuft"
        BookingKind.BREAK_START -> "Pause läuft"
        else -> "Nicht gestartet"
    }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(today.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)), style = MaterialTheme.typography.titleMedium)
        Text(statusText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            MetricCard("Heute", "${result.workMinutes / 60}:${"%02d".format(result.workMinutes % 60)}")
            MetricCard("Soll", "${result.targetMinutes / 60}:${"%02d".format(result.targetMinutes % 60)}")
        }
        result.legalBreakWarning?.let { AssistChip(onClick = {}, label = { Text(it) }) }
        Spacer(Modifier.height(8.dp))
        LargeAction("Arbeitsbeginn", "Jetzt starten") { vm.record(BookingKind.WORK_START) }
        LargeAction("Pause", "Pause starten/beenden") {
            vm.record(if (status == BookingKind.BREAK_START) BookingKind.BREAK_END else BookingKind.BREAK_START)
        }
        LargeAction("Feierabend", "Arbeitsende erfassen") { vm.record(BookingKind.WORK_END) }
    }
}

@Composable private fun MetricCard(label: String, value: String) {
    ElevatedCard(Modifier.width(150.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable private fun LargeAction(title: String, subtitle: String, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(72.dp)) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(subtitle)
        }
    }
}

@Composable fun CalendarScreen(vm: MainViewModel) {
    val today = LocalDate.now()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items((-30..30).toList()) { offset ->
            val date = today.plusDays(offset.toLong())
            val result = vm.calculate(date)
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(date.format(DateTimeFormatter.ofPattern("EEE, dd.MM")))
                    Text("${result.workMinutes} / ${result.targetMinutes} min")
                }
            }
        }
    }
}

@Composable fun ReportsScreen(vm: MainViewModel) {
    val today = LocalDate.now()
    val weekStart = today.minusDays(today.dayOfWeek.value - 1L)
    val weekMinutes = (0..6).sumOf { vm.calculate(weekStart.plusDays(it.toLong())).workMinutes }
    val monthMinutes = (1..today.lengthOfMonth()).sumOf {
        vm.calculate(LocalDate.of(today.year, today.month, it)).workMinutes
    }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Auswertungen", style = MaterialTheme.typography.headlineSmall)
        ElevatedCard(Modifier.fillMaxWidth()) { Text("Aktuelle Woche: ${weekMinutes / 60} h ${weekMinutes % 60} min", Modifier.padding(16.dp)) }
        ElevatedCard(Modifier.fillMaxWidth()) { Text("Aktueller Monat: ${monthMinutes / 60} h ${monthMinutes % 60} min", Modifier.padding(16.dp)) }
    }
}

@Composable fun HistoryScreen(vm: MainViewModel) {
    val bookings by vm.bookings.collectAsState()
    val corrections by vm.corrections.collectAsState()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Buchungshistorie", style = MaterialTheme.typography.headlineSmall) }
        items(bookings.sortedByDescending { it.timestamp }) { booking ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(booking.kind.name)
                    Text(booking.timestamp.atZone(ZoneId.of("Europe/Berlin")).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")))
                }
            }
        }
        if (corrections.isNotEmpty()) {
            item { Text("Änderungshistorie", style = MaterialTheme.typography.titleMedium) }
            items(corrections) { correction ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Text("${correction.changedAt.atZone(ZoneId.of("Europe/Berlin"))}: ${correction.reason}", Modifier.padding(12.dp))
                }
            }
        }
    }
}

@Composable fun AbsencesScreen(vm: MainViewModel) {
    val absences by vm.absences.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Abwesenheiten", style = MaterialTheme.typography.headlineSmall)
        if (absences.isEmpty()) Text("Noch keine Abwesenheiten erfasst.")
        absences.forEach { absence ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(absence.type.name)
                    Text("${absence.date} · ${absence.creditedMinutes / 60} h")
                }
            }
        }
    }
}

@Composable fun SettingsScreen(vm: MainViewModel) {
    var nightStart by remember { mutableStateOf(true) }
    var cloudEnabled by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Einstellungen", style = MaterialTheme.typography.headlineSmall)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Nachtschichten dem Starttag zuordnen") }
            Switch(checked = nightStart, onCheckedChange = { nightStart = it })
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Google Cloud-Sync") }
            Switch(checked = cloudEnabled, onCheckedChange = { cloudEnabled = it })
        }
        Text("Lokale Exporte und Backups sind in den Speicherzugriffsfunktionen verfügbar.", style = MaterialTheme.typography.bodyMedium)
        ElevatedCard(Modifier.fillMaxWidth()) { Text("Urlaub, Krankheit, Feiertage und Sollzeiten werden über die lokale Datenbank verwaltet.", Modifier.padding(16.dp)) }
    }
}

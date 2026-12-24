package de.anyapp.arbeitszeit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.anyapp.arbeitszeit.data.Repository
import de.anyapp.arbeitszeit.domain.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.*

class MainViewModel(private val repository: Repository) : ViewModel() {
    val bookings = repository.bookings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val corrections = repository.corrections.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val absences = repository.absences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var schedule by mutableStateOf(
        WorkSchedule(
            type = ScheduleType.FIXED,
            targetMinutesByWeekday = mapOf(
                DayOfWeek.MONDAY to 480, DayOfWeek.TUESDAY to 480,
                DayOfWeek.WEDNESDAY to 480, DayOfWeek.THURSDAY to 480,
                DayOfWeek.FRIDAY to 420, DayOfWeek.SATURDAY to 0,
                DayOfWeek.SUNDAY to 0
            )
        )
    )

    fun record(kind: BookingKind) {
        viewModelScope.launch { repository.addBooking(kind, Instant.now()) }
    }

    fun calculate(date: LocalDate): WorkDayResult =
        TimeCalculations.calculateDay(
            date,
            bookings.value,
            schedule,
            absences.value
        )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as ArbeitszeitApplication
        val vm = MainViewModel(app.repository)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                AppScaffold(vm)
            }
        }
    }
}

@Composable
fun AppScaffold(vm: MainViewModel) {
    val nav = rememberNavController()
    val destinations = listOf(
        Triple("start", "Start", Icons.Default.Home),
        Triple("calendar", "Kalender", Icons.Default.CalendarMonth),
        Triple("reports", "Auswertungen", Icons.Default.BarChart),
        Triple("history", "Historie", Icons.Default.History),
        Triple("absences", "Abwesenheiten", Icons.Default.EventBusy),
        Triple("settings", "Einstellungen", Icons.Default.Settings)
    )
    Scaffold(
        bottomBar = {
            NavigationBar {
                destinations.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = false,
                        onClick = { nav.navigate(route) { launchSingleTop = true } },
                        icon = { Icon(icon, null) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(navController = nav, startDestination = "start", modifier = Modifier.padding(padding)) {
            composable("start") { StartScreen(vm) }
            composable("calendar") { CalendarScreen(vm) }
            composable("reports") { ReportsScreen(vm) }
            composable("history") { HistoryScreen(vm) }
            composable("absences") { AbsencesScreen(vm) }
            composable("settings") { SettingsScreen(vm) }
        }
    }
}

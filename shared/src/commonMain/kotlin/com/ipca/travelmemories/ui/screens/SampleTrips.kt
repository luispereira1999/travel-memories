/**
 * Provisório: viagens de exemplo e uma fila de botões para ver cada estado no telemóvel.
 * Com dados reais, este ficheiro sai e o AppNavigation chama o TripsScreen.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.trips.MemoryTripStore
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripStore
import com.ipca.travelmemories.ui.rememberToday
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** Mostra a fila de botões dos estados. */
private const val SHOW_STATE_SWITCH = true

/** As viagens criadas na app. Perdem-se ao fechá-la. */
val SampleTripStore: TripStore = MemoryTripStore()

/** Ao abrir a app, as viagens criadas antes já se perderam. As capas delas estão em ficheiros e têm de sair. */
@Composable
fun ForgetLostCovers() {
    val photos = rememberPhotoStore()
    LaunchedEffect(Unit) {
        if (SampleTripStore.trips.value.isEmpty()) withContext(Dispatchers.Default) { photos.deleteAllKept() }
    }
}

private fun past(destination: String, year: Int, month: Int) =
    Trip(destination, destination, emptyList(), LocalDate(year, month, 10), LocalDate(year, month, 17), "EUR")

private fun italy(today: LocalDate) = Trip(
    id = "Itália",
    destination = "Itália",
    cities = listOf("Roma", "Nápoles", "Amalfi"),
    start = today.minus(3, DateTimeUnit.DAY),
    end = today.plus(5, DateTimeUnit.DAY),
    currency = "EUR",
)

private fun japan(today: LocalDate) = Trip(
    id = "Japão",
    destination = "Japão",
    cities = listOf("Tóquio", "Quioto"),
    start = today.plus(12, DateTimeUnit.DAY),
    end = today.plus(25, DateTimeUnit.DAY),
    currency = "JPY",
)

private val SamplePast = listOf(past("Islândia", 2026, 2), past("Marrocos", 2025, 5), past("Açores", 2024, 7))

/** Dez viagens, para ver a grelha comprida. */
private val SampleManyPast = SamplePast + listOf(
    past("Noruega", 2024, 3),
    past("Peru", 2023, 9),
    past("Grécia", 2023, 6),
    past("Escócia", 2022, 10),
    past("Vietname", 2022, 4),
    past("Madeira", 2021, 8),
    past("Cabo Verde", 2019, 12),
)

/** As viagens criadas juntam-se às de exemplo de cada caso. */
private enum class SampleCase(val label: String, val trips: (today: LocalDate) -> List<Trip>) {
    InProgress("A decorrer", { SamplePast + italy(it) }),
    Upcoming("Próxima", { SamplePast + japan(it) }),
    Many("Muitas", { SampleManyPast }),
    NoTrips("Sem viagens", { emptyList() }),
    Loading("A carregar", { emptyList() }),
    Offline("Sem internet", { SamplePast + italy(it) }),
}

@Composable
fun SampleTripsScreen(
    onOpenProfile: () -> Unit,
    onCreateTrip: () -> Unit,
    onOpenTrip: (String) -> Unit,
    newTripId: String?,
    onNewTripShown: () -> Unit,
) {
    val created by SampleTripStore.trips.collectAsState()
    val today = rememberToday()
    var case by rememberSaveable { mutableStateOf(SampleCase.InProgress) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        if (SHOW_STATE_SWITCH) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SampleCase.entries.forEach { option ->
                    FilterChip(
                        selected = option == case,
                        onClick = { case = option },
                        label = { Text(option.label) },
                    )
                }
            }
        }
        TripsScreen(
            state = if (case == SampleCase.Loading) TripsState.Loading else tripsState(case.trips(today) + created, today),
            profileInitial = "L",
            onOpenProfile = onOpenProfile,
            onCreateTrip = onCreateTrip,
            onOpenTrip = onOpenTrip,
            modifier = Modifier.weight(1f),
            offline = case == SampleCase.Offline,
            today = today,
            newTripId = newTripId,
            onNewTripShown = onNewTripShown,
        )
    }
}

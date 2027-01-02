/**
 * Provisório: viagens de exemplo e uma fila de botões para ver cada estado no telemóvel.
 * Com dados reais, este ficheiro sai e o AppNavigation chama o TripsScreen.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.photos.rememberPhotoPicker
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.add_photos_title
import com.ipca.travelmemories.resources.new_trip_cover_gallery
import com.ipca.travelmemories.trips.MemoryTripStore
import com.ipca.travelmemories.trips.Money
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.trips.TripStore
import com.ipca.travelmemories.trips.deleteTrip
import com.ipca.travelmemories.trips.tripPhotos
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.readToday
import com.ipca.travelmemories.ui.rememberToday
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** Mostra a fila de botões dos estados. */
private const val SHOW_STATE_SWITCH = true

/** Ao abrir a app, as viagens criadas antes já se perderam. As fotos delas estão em ficheiros e têm de sair. */
@Composable
fun ForgetLostPhotos() {
    val photos = rememberPhotoStore()
    LaunchedEffect(Unit) {
        val store = SampleTripStore
        val hasPhotos = store.trips.value.any { tripPhotos(it, store.days.value[it.id].orEmpty()).isNotEmpty() }
        if (!hasPhotos) withContext(Dispatchers.Default) { photos.deleteAllKept() }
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

private val Italy = italy(readToday())
private val Japan = japan(readToday())
private val SampleIds = (SampleManyPast + Italy + Japan).map { it.id }.toSet()

/** Dias com texto, com despesas em duas moedas, vazios e um hotel já pago num dia que ainda não chegou. */
private val ItalyDays = listOf(
    TripDay(
        date = Italy.start,
        text = "Aterrámos ao fim da tarde e fomos logo jantar perto do hotel.",
        expenses = listOf(Money(12000, "EUR"), Money(2350, "EUR"), Money(1899, "GBP")),
    ),
    TripDay(Italy.start.plus(1, DateTimeUnit.DAY), text = "Dia de andar a pé, sem planos."),
    TripDay(
        date = Italy.start.plus(3, DateTimeUnit.DAY),
        text = "Chegámos ao Coliseu antes das filas. À tarde perdemo-nos em Trastevere e acabámos a comer pizza.",
        expenses = listOf(Money(1450, "EUR"), Money(1400, "EUR"), Money(1800, "EUR")),
    ),
    TripDay(Italy.start.plus(5, DateTimeUnit.DAY), expenses = listOf(Money(16000, "EUR"))),
)

/** As viagens de exemplo e as criadas na app. Perdem-se ao fechá-la. */
val SampleTripStore: TripStore = MemoryTripStore(
    trips = SampleManyPast + Italy + Japan,
    days = mapOf(Italy.id to ItalyDays),
)

/** As viagens criadas juntam-se às de exemplo de cada caso. */
private enum class SampleCase(val label: String, val trips: List<Trip>) {
    InProgress("A decorrer", SamplePast + Italy),
    Upcoming("Próxima", SamplePast + Japan),
    Many("Muitas", SampleManyPast),
    NoTrips("Sem viagens", emptyList()),
    Loading("A carregar", emptyList()),
    Offline("Sem internet", SamplePast + Italy);

    fun shows(trip: Trip): Boolean = trip.id !in SampleIds || trips.any { it.id == trip.id }
}

@Composable
fun SampleTripScreen(
    tripId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddPhotos: (LocalDate) -> Unit,
    onWriteDiary: (LocalDate) -> Unit,
    onAddExpense: (LocalDate) -> Unit,
    onOpenPhoto: (String) -> Unit,
) {
    val trips by SampleTripStore.trips.collectAsState()
    val days by SampleTripStore.days.collectAsState()
    val photos = rememberPhotoStore()
    val trip = trips.firstOrNull { it.id == tripId }
    // Depois de apagada, a viagem continua à vista enquanto o ecrã fecha.
    var shown by remember { mutableStateOf(trip to days[tripId].orEmpty()) }
    if (trip != null) shown = trip to days[tripId].orEmpty()
    LaunchedEffect(trip == null) { if (trip == null) onBack() }
    val (shownTrip, shownDays) = shown
    if (shownTrip == null) return
    TripScreen(
        trip = shownTrip,
        days = shownDays,
        actions = TripActions(
            onBack = onBack,
            onEdit = onEdit,
            onDelete = { deleteTrip(tripId, SampleTripStore, photos) },
            onAddPhotos = onAddPhotos,
            onWriteDiary = onWriteDiary,
            onAddExpense = onAddExpense,
            onOpenPhoto = onOpenPhoto,
        ),
    )
}

/** Faz as vezes de "Juntar fotos": as que se escolhem ficam todas no dia que estava à vista. */
@Composable
fun SampleAddPhotosScreen(tripId: String, date: LocalDate, onDone: () -> Unit) {
    val photos = rememberPhotoStore()
    val scope = rememberCoroutineScope()
    val picker = rememberPhotoPicker(
        onPicked = { sources ->
            scope.launch {
                val kept = sources.mapNotNull { photos.import(it)?.photo }.filter(photos::keep)
                if (kept.isNotEmpty()) SampleTripStore.addPhotos(tripId, date, kept)
                onDone()
            }
        },
        onFailed = {},
        maxPhotos = 10,
    )
    PlaceholderScreen(
        title = Res.string.add_photos_title,
        exit = HeaderExit.Cancel,
        onExit = onDone,
        action = Res.string.new_trip_cover_gallery.takeIf { picker != null },
        onAction = { picker?.openGallery() },
    )
}

@Composable
fun SampleTripsScreen(
    onOpenProfile: () -> Unit,
    onCreateTrip: () -> Unit,
    onOpenTrip: (String) -> Unit,
    newTripId: String?,
    onNewTripShown: () -> Unit,
) {
    val trips by SampleTripStore.trips.collectAsState()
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
            state = if (case == SampleCase.Loading) TripsState.Loading else tripsState(trips.filter(case::shows), today),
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

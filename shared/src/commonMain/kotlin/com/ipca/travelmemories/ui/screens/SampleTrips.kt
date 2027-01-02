/**
 * Provisório: viagens de exemplo, com imagens de teste em composeResources/files/sample, e uma fila de botões para ver cada estado no telemóvel.
 * Com dados reais, este ficheiro sai e o AppNavigation chama o TripsScreen.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.trips.Expense
import com.ipca.travelmemories.trips.ExpenseCategory
import com.ipca.travelmemories.trips.MemoryTripStore
import com.ipca.travelmemories.trips.Money
import com.ipca.travelmemories.trips.Removal
import com.ipca.travelmemories.trips.RemovedExpense
import com.ipca.travelmemories.trips.RemovedPhoto
import com.ipca.travelmemories.trips.RemovedText
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.trips.TripFocus
import com.ipca.travelmemories.trips.TripPhoto
import com.ipca.travelmemories.trips.TripStore
import com.ipca.travelmemories.trips.contentsLeftOut
import com.ipca.travelmemories.trips.deleteTrip
import com.ipca.travelmemories.trips.photosInOrder
import com.ipca.travelmemories.trips.tripPhotos
import com.ipca.travelmemories.trips.updateTrip
import com.ipca.travelmemories.ui.components.undoMillis
import com.ipca.travelmemories.ui.readToday
import com.ipca.travelmemories.ui.rememberToday
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** Mostra a fila de botões dos estados. */
private const val SHOW_STATE_SWITCH = true

private var samplePhotosReady = false

/**
 * Ao abrir a app, as viagens criadas antes já se perderam: as fotos delas saem, e as de exemplo voltam todas.
 * É uma vez por processo: ao recriar a atividade, as viagens continuam em memória e as fotos têm de ficar.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun PrepareSamplePhotos() {
    val photos = rememberPhotoStore()
    LaunchedEffect(Unit) {
        if (samplePhotosReady) return@LaunchedEffect
        withContext(Dispatchers.Default) {
            photos.deleteAllKept()
            tripPhotos(Italy, ItalyDays).forEach { photo ->
                // O nome do ficheiro começa pelo nome da imagem, que assim se repete em várias fotos.
                photos.addSample(photo, Res.readBytes("files/sample/${photo.fileName.substringBefore('_')}.jpg"))
            }
        }
        samplePhotosReady = true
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
    cover = Photo("costa_capa.jpg"),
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

private fun expense(id: Int, units: Long, category: ExpenseCategory, description: String = "", currency: String = "EUR") =
    Expense("exemplo-$id", Money(units, currency), category, description)

private fun photo(image: String, number: Int, date: LocalDate, hour: Int, minute: Int, caption: String = "") =
    Photo("${image}_$number.jpg", date.atTime(hour, minute), caption)

/** Um dia com muitas fotos, para ver a grelha comprida e o "+" da viagem. */
private fun manyPhotos(date: LocalDate): List<Photo> {
    val images = listOf("montanha", "rua", "mercado", "poente", "torre", "costa", "floresta", "neve", "noite", "panorama", "gruta")
    return List(24) { photo(images[it % images.size], 100 + it, date, 9 + it / 3, it % 3 * 20) }
}

/** Dias com fotos, com texto, com despesas em duas moedas e uma sem descrição, vazios e um hotel já pago num dia que ainda não chegou. */
private val ItalyDays = listOf(
    TripDay(
        date = Italy.start,
        photos = listOf(photo("noite", 1, Italy.start, 21, 40, "A primeira noite")),
        text = "Aterrámos ao fim da tarde e fomos logo jantar perto do hotel.",
        expenses = listOf(
            expense(1, 1899, ExpenseCategory.Food, "Pequeno-almoço no aeroporto de Londres", "GBP"),
            expense(2, 8350, ExpenseCategory.Transport, "Comboio e táxi até ao hotel"),
            expense(3, 12000, ExpenseCategory.Accommodation, "Hotel em Roma"),
            expense(4, 2350, ExpenseCategory.Food),
        ),
    ),
    TripDay(
        date = Italy.start.plus(1, DateTimeUnit.DAY),
        photos = listOf(
            photo("torre", 2, Italy.start.plus(1, DateTimeUnit.DAY), 10, 15),
            photo("panorama", 3, Italy.start.plus(1, DateTimeUnit.DAY), 17, 5, "Vista do miradouro"),
        ),
        text = "Dia de andar a pé, sem planos.",
    ),
    TripDay(
        date = Italy.start.plus(2, DateTimeUnit.DAY),
        photos = listOf(
            photo("costa", 4, Italy.start.plus(2, DateTimeUnit.DAY), 11, 0, "Amalfi"),
            photo("rua", 5, Italy.start.plus(2, DateTimeUnit.DAY), 13, 30),
            photo("neve", 6, Italy.start.plus(2, DateTimeUnit.DAY), 15, 10),
            // Como uma captura de ecrã, sem data.
            Photo("bilhete_7.jpg"),
        ),
        expenses = listOf(
            expense(5, 2400, ExpenseCategory.Gifts, "Postais e um íman"),
            expense(6, 3820, ExpenseCategory.Food, "Jantar junto ao Tibre"),
        ),
    ),
    TripDay(
        date = Italy.start.plus(3, DateTimeUnit.DAY),
        photos = manyPhotos(Italy.start.plus(3, DateTimeUnit.DAY)),
        text = "Chegámos ao Coliseu antes das filas. À tarde perdemo-nos em Trastevere e acabámos a comer pizza.",
        expenses = listOf(
            expense(7, 1800, ExpenseCategory.Art, "Entrada no Coliseu"),
            expense(8, 1400, ExpenseCategory.Transport, "Bilhetes de metro"),
            expense(9, 1450, ExpenseCategory.Food, "Pizza em Trastevere"),
        ),
    ),
    TripDay(
        date = Italy.start.plus(5, DateTimeUnit.DAY),
        expenses = listOf(expense(10, 16000, ExpenseCategory.Accommodation, "Hotel em Nápoles")),
    ),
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

private var sampleCase by mutableStateOf(SampleCase.InProgress)

/** As viagens do caso escolhido, com as criadas. */
@Composable
internal fun sampleTripsShown(): List<Trip> {
    val trips by SampleTripStore.trips.collectAsState()
    return trips.filter(sampleCase::shows)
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
    onOpenExpense: (String) -> Unit,
    /** O que mostrar ao voltar, e o que fazer depois de estar à vista. */
    focus: TripFocus?,
    onFocusShown: () -> Unit,
    removal: Removal,
    /** Recebe a foto, a despesa ou o texto que voltou e o dia dela. */
    onPutBack: (TripFocus) -> Unit,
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
            onOpenExpense = onOpenExpense,
        ),
        focus = focus,
        onFocusShown = onFocusShown,
        removed = removal.pending?.takeIf { it.tripId == tripId },
        onUndoRemove = {
            when (val removed = removal.pending) {
                is RemovedPhoto -> onPutBack(TripFocus(removed.date, fileName = removed.photo.fileName))
                is RemovedExpense -> onPutBack(TripFocus(removed.date, expenseId = removed.expense.id))
                is RemovedText -> onPutBack(TripFocus(removed.date, isText = true))
                null -> Unit
            }
            removal.undo()
        },
    )
}

@Composable
fun SampleEditTripScreen(tripId: String, removal: Removal, onBack: () -> Unit) {
    val photos = rememberPhotoStore()
    // Lê-se só ao abrir: o que se guarda não muda o ecrã enquanto ele fecha.
    val trip = remember { SampleTripStore.trips.value.firstOrNull { it.id == tripId } }
    // Por exemplo, se o sistema fechou a app e as viagens se perderam.
    LaunchedEffect(trip == null) { if (trip == null) onBack() }
    if (trip == null) return
    TripFormScreen(
        trip = trip,
        leftOut = { edited ->
            contentsLeftOut(trip, edited, SampleTripStore.days.value[tripId].orEmpty(), SampleTripStore.draftDays(tripId))
        },
        onLeave = onBack,
        onSave = { edited ->
            updateTrip(edited, SampleTripStore, photos)
            removal.tripChanged(trip, edited)
            onBack()
        },
    )
}

@Composable
fun SamplePhotoScreen(
    tripId: String,
    photoId: String,
    removal: Removal,
    onBack: () -> Unit,
    onShown: (TripFocus) -> Unit,
) {
    val trips by SampleTripStore.trips.collectAsState()
    val days by SampleTripStore.days.collectAsState()
    val undoMillis = undoMillis()
    // Ao sair, o que está à vista não muda: a foto removida continua lá enquanto o ecrã fecha.
    var last by remember { mutableStateOf<List<TripPhoto>?>(null) }
    val trip = trips.firstOrNull { it.id == tripId }
    val photos = last ?: photosInOrder(days[tripId].orEmpty())
    val exists = trip != null && photos.any { it.photo.fileName == photoId }
    var opened by rememberSaveable { mutableStateOf(false) }
    val isLost = trip == null || photos.isEmpty() || (!opened && !exists)
    // Por exemplo, se o sistema fechou a app e as viagens se perderam.
    LaunchedEffect(isLost) { if (isLost) onBack() else opened = true }
    if (isLost) return

    fun leave(removing: String? = null) {
        // Um segundo toque enquanto o ecrã fecha saía também da viagem.
        if (last != null) return
        last = photos
        if (removing != null) removal.removePhoto(tripId, removing, undoMillis)
        onBack()
    }
    PhotoScreen(
        trip = trip,
        photos = photos,
        initialPhoto = photoId,
        actions = PhotoActions(
            onBack = { leave() },
            onShown = onShown,
            onCaption = { fileName, caption -> SampleTripStore.setCaption(tripId, fileName, caption) },
            onDay = { fileName, date -> SampleTripStore.movePhoto(tripId, fileName, date) },
            onRemove = { leave(removing = it) },
        ),
    )
}

/** Uma despesa nova leva o dia que estava à vista. Para editar, leva o "id". */
@Composable
fun SampleExpenseScreen(
    tripId: String,
    date: LocalDate?,
    expenseId: String?,
    removal: Removal,
    onBack: () -> Unit,
    onSaved: (TripFocus) -> Unit,
) {
    val undoMillis = undoMillis()
    // Lê-se só ao abrir: o que se guarda ou remove não muda o ecrã enquanto ele fecha.
    val trip = remember { SampleTripStore.trips.value.firstOrNull { it.id == tripId } }
    val found = remember {
        SampleTripStore.days.value[tripId].orEmpty().firstNotNullOfOrNull { day ->
            day.expenses.firstOrNull { it.id == expenseId }?.let { it to day.date }
        }
    }
    val day = found?.second ?: date
    // Por exemplo, se o sistema fechou a app e as viagens se perderam.
    val isLost = trip == null || day == null
    LaunchedEffect(isLost) { if (isLost) onBack() }
    if (isLost) return
    ExpenseScreen(
        trip = trip,
        expense = found?.first,
        day = day,
        onLeave = onBack,
        onSave = { chosen, expense ->
            if (found == null) {
                SampleTripStore.addExpense(tripId, chosen, expense)
            } else {
                SampleTripStore.updateExpense(tripId, chosen, expense)
            }
            onSaved(TripFocus(chosen, expenseId = expense.id))
        },
        onRemove = {
            if (expenseId != null) removal.removeExpense(tripId, expenseId, undoMillis)
            onBack()
        },
    )
}

@Composable
fun SampleDiaryScreen(
    tripId: String,
    date: LocalDate,
    removal: Removal,
    onBack: () -> Unit,
    onAddPhotos: (LocalDate) -> Unit,
    onSaved: (TripFocus) -> Unit,
) {
    val undoMillis = undoMillis()
    val days by SampleTripStore.days.collectAsState()
    // Lê-se só ao abrir: o que se guarda ou remove não muda o ecrã enquanto ele fecha.
    val trip = remember { SampleTripStore.trips.value.firstOrNull { it.id == tripId } }
    val opened = remember { days[tripId].orEmpty() }
    // Por exemplo, se o sistema fechou a app e as viagens se perderam.
    LaunchedEffect(trip == null) { if (trip == null) onBack() }
    if (trip == null) return
    DiaryScreen(
        trip = trip,
        day = date,
        saved = opened.firstOrNull { it.date == date }?.text.orEmpty(),
        draft = remember { SampleTripStore.textDraft(tripId, date) },
        daysWithText = remember { opened.filter { it.text.isNotBlank() }.map { it.date }.toSet() },
        photosOf = { day -> days[tripId].orEmpty().firstOrNull { it.date == day }?.photos.orEmpty() },
        actions = DiaryActions(
            onLeave = onBack,
            onDraft = { SampleTripStore.keepTextDraft(tripId, date, it) },
            onSave = { chosen, text ->
                SampleTripStore.saveText(tripId, date, chosen, text)
                onSaved(TripFocus(chosen, isText = true))
            },
            onRemove = {
                removal.removeText(tripId, date, undoMillis)
                onBack()
            },
            onAddPhotos = onAddPhotos,
        ),
    )
}

@Composable
fun SampleAddPhotosScreen(
    tripId: String,
    date: LocalDate,
    onLeave: () -> Unit,
    /** Recebe os dias em que ficaram fotos. */
    onSaved: (Set<LocalDate>) -> Unit,
) {
    val trips by SampleTripStore.trips.collectAsState()
    val trip = trips.firstOrNull { it.id == tripId } ?: return
    AddPhotosScreen(
        trip = trip,
        shownDay = date,
        onLeave = onLeave,
        onSave = { photos ->
            SampleTripStore.addPhotos(tripId, photos)
            onSaved(photos.keys)
        },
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
    val trips = sampleTripsShown()
    val today = rememberToday()
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        if (SHOW_STATE_SWITCH) {
            SampleChips(SampleCase.entries, sampleCase, { it.label }) { sampleCase = it }
        }
        TripsScreen(
            state = if (sampleCase == SampleCase.Loading) TripsState.Loading else tripsState(trips, today),
            profileInitial = SampleProfile.initial,
            onOpenProfile = onOpenProfile,
            onCreateTrip = onCreateTrip,
            onOpenTrip = onOpenTrip,
            modifier = Modifier.weight(1f),
            offline = sampleCase == SampleCase.Offline,
            today = today,
            newTripId = newTripId,
            onNewTripShown = onNewTripShown,
        )
    }
}

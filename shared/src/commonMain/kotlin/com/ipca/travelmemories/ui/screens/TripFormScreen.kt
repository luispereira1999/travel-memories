/**
 * Ecrãs "Nova viagem" e "Editar viagem", com os erros dos campos. Os painéis estão no NewTripSheets.kt.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.ipca.travelmemories.photos.CoverModel
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.rememberPhotoPicker
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.currency_change
import com.ipca.travelmemories.resources.currency_chosen
import com.ipca.travelmemories.resources.currency_from_destination
import com.ipca.travelmemories.resources.currency_from_phone
import com.ipca.travelmemories.resources.currency_option_destination
import com.ipca.travelmemories.resources.edit_trip_body
import com.ipca.travelmemories.resources.edit_trip_leave
import com.ipca.travelmemories.resources.edit_trip_save
import com.ipca.travelmemories.resources.ic_check
import com.ipca.travelmemories.resources.ic_chevron
import com.ipca.travelmemories.resources.ic_close
import com.ipca.travelmemories.resources.ic_plus
import com.ipca.travelmemories.resources.leave_body
import com.ipca.travelmemories.resources.new_trip_add_city
import com.ipca.travelmemories.resources.new_trip_body
import com.ipca.travelmemories.resources.new_trip_choose
import com.ipca.travelmemories.resources.new_trip_cities
import com.ipca.travelmemories.resources.new_trip_city_name
import com.ipca.travelmemories.resources.new_trip_dates
import com.ipca.travelmemories.resources.new_trip_dates_empty
import com.ipca.travelmemories.resources.new_trip_destination
import com.ipca.travelmemories.resources.new_trip_destination_empty
import com.ipca.travelmemories.resources.new_trip_end
import com.ipca.travelmemories.resources.new_trip_optional
import com.ipca.travelmemories.resources.new_trip_remove_city
import com.ipca.travelmemories.resources.new_trip_save
import com.ipca.travelmemories.resources.new_trip_start
import com.ipca.travelmemories.resources.new_trip_title
import com.ipca.travelmemories.resources.photo_preparing
import com.ipca.travelmemories.resources.trip_days
import com.ipca.travelmemories.resources.trip_edit
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripContents
import com.ipca.travelmemories.trips.TripDraft
import com.ipca.travelmemories.trips.TripIssue
import com.ipca.travelmemories.trips.World
import com.ipca.travelmemories.trips.isPostponed
import com.ipca.travelmemories.trips.loadWorld
import com.ipca.travelmemories.trips.tripDays
import com.ipca.travelmemories.trips.withCity
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppTextField
import com.ipca.travelmemories.ui.components.ErrorText
import com.ipca.travelmemories.ui.components.FieldLabel
import com.ipca.travelmemories.ui.components.FullHeightLayout
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.ScreenHeader
import com.ipca.travelmemories.ui.rememberToday
import com.ipca.travelmemories.ui.weekdayDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private val StartDateShape = RoundedCornerShape(topStart = 24.dp, topEnd = 8.dp, bottomEnd = 8.dp, bottomStart = 24.dp)
private val EndDateShape = RoundedCornerShape(topStart = 8.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 8.dp)

private const val MAX_NAME_LENGTH = 60

private enum class TripFormSheet { Dates, Currency, Leave, DaysLeftOut }

private val CitiesSaver = listSaver<List<String>, String>(save = { it }, restore = { it })
private val DateSaver = listSaver<LocalDate?, Long>(
    save = { listOfNotNull(it?.toEpochDays()) },
    restore = { saved -> saved.firstOrNull()?.let(LocalDate::fromEpochDays) },
)

private val CoverSaver = listSaver<Photo?, String>(
    save = { listOfNotNull(it?.fileName, it?.takenAt?.toString()) },
    restore = { saved -> saved.firstOrNull()?.let { Photo(it, saved.getOrNull(1)?.let(LocalDateTime::parse)) } },
)

@OptIn(ExperimentalUuidApi::class)
@Composable
fun TripFormScreen(
    onLeave: () -> Unit,
    onSave: (Trip) -> Unit,
    /** A viagem a editar. Nula numa nova. */
    trip: Trip? = null,
    /** O que a viagem tem em dias que ficam fora das datas novas. */
    leftOut: (Trip) -> TripContents? = { null },
) {
    val destination = rememberTextFieldState(trip?.destination.orEmpty())
    var cities by rememberSaveable(stateSaver = CitiesSaver) { mutableStateOf(trip?.cities.orEmpty()) }
    var addingCity by rememberSaveable { mutableStateOf(false) }
    val city = rememberTextFieldState()
    var start by rememberSaveable(stateSaver = DateSaver) { mutableStateOf(trip?.start) }
    var end by rememberSaveable(stateSaver = DateSaver) { mutableStateOf(trip?.end) }
    // Ao editar, a moeda não segue o destino: trocar "Japão" por "Tóquio" passava a viagem para outra sem se dar por isso.
    var chosenCurrency by rememberSaveable { mutableStateOf(trip?.currency) }
    var savedCover by rememberSaveable(stateSaver = CoverSaver) { mutableStateOf(trip?.cover) }
    val photos = rememberPhotoStore()
    val cover = viewModel { CoverModel(photos, savedCover, saved = trip?.cover) }
    LaunchedEffect(cover.photo) { savedCover = cover.photo }
    val picker = rememberPhotoPicker(
        onPicked = { sources -> sources.firstOrNull()?.let(cover::choose) },
        onFailed = cover::pickerFailed,
    )
    var openSheet by rememberSaveable { mutableStateOf<TripFormSheet?>(null) }
    /** Os erros só aparecem depois de se carregar no botão. */
    var tried by rememberSaveable { mutableStateOf(false) }
    var rejections by remember { mutableIntStateOf(0) }
    var saved by remember { mutableStateOf(false) }
    /** Carregou-se no botão com a foto ainda a ser preparada. */
    var waitingForPhoto by remember { mutableStateOf(false) }

    val today = rememberToday()
    val world = rememberWorld()
    val country = world?.countryNamed(destination.text.toString())
    val suggestedCurrency = country?.currency ?: world?.phoneCurrency
    val draft = TripDraft(
        destination = destination.text.toString(),
        cities = cities,
        pendingCity = city.text.toString(),
        start = start,
        end = end,
        chosenCurrency = chosenCurrency,
        cover = cover.photo,
    )
    val untouched = !cover.preparing && if (trip == null) draft.isUntouched else !draft.changes(trip)
    val followsDestination = chosenCurrency == null || (trip != null && chosenCurrency == suggestedCurrency)
    val issues = if (tried) draft.issues else emptyList()

    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    val destinationFocus = remember { FocusRequester() }
    val datesInView = remember { BringIntoViewRequester() }
    val coverInView = remember { BringIntoViewRequester() }

    fun leave() {
        // Quem quer sair, ou ainda muda alguma coisa, já não quer a viagem guardada quando a foto acabar.
        waitingForPhoto = false
        focusManager.clearFocus()
        if (untouched) onLeave() else openSheet = TripFormSheet.Leave
    }

    fun open(sheet: TripFormSheet) {
        waitingForPhoto = false
        focusManager.clearFocus()
        openSheet = sheet
    }

    fun save(moveDays: Boolean = false) {
        // Ao guardar, o ecrã ainda se vê enquanto fecha: um segundo toque não cria outra viagem.
        val currency = trip?.currency ?: suggestedCurrency
        if (saved || currency == null) return
        focusManager.clearFocus()
        val result = draft.toTrip(trip?.id ?: Uuid.random().toString(), currency)
        tried = true
        if (result == null) {
            rejections++
            return
        }
        if (cover.preparing) {
            waitingForPhoto = true
            return
        }
        if (!moveDays && leftOut(result)?.isEmpty == false) {
            openSheet = TripFormSheet.DaysLeftOut
            return
        }
        if (!cover.keep()) {
            rejections++
            return
        }
        saved = true
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        onSave(result)
    }

    LaunchedEffect(rejections) {
        if (rejections == 0) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        when (draft.issues.firstOrNull()) {
            TripIssue.DestinationEmpty -> destinationFocus.requestFocus()
            TripIssue.DatesEmpty -> datesInView.bringIntoView()
            // Sem nada por preencher, o que falhou foi a foto.
            null -> coverInView.bringIntoView()
        }
    }
    LaunchedEffect(waitingForPhoto, cover.preparing) {
        if (!waitingForPhoto || cover.preparing) return@LaunchedEffect
        waitingForPhoto = false
        // Se a foto falhou, fica-se aqui, para a viagem não aparecer sem ela e sem explicação.
        if (cover.notice?.isError == true) rejections++ else save()
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = !untouched && !saved,
        onBackCompleted = ::leave,
    )

    FullHeightLayout(verticalArrangement = Arrangement.SpaceBetween) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ScreenHeader(
                exit = HeaderExit.Cancel,
                onExit = ::leave,
                title = stringResource(if (trip == null) Res.string.new_trip_title else Res.string.trip_edit),
                body = stringResource(if (trip == null) Res.string.new_trip_body else Res.string.edit_trip_body),
            )
            NewTripCover(cover, picker, Modifier.bringIntoViewRequester(coverInView))
            AppTextField(
                state = destination,
                label = stringResource(Res.string.new_trip_destination),
                modifier = Modifier.focusRequester(destinationFocus),
                error = stringResource(Res.string.new_trip_destination_empty)
                    .takeIf { TripIssue.DestinationEmpty in issues },
                keyboardOptions = NameKeyboard,
                onKeyboardAction = { focusManager.clearFocus() },
                inputTransformation = InputTransformation.maxLengthTrim(MAX_NAME_LENGTH),
                trailing = if (country == null) null else {
                    {
                        Icon(
                            painter = painterResource(Res.drawable.ic_check),
                            contentDescription = null,
                            modifier = Modifier.padding(end = 10.dp).size(24.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
            CitiesSection(
                cities = cities,
                adding = addingCity,
                city = city,
                onStartAdding = { addingCity = true },
                onAdd = {
                    if (city.text.isBlank()) {
                        addingCity = false
                    } else {
                        cities = cities.withCity(city.text.toString())
                    }
                    city.clearText()
                },
                onStopAdding = { addingCity = false },
                onRemove = { cities = cities - it },
            )
            DatesSection(
                start = start,
                end = end,
                today = today,
                wrong = TripIssue.DatesEmpty in issues,
                onOpen = { open(TripFormSheet.Dates) },
                modifier = Modifier.bringIntoViewRequester(datesInView),
            )
            CurrencyRow(
                code = chosenCurrency ?: suggestedCurrency,
                name = world?.currencyName(chosenCurrency ?: world.suggestedFor(country?.currency)),
                detail = stringResource(
                    when {
                        !followsDestination -> Res.string.currency_chosen
                        country?.currency != null -> Res.string.currency_from_destination
                        else -> Res.string.currency_from_phone
                    },
                ),
                onClick = { open(TripFormSheet.Currency) },
            )
        }
        AppButton(
            text = stringResource(
                when {
                    waitingForPhoto -> Res.string.photo_preparing
                    trip == null -> Res.string.new_trip_save
                    else -> Res.string.edit_trip_save
                },
            ),
            onClick = { save() },
            busy = waitingForPhoto,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        )
    }

    when (openSheet) {
        TripFormSheet.Dates -> DatesSheet(
            start = start,
            end = end,
            today = today,
            onChoose = { first, last ->
                start = first
                end = last
            },
            onDismiss = { openSheet = null },
        )

        TripFormSheet.Currency -> if (world != null && suggestedCurrency != null) {
            CurrencySheet(
                world = world,
                suggested = suggestedCurrency,
                suggestedDetail = Res.string.currency_option_destination.takeIf { country?.currency != null },
                current = chosenCurrency ?: suggestedCurrency,
                // Numa viagem nova, escolher a sugerida é voltar a seguir o destino.
                onChoose = { code -> chosenCurrency = code.takeIf { trip != null || it != suggestedCurrency } },
                onDismiss = { openSheet = null },
            )
        }

        TripFormSheet.Leave -> LeaveSheet(
            onLeave = onLeave,
            onStay = { openSheet = null },
            body = stringResource(if (trip == null) Res.string.leave_body else Res.string.edit_trip_leave),
        )

        TripFormSheet.DaysLeftOut -> {
            val result = trip?.let { draft.toTrip(it.id, it.currency) }
            val contents = result?.let(leftOut)
            if (contents != null) {
                DaysLeftOutSheet(
                    contents = contents,
                    postponed = isPostponed(trip, result),
                    onMove = {
                        openSheet = null
                        save(moveDays = true)
                    },
                    onChangeDates = { openSheet = TripFormSheet.Dates },
                    onDismiss = { openSheet = null },
                )
            }
        }

        null -> {}
    }
}

private val NameKeyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done)

private fun World.suggestedFor(countryCurrency: String?): String = countryCurrency ?: phoneCurrency

/** Os nomes dependem da língua da app, por isso leem-se outra vez quando ela muda. */
@Composable
internal fun rememberWorld(): World? {
    val language = LocalLocale.current
    return produceState<World?>(initialValue = null, language) {
        value = withContext(Dispatchers.Default) { loadWorld() }
    }.value
}

@Composable
private fun CitiesSection(
    cities: List<String>,
    adding: Boolean,
    city: TextFieldState,
    onStartAdding: () -> Unit,
    onAdd: () -> Unit,
    onStopAdding: () -> Unit,
    onRemove: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row {
            FieldLabel(stringResource(Res.string.new_trip_cities))
            Text(
                text = stringResource(Res.string.new_trip_optional),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
            )
        }
        if (cities.isNotEmpty() || !adding) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                cities.forEach { CityChip(it, onRemove = { onRemove(it) }) }
                if (!adding) AddCityButton(onStartAdding)
            }
        }
        if (adding) CityField(city, cities.size, onAdd, onStopAdding)
    }
}

@Composable
private fun CityChip(name: String, onRemove: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.new_trip_remove_city, name)
    Button(
        onClick = onRemove,
        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = label },
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
        contentPadding = PaddingValues(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f, fill = false).clearAndSetSemantics {},
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        Icon(
            painter = painterResource(Res.drawable.ic_close),
            contentDescription = null,
            modifier = Modifier.padding(start = 6.dp).size(18.dp),
        )
    }
}

@Composable
private fun AddCityButton(onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        shape = MaterialTheme.shapes.small,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Icon(painterResource(Res.drawable.ic_plus), stringResource(Res.string.new_trip_add_city), Modifier.size(22.dp))
    }
}

/** Depois de juntar uma cidade, o campo fica aberto para a seguinte. Vazio, fecha-se ao sair dele. */
@Composable
private fun CityField(city: TextFieldState, cityCount: Int, onAdd: () -> Unit, onStopAdding: () -> Unit) {
    val focus = remember { FocusRequester() }
    var wasFocused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (city.text.isEmpty()) focus.requestFocus() }
    // O sistema só garante que se vê a linha do texto. Ao abrir o teclado, ou quando uma cidade nova
    // empurra o campo para baixo, desliza-se até se ver o campo inteiro.
    val inView = remember { BringIntoViewRequester() }
    val keyboard = WindowInsets.ime
    val density = LocalDensity.current
    LaunchedEffect(cityCount) {
        snapshotFlow { keyboard.getBottom(density) }.collectLatest {
            withFrameNanos {}
            inView.bringIntoView()
        }
    }
    AppTextField(
        state = city,
        label = stringResource(Res.string.new_trip_city_name),
        modifier = Modifier.bringIntoViewRequester(inView).focusRequester(focus).onFocusChanged {
            if (wasFocused && !it.isFocused && city.text.isBlank()) onStopAdding()
            wasFocused = it.isFocused
        },
        labelVisible = false,
        placeholder = stringResource(Res.string.new_trip_city_name),
        keyboardOptions = NameKeyboard,
        onKeyboardAction = { onAdd() },
        inputTransformation = InputTransformation.maxLengthTrim(MAX_NAME_LENGTH),
        trailing = {
            FilledIconButton(
                onClick = onAdd,
                modifier = Modifier.size(48.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(painterResource(Res.drawable.ic_check), stringResource(Res.string.new_trip_add_city))
            }
        },
    )
}

@Composable
private fun DatesSection(
    start: LocalDate?,
    end: LocalDate?,
    today: LocalDate,
    wrong: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = stringResource(Res.string.new_trip_dates_empty)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            FieldLabel(stringResource(Res.string.new_trip_dates))
            if (start != null && end != null) {
                val days = tripDays(start, end)
                Text(
                    text = pluralStringResource(Res.plurals.trip_days, days, days),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                )
            }
        }
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val cell = Modifier.weight(1f).fillMaxHeight().semantics { if (wrong) error(message) }
            DateButton(stringResource(Res.string.new_trip_start), start, today, StartDateShape, wrong, onOpen, cell)
            DateButton(stringResource(Res.string.new_trip_end), end, today, EndDateShape, wrong, onOpen, cell)
        }
        // O leitor de ecrã já recebe o erro de cada botão.
        if (wrong) ErrorText(message, Modifier.clearAndSetSemantics {})
    }
}

@Composable
private fun DateButton(
    label: String,
    date: LocalDate?,
    today: LocalDate,
    shape: Shape,
    wrong: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier
            .semantics { role = Role.Button }
            .then(if (wrong) Modifier.border(2.dp, colors.error, shape) else Modifier),
        shape = shape,
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
    ) {
        Column(
            modifier = Modifier.heightIn(min = 68.dp).padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(label, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Text(
                text = if (date == null) stringResource(Res.string.new_trip_choose) else weekdayDate(date, today),
                color = if (date == null) colors.primary else colors.onSecondaryContainer,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

/** Enquanto os nomes das moedas se carregam, a linha fica com o espaço dela e sem texto. */
@Composable
private fun CurrencyRow(code: String?, name: String?, detail: String, onClick: () -> Unit) {
    val change = stringResource(Res.string.currency_change)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = code != null, onClickLabel = change, role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (code == null || name == null) return@Row
        CurrencyBadge(code)
        CurrencyText(name, detail, Modifier.weight(1f))
        Icon(painterResource(Res.drawable.ic_chevron), contentDescription = null, Modifier.size(24.dp))
    }
}

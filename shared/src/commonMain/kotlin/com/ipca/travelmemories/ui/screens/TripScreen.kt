/**
 * Ecrã de uma viagem: cabeçalho e separadores. Os dias estão no TripDays.kt, as fotos no TripPhotos.kt, as
 * despesas no TripExpenses.kt e os painéis no TripSheets.kt.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.diary_removed
import com.ipca.travelmemories.resources.action_back
import com.ipca.travelmemories.resources.ic_back
import com.ipca.travelmemories.resources.ic_calendar
import com.ipca.travelmemories.resources.ic_camera
import com.ipca.travelmemories.resources.ic_gallery
import com.ipca.travelmemories.resources.ic_more
import com.ipca.travelmemories.resources.ic_pencil
import com.ipca.travelmemories.resources.ic_receipt
import com.ipca.travelmemories.resources.expense_removed
import com.ipca.travelmemories.resources.expense_removed_body
import com.ipca.travelmemories.resources.photo_removed
import com.ipca.travelmemories.resources.photo_removed_body
import com.ipca.travelmemories.resources.trip_add_expense
import com.ipca.travelmemories.resources.trip_add_photo
import com.ipca.travelmemories.resources.trip_add_photos
import com.ipca.travelmemories.resources.trip_add_spent
import com.ipca.travelmemories.resources.trip_add_text
import com.ipca.travelmemories.resources.trip_add_to_day
import com.ipca.travelmemories.resources.trip_details
import com.ipca.travelmemories.resources.trip_more
import com.ipca.travelmemories.resources.trip_section_days
import com.ipca.travelmemories.resources.trip_section_expenses
import com.ipca.travelmemories.resources.trip_section_photos
import com.ipca.travelmemories.trips.Removed
import com.ipca.travelmemories.trips.RemovedExpense
import com.ipca.travelmemories.trips.RemovedPhoto
import com.ipca.travelmemories.trips.RemovedText
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.trips.TripFocus
import com.ipca.travelmemories.trips.moneyText
import com.ipca.travelmemories.trips.openingDay
import com.ipca.travelmemories.trips.tripContents
import com.ipca.travelmemories.ui.aboveSharedCover
import com.ipca.travelmemories.ui.components.FloatingCreateButton
import com.ipca.travelmemories.ui.components.RoundIconButton
import com.ipca.travelmemories.ui.components.ScreenTitle
import com.ipca.travelmemories.ui.components.TripCover
import com.ipca.travelmemories.ui.components.UndoBar
import com.ipca.travelmemories.ui.components.label
import com.ipca.travelmemories.ui.components.isLowWindow
import com.ipca.travelmemories.ui.dateRange
import com.ipca.travelmemories.ui.fullDate
import com.ipca.travelmemories.ui.joinedNames
import com.ipca.travelmemories.ui.rememberToday
import com.ipca.travelmemories.ui.sharedCover
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val PanelCorner = 40.dp

/** Quanto o painel sobe por cima da capa, para os cantos dele não mostrarem o fundo. */
private val PanelOverlap = 44.dp

/** Ao mudar de separador. */
private const val TAB_MILLIS = 200

/** A partir daqui, um desenho ao lado do texto já não cabe num terço do ecrã. */
private const val SIDE_ICON_MAX_FONT_SCALE = 1.2f

private enum class TripSection(val label: StringResource, val icon: DrawableResource) {
    Days(Res.string.trip_section_days, Res.drawable.ic_calendar),
    Photos(Res.string.trip_section_photos, Res.drawable.ic_gallery),
    Expenses(Res.string.trip_section_expenses, Res.drawable.ic_receipt),
}

private enum class TripSheet { Menu, Delete }

/** O que se pode juntar a um dia, e para onde se vai a partir dele. */
class TripActions(
    val onBack: () -> Unit,
    val onEdit: () -> Unit,
    val onDelete: () -> Unit,
    val onAddPhotos: (LocalDate) -> Unit,
    val onWriteDiary: (LocalDate) -> Unit,
    val onAddExpense: (LocalDate) -> Unit,
    /** Recebe o nome do ficheiro da foto. */
    val onOpenPhoto: (String) -> Unit,
    /** Recebe o "id" da despesa. */
    val onOpenExpense: (String) -> Unit,
)

@Composable
fun TripScreen(
    trip: Trip,
    /** Só os dias que têm alguma coisa. */
    days: List<TripDay>,
    actions: TripActions,
    today: LocalDate = rememberToday(),
    /** O dia que acabou de receber fotos, a última foto vista, a despesa ou o texto que se guardou. */
    focus: TripFocus? = null,
    onFocusShown: () -> Unit = {},
    /** O que se acabou de remover, enquanto dá para anular. */
    removed: Removed? = null,
    onUndoRemove: () -> Unit = {},
) {
    var section by rememberSaveable { mutableStateOf(TripSection.Days) }
    var selectedEpochDay by rememberSaveable { mutableStateOf(openingDay(trip, today).toEpochDays()) }
    // O dia novo conta logo no primeiro instante, para a foto que se fecha encontrar o lugar dela.
    val selected = (focus?.date ?: LocalDate.fromEpochDays(selectedEpochDay)).coerceIn(trip.start, trip.end)
    LaunchedEffect(focus) {
        if (focus == null) return@LaunchedEffect
        selectedEpochDay = focus.date.toEpochDays()
        onFocusShown()
    }
    // Um texto acabado de guardar ou que voltou, até estar à vista.
    var textToShow by remember { mutableStateOf(focus?.isText == true) }
    if (focus?.isText == true) textToShow = true
    var openSheet by rememberSaveable { mutableStateOf<TripSheet?>(null) }
    val daysScroll = rememberScrollState()
    val photosList = rememberLazyListState()
    val expensesList = rememberLazyListState()
    // Guarda-se para a lista das fotos ter logo a altura certa e não mudar de sítio ao voltar a ela.
    var barHeight by rememberSaveable { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val coverHeight = if (isLowWindow()) 140.dp else 250.dp

    val tabs: @Composable (Modifier) -> Unit = { SectionTabs(section, onSelect = { section = it }, it) }
    val smallHeader: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            SmallHeading(trip.destination, actions.onBack, onMore = { openSheet = TripSheet.Menu })
            tabs(Modifier)
        }
    }
    val bottomSpace = with(LocalDensity.current) { barHeight.toDp() }

    Box(Modifier.fillMaxSize()) {
        // Troca o ecrã todo, porque só os dias têm a capa.
        Crossfade(section, animationSpec = tween(TAB_MILLIS)) { shown ->
            when (shown) {
                TripSection.Days -> Column(Modifier.fillMaxSize().verticalScroll(daysScroll)) {
                    Box {
                        TripCover(
                            shape = RectangleShape,
                            height = coverHeight,
                            modifier = Modifier.sharedCover(trip.id, RectangleShape),
                            photo = trip.cover,
                        ) {}
                        CoverButtons(actions.onBack, onMore = { openSheet = TripSheet.Menu })
                        Column(
                            modifier = Modifier
                                .padding(top = coverHeight - PanelOverlap)
                                .aboveSharedCover()
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.background,
                                    shape = RoundedCornerShape(topStart = PanelCorner, topEnd = PanelCorner),
                                )
                                .padding(top = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            TripHeading(trip, today, Modifier.sideMargins().padding(horizontal = 6.dp))
                            tabs(Modifier.sideMargins())
                            DaysRow(trip, selected, today, onSelect = { selectedEpochDay = it.toEpochDays() })
                            DayContent(
                                trip = trip,
                                day = days.firstOrNull { it.date == selected } ?: TripDay(selected),
                                today = today,
                                onOpenPhoto = actions.onOpenPhoto,
                                onEditText = { actions.onWriteDiary(selected) },
                                showText = textToShow,
                                onTextShown = { textToShow = false },
                                bottomSpace = bottomSpace,
                                onOpenExpenses = { section = TripSection.Expenses },
                                modifier = Modifier.sideMargins(),
                            )
                            // O fim do dia sobe acima da barra, que cresce com a letra.
                            Spacer(Modifier.padding(top = bottomSpace))
                        }
                    }
                }

                TripSection.Photos -> TripPhotosPage(
                    days = days,
                    today = today,
                    list = photosList,
                    focus = focus,
                    bottomSpace = bottomSpace,
                    onOpenPhoto = actions.onOpenPhoto,
                    header = smallHeader,
                )

                TripSection.Expenses -> TripExpensesPage(
                    trip = trip,
                    days = days,
                    today = today,
                    list = expensesList,
                    focus = focus?.expenseId,
                    bottomSpace = bottomSpace,
                    onOpenExpense = actions.onOpenExpense,
                    header = smallHeader,
                )
            }
        }
        StatusBarVeil()
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { barHeight = it.height }
                .aboveSharedCover()
                .sideMargins()
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (section) {
                TripSection.Days -> Unit
                TripSection.Photos -> FloatingCreateButton(
                    text = stringResource(Res.string.trip_add_photos),
                    onClick = { actions.onAddPhotos(selected) },
                    modifier = Modifier.align(Alignment.End),
                )

                TripSection.Expenses -> FloatingCreateButton(
                    text = stringResource(Res.string.trip_add_expense),
                    onClick = { actions.onAddExpense(selected) },
                    modifier = Modifier.align(Alignment.End),
                )
            }
            // Enquanto desce, a barra continua a dizer o que se removeu.
            var lastRemoved by remember { mutableStateOf(removed) }
            if (removed != null) lastRemoved = removed
            val (removedTitle, removedBody) = removedText(lastRemoved)
            UndoBar(
                visible = removed != null,
                title = removedTitle,
                body = removedBody,
                onUndo = onUndoRemove,
                // O botão coral fica por cima e a barra dos dias por baixo.
                modifier = if (section == TripSection.Days) Modifier.padding(bottom = 12.dp) else Modifier.padding(top = 12.dp),
            )
            if (section == TripSection.Days) AddBar(selected, actions, Modifier)
        }
    }

    when (openSheet) {
        TripSheet.Menu -> TripMenuSheet(
            destination = trip.destination,
            onEdit = {
                openSheet = null
                actions.onEdit()
            },
            onDelete = { openSheet = TripSheet.Delete },
            onDismiss = { openSheet = null },
        )

        TripSheet.Delete -> DeleteTripSheet(
            destination = trip.destination,
            contents = tripContents(trip, days),
            onDelete = {
                openSheet = null
                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                actions.onDelete()
            },
            onDismiss = { openSheet = null },
        )

        null -> Unit
    }
}

@Composable
private fun removedText(removed: Removed?): Pair<String, String> = when (removed) {
    is RemovedExpense -> {
        val expense = removed.expense
        val name = expense.description.ifBlank { stringResource(expense.category.label) }
        stringResource(Res.string.expense_removed) to
            stringResource(Res.string.expense_removed_body, name, moneyText(expense.amount))
    }

    is RemovedText -> stringResource(Res.string.diary_removed) to fullDate(removed.date)
    is RemovedPhoto, null -> stringResource(Res.string.photo_removed) to stringResource(Res.string.photo_removed_body)
}

/** Margens dos lados, afastadas também do recorte da câmara com o telemóvel deitado. */
@Composable
internal fun Modifier.sideMargins(): Modifier =
    windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)).padding(horizontal = 16.dp)

@Composable
private fun CoverButtons(onBack: () -> Unit, onMore: () -> Unit) {
    val background = MaterialTheme.colorScheme.background
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .aboveSharedCover()
            .padding(WindowInsets.statusBars.asPaddingValues())
            .sideMargins()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        RoundIconButton(Res.drawable.ic_back, Res.string.action_back, onBack, background)
        RoundIconButton(Res.drawable.ic_more, Res.string.trip_more, onMore, background)
    }
}

/** As horas e a bateria têm de se ler por cima de qualquer foto, e do texto quando se desliza. */
@Composable
internal fun StatusBarVeil() {
    val background = MaterialTheme.colorScheme.background
    Spacer(
        Modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(Brush.verticalGradient(0f to background.copy(alpha = 0.9f), 1f to background.copy(alpha = 0.6f))),
    )
}

@Composable
private fun TripHeading(trip: Trip, today: LocalDate, modifier: Modifier) {
    // Com espaços que não quebram: "30" e "dez" ficam sempre na mesma linha.
    val dates = dateRange(trip.start, trip.end, today).replace(' ', '\u00A0')
    val cities = joinedNames(trip.cities)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ScreenTitle(trip.destination)
        Text(
            text = if (cities.isEmpty()) dates else stringResource(Res.string.trip_details, cities, dates),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Sem a capa, nos separadores que mostram a viagem toda. */
@Composable
private fun SmallHeading(destination: String, onBack: () -> Unit, onMore: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundIconButton(Res.drawable.ic_back, Res.string.action_back, onBack)
        Text(
            text = destination,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        RoundIconButton(Res.drawable.ic_more, Res.string.trip_more, onMore)
    }
}

@Composable
private fun SectionTabs(selected: TripSection, onSelect: (TripSection) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val withIcons = LocalDensity.current.fontScale <= SIDE_ICON_MAX_FONT_SCALE
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TripSection.entries.forEach { section ->
            val isSelected = section == selected
            val spec = tween<Color>(TAB_MILLIS)
            val container by animateColorAsState(if (isSelected) colors.primary else colors.secondaryContainer, spec)
            val content by animateColorAsState(if (isSelected) colors.onPrimary else colors.onSecondaryContainer, spec)
            val inner by animateDpAsState(if (isSelected) 24.dp else 10.dp, tween(TAB_MILLIS))
            // Os cantos das pontas são sempre redondos.
            val start = if (section == TripSection.entries.first()) 24.dp else inner
            val end = if (section == TripSection.entries.last()) 24.dp else inner
            Surface(
                selected = isSelected,
                onClick = { onSelect(section) },
                // "Despesas" é a palavra mais comprida.
                modifier = Modifier
                    .weight(if (section == TripSection.Expenses) 1.15f else 1f)
                    .semantics { role = Role.Tab },
                shape = RoundedCornerShape(topStart = start, topEnd = end, bottomEnd = end, bottomStart = start),
                color = container,
                contentColor = content,
            ) {
                Row(
                    modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (withIcons) Icon(painterResource(section.icon), contentDescription = null, Modifier.size(20.dp))
                    OneLineLabel(section.label)
                }
            }
        }
    }
}

/** Com a letra do sistema muito grande, encolhe para a palavra não se partir. */
@Composable
internal fun OneLineLabel(label: StringResource) {
    val style = MaterialTheme.typography.labelMedium
    Text(
        text = stringResource(label),
        autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = style.fontSize),
        maxLines = 1,
        style = style,
    )
}

/** Juntar uma foto, um texto ou uma despesa ao dia escolhido. */
@Composable
private fun AddBar(date: LocalDate, actions: TripActions, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.trip_add_to_day)
    Surface(
        modifier = modifier.widthIn(max = 480.dp).fillMaxWidth().semantics { contentDescription = label },
        shape = RoundedCornerShape(32.dp),
        color = colors.surfaceContainerLowest,
        contentColor = colors.onSurface,
        shadowElevation = 8.dp,
    ) {
        Row(Modifier.padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AddButton(Res.string.trip_add_photo, Res.drawable.ic_camera, Modifier.weight(1.1f), main = true) {
                actions.onAddPhotos(date)
            }
            AddButton(Res.string.trip_add_text, Res.drawable.ic_pencil, Modifier.weight(1f)) {
                actions.onWriteDiary(date)
            }
            AddButton(Res.string.trip_add_spent, Res.drawable.ic_receipt, Modifier.weight(1f)) {
                actions.onAddExpense(date)
            }
        }
    }
}

@Composable
private fun AddButton(
    label: StringResource,
    icon: DrawableResource,
    modifier: Modifier,
    main: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        shape = RoundedCornerShape(if (main) 20.dp else 26.dp),
        color = if (main) colors.tertiary else Color.Transparent,
        contentColor = if (main) colors.onTertiary else colors.onSurface,
    ) {
        val drawing: @Composable () -> Unit = {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(22.dp))
        }
        if (LocalDensity.current.fontScale <= SIDE_ICON_MAX_FONT_SCALE) {
            Row(
                modifier = Modifier.heightIn(min = 52.dp).padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                drawing()
                OneLineLabel(label)
            }
        } else {
            Column(
                modifier = Modifier.heightIn(min = 52.dp).padding(PaddingValues(horizontal = 6.dp, vertical = 8.dp)),
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                drawing()
                OneLineLabel(label)
            }
        }
    }
}

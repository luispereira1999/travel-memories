/**
 * O dia a dia de uma viagem: a linha dos dias e o que há no dia escolhido.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_receipt
import com.ipca.travelmemories.resources.photo_more
import com.ipca.travelmemories.resources.trip_day_empty
import com.ipca.travelmemories.resources.trip_day_empty_body
import com.ipca.travelmemories.resources.trip_day_empty_today
import com.ipca.travelmemories.resources.trip_day_in
import com.ipca.travelmemories.resources.trip_day_number
import com.ipca.travelmemories.resources.trip_details
import com.ipca.travelmemories.resources.trip_edit_text
import com.ipca.travelmemories.resources.trip_open_photo
import com.ipca.travelmemories.resources.trip_spent
import com.ipca.travelmemories.resources.trip_today
import com.ipca.travelmemories.resources.trip_today_in
import com.ipca.travelmemories.trips.Money
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.trips.cityOfDay
import com.ipca.travelmemories.trips.moneyText
import com.ipca.travelmemories.trips.openingDay
import com.ipca.travelmemories.trips.totals
import com.ipca.travelmemories.trips.tripDays
import com.ipca.travelmemories.ui.components.EmptyDayArt
import com.ipca.travelmemories.ui.components.MOSAIC_MAX
import com.ipca.travelmemories.ui.components.PhotoMosaic
import com.ipca.travelmemories.ui.components.PhotoTile
import com.ipca.travelmemories.ui.fullDate
import com.ipca.travelmemories.ui.sharedPhoto
import com.ipca.travelmemories.ui.theme.LocalAppStateColors
import com.ipca.travelmemories.ui.theme.PhotoVeil
import com.ipca.travelmemories.ui.theme.VEIL_AT_TEXT
import com.ipca.travelmemories.ui.weekdayLetter
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Os números dos dias crescem com a letra só até aqui, para caberem vários no ecrã. */
private const val DAY_MAX_SCALE = 1.5f

/** Quantos dias anteriores se veem ao abrir. */
private const val DAYS_BEFORE = 3

/** O texto novo a aparecer. */
private const val TEXT_MILLIS = 250

/** Quanto de um texto novo tem de ficar à vista. */
private val TextShown = 160.dp

private val DayGap = 5.dp
private val PhotosHeight = 190.dp
private val EmptyShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 12.dp)

/** Os dias ligados por uma linha: a cheio até hoje, a pontos no que falta. */
@Composable
internal fun DaysRow(
    trip: Trip,
    /** Nulo enquanto não se escolhe nenhum. */
    selected: LocalDate?,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit,
) {
    val index = tripDays(trip.start, selected ?: openingDay(trip, today)) - 1
    val state = rememberLazyListState(initialFirstVisibleItemIndex = (index - DAYS_BEFORE).coerceAtLeast(0))
    // O dia escolhido fica sempre inteiro à vista, também quando a letra cresce ou o telemóvel roda.
    LaunchedEffect(index, LocalDensity.current) {
        val layout = snapshotFlow { state.layoutInfo }.first { it.visibleItemsInfo.isNotEmpty() }
        val item = layout.visibleItemsInfo.firstOrNull { it.index == index }
        val isWhole = item != null && item.offset >= layout.viewportStartOffset &&
            item.offset + item.size <= layout.viewportEndOffset
        if (!isWhole) state.animateScrollToItem((index - DAYS_BEFORE).coerceAtLeast(0))
    }
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()
    val direction = LocalLayoutDirection.current
    LazyRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        state = state,
        contentPadding = PaddingValues(
            start = insets.calculateStartPadding(direction) + 16.dp,
            end = insets.calculateEndPadding(direction) + 16.dp,
        ),
    ) {
        items(trip.days) { index ->
            val date = trip.start.plus(index, DateTimeUnit.DAY)
            DayButton(
                date = date,
                today = today,
                selected = date == selected,
                isFirst = index == 0,
                isLast = index == trip.days - 1,
                onClick = { onSelect(date) },
            )
        }
    }
}

@Composable
private fun DayButton(
    date: LocalDate,
    today: LocalDate,
    selected: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scale = LocalDensity.current.fontScale.coerceIn(1f, DAY_MAX_SCALE)
    val fullDate = fullDate(date)
    val label = if (date == today) stringResource(Res.string.trip_details, stringResource(Res.string.trip_today), fullDate) else fullDate
    Column(
        modifier = Modifier
            .width(50.dp * scale + DayGap)
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = weekdayLetter(date),
            modifier = Modifier.clearAndSetSemantics {},
            color = if (selected) colors.onBackground else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
                .height(50.dp * scale)
                .dayLine(
                    before = if (isFirst) null else date <= today,
                    after = if (isLast) null else date < today,
                    done = colors.primary,
                    ahead = colors.onSurfaceVariant,
                ),
            contentAlignment = Alignment.Center,
        ) {
            DayNumber(date, today, selected, scale)
        }
    }
}

/** As duas metades da linha de um dia. Verdadeiro é caminho feito, falso é por fazer e nulo é nada. */
private fun Modifier.dayLine(before: Boolean?, after: Boolean?, done: Color, ahead: Color) = drawBehind {
    fun half(isDone: Boolean?, from: Float, to: Float) {
        if (isDone == null) return
        // Cada metade leva um número certo de pontos, para não se notar onde um dia acaba e o outro começa.
        val step = (to - from) / 4
        val dot = 1.dp.toPx()
        drawLine(
            color = if (isDone) done else ahead,
            start = Offset(from, center.y),
            end = Offset(to, center.y),
            strokeWidth = 3.dp.toPx(),
            cap = if (isDone) StrokeCap.Butt else StrokeCap.Round,
            pathEffect = if (isDone) null else PathEffect.dashPathEffect(floatArrayOf(dot, step - dot), -step / 2),
        )
    }
    half(before, 0f, center.x)
    half(after, center.x, size.width)
}

/** O escolhido é uma bolacha. O coral fica só para hoje, mesmo quando se está a ver outro dia. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DayNumber(date: LocalDate, today: LocalDate, selected: Boolean, scale: Float) {
    val colors = MaterialTheme.colorScheme
    val isToday = date == today
    val (container, content) = when {
        selected && isToday -> colors.tertiary to colors.onTertiary
        selected -> colors.primary to colors.onPrimary
        isToday -> colors.tertiaryContainer to colors.onTertiaryContainer
        date < today -> colors.primaryContainer to colors.onPrimaryContainer
        else -> colors.background to colors.onSurfaceVariant
    }
    val shape = if (selected) MaterialShapes.Cookie12Sided.toShape() else CircleShape
    val edge = when {
        selected -> Modifier
        isToday -> Modifier.border(2.dp, colors.tertiary, CircleShape)
        date > today -> Modifier.dashedCircle(colors.outline)
        else -> Modifier
    }
    Box(
        modifier = Modifier
            .size((if (selected) 50.dp else 40.dp) * scale)
            .background(container, shape)
            .then(edge),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = date.day.toString(),
            modifier = Modifier.clearAndSetSemantics {},
            color = content,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = with(LocalDensity.current) { ((if (selected) 20.dp else 16.dp) * scale).toSp() },
            ),
            maxLines = 1,
        )
    }
}

private fun Modifier.dashedCircle(color: Color) = drawBehind {
    val stroke = 2.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(size.width / 2),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))),
    )
}

/** O dia escolhido. Cada parte só aparece se existir, e sem nenhuma fica o convite para juntar. */
@Composable
internal fun DayContent(
    trip: Trip,
    day: TripDay,
    today: LocalDate,
    onOpenPhoto: (String) -> Unit,
    onEditText: () -> Unit,
    onOpenExpenses: () -> Unit,
    /** O texto acabou de se guardar ou de voltar: aparece aos poucos e fica à vista. */
    showText: Boolean,
    onTextShown: () -> Unit,
    /** O que a barra de baixo tapa. */
    bottomSpace: Dp,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Se o título e o total não couberem lado a lado, o total passa para baixo.
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            DayHeading(trip, day.date, today)
            if (day.expenses.isNotEmpty()) SpentButton(totals(day.expenses, trip.currency), onOpenExpenses)
        }
        if (day.isEmpty) {
            EmptyCard(
                title = if (day.date == today) Res.string.trip_day_empty_today else Res.string.trip_day_empty,
                body = Res.string.trip_day_empty_body,
            )
        }
        if (day.photos.isNotEmpty()) DayPhotos(day.photos, onOpenPhoto)
        // Mudar de dia troca o texto logo. Só aparece aos poucos o que é novo.
        key(day.date) { if (day.text.isNotBlank()) DayText(day.text, onEditText, showText, onTextShown, bottomSpace) }
    }
}

@Composable
private fun DayText(text: String, onEdit: () -> Unit, isNew: Boolean, onShown: () -> Unit, bottomSpace: Dp) {
    val inView = remember { BringIntoViewRequester() }
    val visible = remember { MutableTransitionState(!isNew) }
    visible.targetState = true
    val density = LocalDensity.current
    var size by remember { mutableStateOf(IntSize.Zero) }
    LaunchedEffect(isNew) {
        if (!isNew) return@LaunchedEffect
        snapshotFlow { visible.isIdle && size.height > 0 }.first { it }
        // Basta o princípio de um texto comprido, acima da barra de baixo.
        val height = with(density) { minOf(size.height.toFloat(), TextShown.toPx()) + bottomSpace.toPx() }
        inView.bringIntoView(Rect(0f, 0f, size.width.toFloat(), height))
        onShown()
    }
    AnimatedVisibility(
        visibleState = visible,
        modifier = Modifier.bringIntoViewRequester(inView).onSizeChanged { size = it },
        enter = fadeIn(tween(TEXT_MILLIS)) + expandVertically(tween(TEXT_MILLIS), expandFrom = Alignment.Top),
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    onClickLabel = stringResource(Res.string.trip_edit_text),
                    role = Role.Button,
                    onClick = onEdit,
                )
                .heightIn(min = 48.dp)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun DayHeading(trip: Trip, date: LocalDate, today: LocalDate) {
    val city = cityOfDay(trip)
    val number = tripDays(trip.start, date)
    val fullDate = fullDate(date)
    val isToday = date == today
    Column {
        Text(
            text = when {
                !isToday -> fullDate
                city == null -> stringResource(Res.string.trip_today)
                else -> stringResource(Res.string.trip_today_in, city)
            },
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = when {
                isToday -> stringResource(Res.string.trip_day_in, fullDate, number)
                city != null -> stringResource(Res.string.trip_day_in, city, number)
                else -> stringResource(Res.string.trip_day_number, number)
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** O que se gastou no dia, uma linha por moeda. Abre as despesas. */
@Composable
private fun SpentButton(totals: List<Money>, onClick: () -> Unit) {
    val states = LocalAppStateColors.current
    val amounts = totals.map(::moneyText)
    val label = stringResource(Res.string.trip_spent, amounts.joinToString())
    Surface(
        onClick = onClick,
        modifier = Modifier.clearAndSetSemantics { contentDescription = label },
        shape = RoundedCornerShape(16.dp),
        color = states.offlineContainer,
        contentColor = states.onOfflineContainer,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(Res.drawable.ic_receipt), contentDescription = null, Modifier.size(20.dp))
            Column {
                amounts.forEach {
                    Text(it, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

/** O convite de quando ainda não há nada, num dia ou nas fotos da viagem. */
@Composable
internal fun EmptyCard(title: StringResource, body: StringResource) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 272.dp)
            .clip(EmptyShape)
            .background(colors.secondaryContainer),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        EmptyDayArt(colors.primary, Modifier.fillMaxWidth())
        Column(
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(body),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** As três primeiras. A terceira diz quantas faltam. */
@Composable
private fun DayPhotos(photos: List<Photo>, onOpen: (String) -> Unit) {
    PhotoMosaic(photos.size.coerceAtMost(MOSAIC_MAX), PhotosHeight) { index, shape, modifier ->
        val hidden = if (index == MOSAIC_MAX - 1) photos.size - MOSAIC_MAX else 0
        PhotoTile(
            photo = photos[index],
            label = stringResource(Res.string.trip_open_photo, index + 1, photos.size),
            shape = shape,
            modifier = modifier.sharedPhoto(photos[index].fileName, shape),
            onClick = { onOpen(photos[index].fileName) },
        ) {
            if (hidden > 0) HiddenPhotos(hidden)
        }
    }
}

@Composable
private fun HiddenPhotos(count: Int) {
    Box(
        modifier = Modifier.fillMaxSize().background(PhotoVeil.copy(alpha = VEIL_AT_TEXT)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.photo_more, count),
            modifier = Modifier.clearAndSetSemantics {},
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

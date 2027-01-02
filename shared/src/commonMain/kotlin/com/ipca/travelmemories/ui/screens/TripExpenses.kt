/**
 * O separador "Despesas" de uma viagem: o total, os grupos e a lista por dias, ou o convite quando não há nenhuma.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.expense_edit
import com.ipca.travelmemories.resources.expenses_after
import com.ipca.travelmemories.resources.expenses_also
import com.ipca.travelmemories.resources.expenses_average
import com.ipca.travelmemories.resources.expenses_before
import com.ipca.travelmemories.resources.expenses_none
import com.ipca.travelmemories.resources.expenses_none_body
import com.ipca.travelmemories.resources.expenses_so_far
import com.ipca.travelmemories.trips.Expense
import com.ipca.travelmemories.trips.ExpenseGroup
import com.ipca.travelmemories.trips.ExpensesSummary
import com.ipca.travelmemories.trips.GroupTotal
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.trips.expensesByDay
import com.ipca.travelmemories.trips.expensesSummary
import com.ipca.travelmemories.trips.moneyText
import com.ipca.travelmemories.ui.animationsEnabled
import com.ipca.travelmemories.trips.totals
import com.ipca.travelmemories.ui.components.ExpenseIcon
import com.ipca.travelmemories.ui.components.label
import com.ipca.travelmemories.ui.components.of
import com.ipca.travelmemories.ui.joinedNames
import com.ipca.travelmemories.ui.theme.LocalExpenseColors
import kotlinx.datetime.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource

/** A barra ajusta-se quando um valor muda. */
private const val BAR_MILLIS = 300

/** Ao voltar de uma despesa, a barra espera que o ecrã apareça para se ver o que mudou. */
private const val RETURN_MILLIS = 220L

/** Uma despesa nova aparece no sítio dela. */
private const val NEW_MILLIS = 250
private const val NEW_SCALE = 0.92f
private val BarHeight = 32.dp
private val BarGap = 4.dp

/** Uma despesa pequena numa viagem cara tem de se ver na barra. */
private val BarPartMin = 6.dp

private val LegendGap = 26.dp
private val LegendMark = 12.dp
private val LegendSpace = 8.dp

/** A partir daqui, o valor de uma despesa passa para baixo do nome, para não lhe tirar o espaço. */
private const val SIDE_AMOUNT_MAX_FONT_SCALE = 1.4f

@Composable
internal fun TripExpensesPage(
    trip: Trip,
    days: List<TripDay>,
    today: LocalDate,
    list: LazyListState,
    /** A despesa que tem de ficar à vista: a que se guardou ou a que voltou com o "Anular". */
    focus: String?,
    /** O espaço que o botão tapa em baixo. */
    bottomSpace: Dp,
    onOpenExpense: (String) -> Unit,
    header: @Composable () -> Unit,
) {
    val summary = remember(trip, days, today) { expensesSummary(trip, days, today) }
    val spentDays = remember(days) { expensesByDay(days) }
    val bar = rememberBar(summary)
    val animated = animationsEnabled()

    // O que se via antes de abrir outro ecrã, para saber qual é a despesa nova ao voltar.
    val ids = spentDays.flatMap { day -> day.expenses.map { it.id } }
    var savedIds by rememberSaveable(stateSaver = IdsSaver) { mutableStateOf(ids) }
    val idsBefore = remember { savedIds }
    SideEffect { savedIds = ids }
    val newId = remember { focus?.takeIf { it !in idsBefore && animated } }
    val newShown = remember { Animatable(if (newId == null) 1f else 0f) }

    // O pedido sai logo de "focus", e ao anular chega um instante antes de a despesa estar na lista.
    var awaited by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(focus) { if (focus != null) awaited = focus }
    LaunchedEffect(awaited, ids) {
        val place = placeOf(spentDays, awaited ?: return@LaunchedEffect) ?: return@LaunchedEffect
        val layout = snapshotFlow { list.layoutInfo }.first { it.visibleItemsInfo.isNotEmpty() }
        val isWhole = layout.visibleItemsInfo.any {
            it.index == place && it.offset >= 0 && it.offset + it.size <= layout.viewportEndOffset - layout.afterContentPadding
        }
        // Mais um lugar acima, para se ver também o título do dia ou a despesa anterior.
        if (!isWhole) list.animateScrollToItem(place - 1)
        awaited = null
    }
    LaunchedEffect(newId) { if (newId != null) newShown.animateTo(1f, tween(NEW_MILLIS)) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().sideMargins(),
        state = list,
        contentPadding = PaddingValues(
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
            bottom = bottomSpace + 16.dp,
        ),
    ) {
        item(key = "topo") { header() }
        if (summary == null) {
            item(key = "vazio") {
                Box(Modifier.animateItem().padding(top = 18.dp)) {
                    EmptyCard(Res.string.expenses_none, Res.string.expenses_none_body)
                }
            }
        } else {
            item(key = "total") {
                Column(
                    modifier = Modifier.animateItem().padding(start = 4.dp, end = 4.dp, top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Total(trip, summary, today)
                    GroupsBar(bar)
                    GroupsLegend(summary.groups)
                }
            }
        }
        spentDays.forEach { day ->
            item(key = "dia ${day.date}", contentType = "dia") {
                Box(Modifier.animateItem().padding(top = 18.dp, bottom = 4.dp)) {
                    DayTitle(
                        day = day.date,
                        detail = totals(day.expenses, trip.currency).joinToString(" · ", transform = ::moneyText),
                        today = today,
                        arrangement = Arrangement.SpaceBetween,
                        detailStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
            items(day.expenses, key = { "despesa ${it.id}" }, contentType = { "despesa" }) { expense ->
                ExpenseRow(
                    expense = expense,
                    onClick = { onOpenExpense(expense.id) },
                    modifier = Modifier.animateItem().graphicsLayer {
                        if (expense.id != newId) return@graphicsLayer
                        alpha = newShown.value
                        scaleX = NEW_SCALE + (1 - NEW_SCALE) * newShown.value
                        scaleY = scaleX
                    },
                )
            }
        }
    }
}

@Composable
private fun Total(trip: Trip, summary: ExpensesSummary, today: LocalDate) {
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    val style = MaterialTheme.typography.displayLarge.copy(fontSize = 58.sp, letterSpacing = (-0.03).em)
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Text(
            text = stringResource(
                when {
                    today < trip.start -> Res.string.expenses_before
                    today > trip.end -> Res.string.expenses_after
                    else -> Res.string.expenses_so_far
                },
            ),
            color = quiet,
            style = MaterialTheme.typography.bodyMedium,
        )
        // Um valor comprido ou a letra grande encolhem-no, para não se partir em duas linhas.
        Text(
            text = moneyText(summary.total),
            autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = style.fontSize),
            maxLines = 1,
            style = style,
        )
        if (summary.others.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.expenses_also, joinedNames(summary.others.map(::moneyText))),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (summary.average != null) {
            Text(
                text = stringResource(Res.string.expenses_average, moneyText(summary.average)),
                color = quiet,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** O lugar de uma despesa na lista, a contar com o cabeçalho, o total e os títulos dos dias. */
internal fun placeOf(days: List<TripDay>, expenseId: String): Int? {
    var place = 2
    days.forEach { day ->
        val index = day.expenses.indexOfFirst { it.id == expenseId }
        if (index >= 0) return place + 1 + index
        place += 1 + day.expenses.size
    }
    return null
}

private val IdsSaver = listSaver<List<String>, String>(save = { it }, restore = { it })
private val SharesSaver = listSaver<List<Float>, Float>(save = { it }, restore = { it })

/** Uma parte da barra. A presença leva consigo o espaço e a largura mínima, para não aparecer aos saltos. */
private class BarPart(val group: ExpenseGroup, val share: State<Float>, val presence: State<Float>)

/**
 * Quanto pesa cada grupo, na moeda do total: somar moedas diferentes não dizia nada. Ao voltar de outro ecrã
 * parte do que se via antes, e ao abrir o separador aparece já no sítio.
 */
@Composable
private fun rememberBar(summary: ExpensesSummary?): List<BarPart> {
    val shares = remember(summary) {
        ExpenseGroup.entries.map { group ->
            val units = summary?.groups?.firstOrNull { it.group == group }?.amounts
                ?.firstOrNull { it.currency == summary.total.currency }?.units ?: 0
            if (summary != null && units > 0) units.toFloat() / summary.total.units else 0f
        }
    }
    var saved by rememberSaveable(stateSaver = SharesSaver) { mutableStateOf(shares) }
    var shown by remember { mutableStateOf(saved) }
    val animated = animationsEnabled()
    var isReturning by remember { mutableStateOf(saved != shares) }
    LaunchedEffect(shares) {
        saved = shares
        if (isReturning && animated) delay(RETURN_MILLIS)
        isReturning = false
        shown = shares
    }
    val spec = tween<Float>(BAR_MILLIS)
    return ExpenseGroup.entries.mapIndexed { index, group ->
        key(group) {
            BarPart(
                group = group,
                share = animateFloatAsState(shown[index], spec),
                presence = animateFloatAsState(if (shown[index] > 0f) 1f else 0f, spec),
            )
        }
    }
}

/** O TalkBack não a lê, porque a legenda diz o mesmo. */
@Composable
private fun GroupsBar(parts: List<BarPart>) {
    val colors = LocalExpenseColors.current
    Canvas(Modifier.fillMaxWidth().height(BarHeight)) {
        val shown = parts.filter { it.presence.value > 0f }
        val gaps = shown.drop(1).map { BarGap.toPx() * it.presence.value }
        val widths = barWidths(
            shares = shown.map { it.share.value },
            minimums = shown.map { BarPartMin.toPx() * it.presence.value },
            available = size.width - gaps.sum(),
        )
        var left = 0f
        shown.forEachIndexed { index, bar ->
            val start = CornerRadius((if (index == 0) 16.dp else 5.dp).toPx())
            val end = CornerRadius((if (index == shown.lastIndex) 16.dp else 5.dp).toPx())
            val part = Rect(left, 0f, left + widths[index], size.height)
            drawPath(Path().apply { addRoundRect(RoundRect(part, start, end, end, start)) }, colors.of(bar.group))
            left = part.right + (gaps.getOrNull(index) ?: 0f)
        }
    }
}

/** Divide a largura pelas partes. As que ficavam abaixo do mínimo ficam com ele, e as outras repartem o resto. */
internal fun barWidths(shares: List<Float>, minimums: List<Float>, available: Float): List<Float> {
    val small = mutableSetOf<Int>()
    while (true) {
        val room = available - small.sumOf { minimums[it].toDouble() }.toFloat()
        val rest = shares.filterIndexed { index, _ -> index !in small }.sum()
        val widths = shares.mapIndexed { index, share ->
            if (index in small || rest <= 0f) minimums[index] else room * share / rest
        }
        if (!small.addAll(widths.indices.filter { widths[it] < minimums[it] })) return widths
    }
}

/** O nome e o valor de cada grupo, em duas colunas ou, se algum não couber, numa só. */
@Composable
private fun GroupsLegend(groups: List<GroupTotal>) {
    val style = MaterialTheme.typography.titleSmall
    val nameStyle = style.copy(fontWeight = FontWeight.Normal)
    val measurer = rememberTextMeasurer()
    val names = groups.map { stringResource(it.group.label) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val widest = groups.indices.maxOf { index ->
            val amount = groups[index].amounts.maxOf { measurer.measure(moneyText(it), style).size.width }
            measurer.measure(names[index], nameStyle).size.width + amount
        }
        val needed = with(LocalDensity.current) { widest.toDp() } + LegendMark + LegendSpace * 2
        val columns = if (needed <= (maxWidth - LegendGap) / 2) 2 else 1
        Column {
            groups.indices.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(LegendGap)) {
                    row.forEach { index ->
                        val (group, amounts) = groups[index]
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 30.dp)
                                .semantics(mergeDescendants = true) {},
                            horizontalArrangement = Arrangement.spacedBy(LegendSpace),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val mark = if (group.ordinal % 2 == 0) RoundedCornerShape(4.dp) else CircleShape
                            Spacer(Modifier.size(LegendMark).background(LocalExpenseColors.current.of(group), mark))
                            Text(names[index], Modifier.weight(1f), style = nameStyle)
                            Column(horizontalAlignment = Alignment.End) {
                                amounts.forEach { Text(moneyText(it), style = style, textAlign = TextAlign.End) }
                            }
                        }
                    }
                    if (row.size < columns) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense, onClick: () -> Unit, modifier: Modifier) {
    val category = stringResource(expense.category.label)
    val amountAtSide = LocalDensity.current.fontScale <= SIDE_AMOUNT_MAX_FONT_SCALE
    val amount: @Composable () -> Unit = {
        Text(moneyText(expense.amount), style = MaterialTheme.typography.titleMedium)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                onClickLabel = stringResource(Res.string.expense_edit),
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = 60.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExpenseIcon(expense.category)
        Column(Modifier.weight(1f)) {
            Text(
                text = expense.description.ifBlank { category },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            if (expense.description.isNotBlank()) {
                Text(
                    text = category,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (!amountAtSide) amount()
        }
        if (amountAtSide) amount()
    }
}

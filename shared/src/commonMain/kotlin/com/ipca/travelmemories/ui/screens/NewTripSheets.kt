/**
 * Painéis de "Nova viagem" e "Editar viagem": datas, moeda e sair sem guardar.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerState
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.currency_body
import com.ipca.travelmemories.resources.currency_not_found
import com.ipca.travelmemories.resources.currency_option_phone
import com.ipca.travelmemories.resources.currency_search
import com.ipca.travelmemories.resources.currency_title
import com.ipca.travelmemories.resources.dates_body
import com.ipca.travelmemories.resources.dates_body_typing
import com.ipca.travelmemories.resources.dates_none
import com.ipca.travelmemories.resources.dates_title
import com.ipca.travelmemories.resources.dates_use
import com.ipca.travelmemories.resources.ic_check
import com.ipca.travelmemories.resources.ic_search
import com.ipca.travelmemories.resources.leave_body
import com.ipca.travelmemories.resources.leave_confirm
import com.ipca.travelmemories.resources.leave_stay
import com.ipca.travelmemories.resources.leave_title
import com.ipca.travelmemories.resources.trip_days
import com.ipca.travelmemories.trips.World
import com.ipca.travelmemories.trips.currencySign
import com.ipca.travelmemories.trips.tripDays
import com.ipca.travelmemories.ui.appCalendarLocale
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppSheet
import com.ipca.travelmemories.ui.components.AppTextField
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.isLowWindow
import com.ipca.travelmemories.ui.weekdayRange
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Parte do ecrã que ocupam os painéis com uma lista. */
private const val TALL_SHEET = 0.9f

private const val DAY_MILLIS = 86_400_000L

// O calendário do Material conta em milissegundos desde 1970, à meia-noite de Londres.
private fun LocalDate.toPickerMillis(): Long = toEpochDays() * DAY_MILLIS
private fun Long.toPickedDate(): LocalDate = LocalDate.fromEpochDays(floorDiv(DAY_MILLIS))

/** Guarda o que já se tocou, para não se perder ao rodar o telemóvel. */
@OptIn(ExperimentalMaterial3Api::class)
private fun datesSaver(locale: CalendarLocale) = listSaver<DateRangePickerState, Any?>(
    save = {
        listOf(
            it.selectedStartDateMillis,
            it.selectedEndDateMillis,
            it.displayedMonthMillis,
            it.displayMode == DisplayMode.Input,
        )
    },
    restore = { (start, end, month, typing) ->
        DateRangePickerState(
            locale = locale,
            initialSelectedStartDateMillis = start as Long?,
            initialSelectedEndDateMillis = end as Long?,
            initialDisplayedMonthMillis = month as Long?,
            initialDisplayMode = if (typing == true) DisplayMode.Input else DisplayMode.Picker,
        )
    },
)

/**
 * Um só calendário para o primeiro e o último dia. O lápis deixa escrever as datas, que é mais rápido
 * numa viagem de há uns anos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatesSheet(
    start: LocalDate?,
    end: LocalDate?,
    today: LocalDate,
    onChoose: (LocalDate, LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val locale = appCalendarLocale()
    val picker = rememberSaveable(saver = datesSaver(locale)) {
        DateRangePickerState(
            locale = locale,
            initialSelectedStartDateMillis = start?.toPickerMillis(),
            initialSelectedEndDateMillis = end?.toPickerMillis(),
            initialDisplayedMonthMillis = (start ?: today).toPickerMillis(),
        )
    }
    // Com o telemóvel deitado o calendário não cabe: ficam os campos para escrever as datas.
    val low = isLowWindow()
    if (low) picker.displayMode = DisplayMode.Input
    val first = picker.selectedStartDateMillis?.toPickedDate()
    // Só com o primeiro dia tocado, é uma viagem de um dia. A escrever, a segunda data pode estar mal.
    val typing = picker.displayMode == DisplayMode.Input
    val last = picker.selectedEndDateMillis?.toPickedDate() ?: first.takeIf { !typing }
    val colors = MaterialTheme.colorScheme

    AppSheet(
        title = stringResource(Res.string.dates_title),
        body = stringResource(if (typing) Res.string.dates_body_typing else Res.string.dates_body),
        onDismiss = onDismiss,
        modifier = if (low) Modifier.verticalScroll(rememberScrollState()) else Modifier.fillMaxHeight(TALL_SHEET),
        draggable = false,
    ) { close ->
        DateRangePicker(
            state = picker,
            modifier = if (low) Modifier else Modifier.weight(1f),
            title = null,
            showModeToggle = !low,
            headline = {
                FlowRow(
                    modifier = Modifier
                        .padding(start = 24.dp)
                        .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    if (first == null || last == null) {
                        Text(stringResource(Res.string.dates_none), style = MaterialTheme.typography.titleMedium)
                    } else {
                        Text(weekdayRange(first, last, today), style = MaterialTheme.typography.titleMedium)
                        val days = tripDays(first, last)
                        Text(
                            text = pluralStringResource(Res.plurals.trip_days, days, days),
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = Color.Transparent,
                headlineContentColor = colors.onSurface,
                weekdayContentColor = colors.onSurfaceVariant,
                subheadContentColor = colors.onSurface,
                dayInSelectionRangeContainerColor = colors.primaryContainer,
                dayInSelectionRangeContentColor = colors.onPrimaryContainer,
                dividerColor = Color.Transparent,
            ),
        )
        AppButton(
            text = stringResource(Res.string.dates_use),
            onClick = {
                if (first != null && last != null) {
                    onChoose(first, last)
                    close()
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            enabled = first != null && last != null,
        )
    }
}

/** Tocar numa moeda escolhe-a e fecha o painel. */
@Composable
fun CurrencySheet(
    world: World,
    suggested: String,
    /** De onde vem a sugestão. Nulo quando é só a do telemóvel. */
    suggestedDetail: StringResource?,
    current: String,
    onChoose: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(Res.string.currency_title),
    body: String = stringResource(Res.string.currency_body),
) {
    val query = rememberTextFieldState()
    val typed = query.text.toString()
    val options = remember(world, suggested, typed) { world.currencies(suggested, typed) }
    val list = rememberLazyListState()
    // A cada letra, os melhores resultados ficam à vista.
    LaunchedEffect(typed) { list.scrollToItem(0) }

    AppSheet(
        title = title,
        body = body,
        onDismiss = onDismiss,
        modifier = Modifier.fillMaxHeight(TALL_SHEET),
    ) { close ->
        AppTextField(
            state = query,
            label = stringResource(Res.string.currency_search),
            modifier = Modifier.padding(horizontal = 20.dp),
            labelVisible = false,
            placeholder = stringResource(Res.string.currency_search),
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
            leading = {
                Icon(
                    painter = painterResource(Res.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 12.dp).size(22.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )
        if (options.isEmpty()) {
            Text(
                text = stringResource(Res.string.currency_not_found),
                modifier = Modifier.padding(horizontal = 24.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        LazyColumn(
            state = list,
            modifier = Modifier.weight(1f).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(options, key = { it.code }) { option ->
                CurrencyOptionRow(
                    code = option.code,
                    name = option.name,
                    detail = when {
                        suggestedDetail != null && option.code == suggested -> stringResource(suggestedDetail, option.code)
                        option.code == world.phoneCurrency ->
                            stringResource(Res.string.currency_option_phone, option.code)
                        else -> option.code
                    },
                    selected = option.code == current,
                    onClick = {
                        onChoose(option.code)
                        close()
                    },
                )
            }
        }
    }
}

@Composable
private fun CurrencyOptionRow(code: String, name: String, detail: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(if (selected) colors.secondaryContainer else Color.Transparent)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CurrencyBadge(code)
        CurrencyText(name, detail, Modifier.weight(1f))
        if (selected) {
            Icon(
                painter = painterResource(Res.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colors.primary,
            )
        }
    }
}

@Composable
fun CurrencyText(name: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        Text(
            text = detail,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/** Sinal da moeda numa bolacha. É só desenho: não cresce com a letra, porque o nome está ao lado. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CurrencyBadge(code: String) {
    val sign = currencySign(code)
    val fontSize = with(LocalDensity.current) { (if (sign.length > 2) 13.dp else 17.dp).toSp() }
    Box(
        modifier = Modifier
            .size(46.dp)
            .background(MaterialTheme.colorScheme.tertiaryContainer, MaterialShapes.Cookie12Sided.toShape())
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = sign,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = fontSize),
            maxLines = 1,
        )
    }
}

@Composable
fun LeaveSheet(
    onLeave: () -> Unit,
    onStay: () -> Unit,
    /** O que se perde ao sair. */
    body: String = stringResource(Res.string.leave_body),
    stay: String = stringResource(Res.string.leave_stay),
) {
    AppSheet(
        title = stringResource(Res.string.leave_title),
        body = body,
        onDismiss = onStay,
        modifier = Modifier.verticalScroll(rememberScrollState()),
    ) { close ->
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton(stay, onClick = close, modifier = Modifier.fillMaxWidth())
            AppButton(
                text = stringResource(Res.string.leave_confirm),
                onClick = onLeave,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.SecondaryDanger,
            )
        }
    }
}

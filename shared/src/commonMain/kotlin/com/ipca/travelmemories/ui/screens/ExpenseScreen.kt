/**
 * Ecrã de uma despesa, nova ou a editar: o valor, a categoria, a descrição e o dia.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.currency_expense_body
import com.ipca.travelmemories.resources.currency_expense_title
import com.ipca.travelmemories.resources.currency_option_trip
import com.ipca.travelmemories.resources.expense_amount
import com.ipca.travelmemories.resources.expense_amount_decimals
import com.ipca.travelmemories.resources.expense_amount_empty
import com.ipca.travelmemories.resources.expense_amount_whole
import com.ipca.travelmemories.resources.expense_category
import com.ipca.travelmemories.resources.expense_category_empty
import com.ipca.travelmemories.resources.expense_currency
import com.ipca.travelmemories.resources.expense_day
import com.ipca.travelmemories.resources.expense_description
import com.ipca.travelmemories.resources.expense_edit
import com.ipca.travelmemories.resources.expense_leave
import com.ipca.travelmemories.resources.expense_leave_edit
import com.ipca.travelmemories.resources.expense_remove
import com.ipca.travelmemories.resources.expense_save
import com.ipca.travelmemories.resources.expense_save_edit
import com.ipca.travelmemories.resources.expense_title
import com.ipca.travelmemories.resources.ic_calendar
import com.ipca.travelmemories.resources.ic_trash
import com.ipca.travelmemories.trips.Expense
import com.ipca.travelmemories.trips.ExpenseCategory
import com.ipca.travelmemories.trips.ExpenseDraft
import com.ipca.travelmemories.trips.ExpenseIssue
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.amountOf
import com.ipca.travelmemories.trips.currencyDecimals
import com.ipca.travelmemories.trips.decimalSeparator
import com.ipca.travelmemories.trips.typedAmount
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppTextField
import com.ipca.travelmemories.ui.components.ErrorText
import com.ipca.travelmemories.ui.components.ExitButton
import com.ipca.travelmemories.ui.components.ExpenseIcon
import com.ipca.travelmemories.ui.components.FieldLabel
import com.ipca.travelmemories.ui.components.FullHeightLayout
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.RoundIconButton
import com.ipca.travelmemories.ui.components.icon
import com.ipca.travelmemories.ui.components.label
import com.ipca.travelmemories.ui.relativeDate
import com.ipca.travelmemories.ui.rememberToday
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private const val MAX_DESCRIPTION_LENGTH = 80
private const val MAX_COLUMNS = 4

/** O valor encolhe até aqui, para se ver sempre inteiro. */
private const val AMOUNT_MIN_SCALE = 0.25f

private enum class ExpenseSheet { Currency, Day, Leave }

@OptIn(ExperimentalUuidApi::class)
@Composable
fun ExpenseScreen(
    trip: Trip,
    /** A que se está a editar. Nula numa despesa nova. */
    expense: Expense?,
    /** O dia da despesa ou, numa nova, o que estava à vista na viagem. */
    day: LocalDate,
    onLeave: () -> Unit,
    onSave: (LocalDate, Expense) -> Unit,
    onRemove: () -> Unit,
    today: LocalDate = rememberToday(),
) {
    val separator = remember { decimalSeparator() }
    val initial = remember {
        ExpenseDraft(
            amount = expense?.amount?.let { amountOf(it.units, currencyDecimals(it.currency), separator) }.orEmpty(),
            currency = expense?.amount?.currency ?: trip.currency,
            category = expense?.category,
            description = expense?.description.orEmpty(),
            date = day.coerceIn(trip.start, trip.end),
        )
    }
    val amount = rememberTextFieldState(initial.amount)
    val description = rememberTextFieldState(initial.description)
    var currency by rememberSaveable { mutableStateOf(initial.currency) }
    var category by rememberSaveable { mutableStateOf(initial.category) }
    var epochDay by rememberSaveable { mutableStateOf(initial.date.toEpochDays()) }
    var openSheet by rememberSaveable { mutableStateOf<ExpenseSheet?>(null) }
    /** Os erros só aparecem depois de se carregar em "Guardar". */
    var tried by rememberSaveable { mutableStateOf(false) }
    var rejections by remember { mutableIntStateOf(0) }
    /** O ecrã ainda se vê enquanto fecha: um segundo toque não guarda outra vez nem sai também da viagem. */
    var closing by remember { mutableStateOf(false) }

    val date = LocalDate.fromEpochDays(epochDay)
    val decimals = remember(currency) { currencyDecimals(currency) }
    val draft = ExpenseDraft(amount.text.toString(), currency, category, description.text.toString(), date)
    val changed = draft.differsFrom(initial)
    val issues = if (tried) draft.issues(decimals) else emptyList()
    val world = rememberWorld()

    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    val amountFocus = remember { FocusRequester() }
    val amountInView = remember { BringIntoViewRequester() }
    val categoriesInView = remember { BringIntoViewRequester() }

    fun close(then: () -> Unit) {
        if (closing) return
        closing = true
        focusManager.clearFocus()
        then()
    }

    fun open(sheet: ExpenseSheet) {
        if (closing) return
        focusManager.clearFocus()
        openSheet = sheet
    }

    fun leave() = if (changed) open(ExpenseSheet.Leave) else close(onLeave)

    fun save() {
        if (closing) return
        tried = true
        val saved = draft.toExpense(expense?.id ?: Uuid.random().toString(), decimals)
        if (saved == null) {
            rejections++
            return
        }
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        close { onSave(date, saved) }
    }

    // Uma despesa nova abre pronta a escrever o valor. Ao rodar o telemóvel, o teclado não volta a abrir.
    var opened by rememberSaveable { mutableStateOf(expense != null) }
    LaunchedEffect(Unit) {
        if (!opened) amountFocus.requestFocus()
        opened = true
    }
    LaunchedEffect(rejections) {
        if (rejections == 0) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        // Se o valor já tinha o foco, pedi-lo outra vez não abria o teclado nem subia o ecrã.
        focusManager.clearFocus()
        if (draft.issues(decimals).firstOrNull() == ExpenseIssue.CategoryEmpty) {
            categoriesInView.bringIntoView()
        } else {
            amountFocus.requestFocus()
            amountInView.bringIntoView()
        }
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = changed && !closing,
        onBackCompleted = ::leave,
    )

    FullHeightLayout(verticalArrangement = Arrangement.SpaceBetween) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ExitButton(HeaderExit.Cancel, ::leave)
                Text(
                    text = stringResource(if (expense == null) Res.string.expense_title else Res.string.expense_edit),
                    modifier = Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                )
                if (expense != null) {
                    RoundIconButton(
                        icon = Res.drawable.ic_trash,
                        label = Res.string.expense_remove,
                        onClick = {
                            if (!closing) haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            close(onRemove)
                        },
                    )
                }
            }
            AmountField(
                amount = amount,
                currency = currency,
                currencyName = world?.currencyName(currency) ?: currency,
                decimals = decimals,
                separator = separator,
                error = when {
                    ExpenseIssue.AmountEmpty in issues -> stringResource(Res.string.expense_amount_empty)
                    ExpenseIssue.AmountTooPrecise !in issues -> null
                    decimals == 0 -> stringResource(Res.string.expense_amount_whole)
                    else -> stringResource(Res.string.expense_amount_decimals, decimals)
                },
                onCurrency = { open(ExpenseSheet.Currency) },
                focus = amountFocus,
                modifier = Modifier.bringIntoViewRequester(amountInView),
            )
            CategoryPicker(
                selected = category,
                onSelect = {
                    focusManager.clearFocus()
                    category = it
                },
                wrong = ExpenseIssue.CategoryEmpty in issues,
                modifier = Modifier.bringIntoViewRequester(categoriesInView),
            )
            AppTextField(
                state = description,
                label = stringResource(Res.string.expense_description),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { focusManager.clearFocus() },
                inputTransformation = InputTransformation.maxLengthTrim(MAX_DESCRIPTION_LENGTH),
            )
            DayButton(relativeDate(date, today), onClick = { open(ExpenseSheet.Day) })
        }
        AppButton(
            text = stringResource(if (expense == null) Res.string.expense_save else Res.string.expense_save_edit),
            onClick = ::save,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        )
    }

    when (openSheet) {
        ExpenseSheet.Currency -> if (world != null) {
            CurrencySheet(
                world = world,
                title = stringResource(Res.string.currency_expense_title),
                body = stringResource(Res.string.currency_expense_body),
                suggested = trip.currency,
                suggestedDetail = Res.string.currency_option_trip,
                current = currency,
                onChoose = { currency = it },
                onDismiss = { openSheet = null },
            )
        }

        ExpenseSheet.Day -> ChangeDaySheet(
            trip = trip,
            day = date,
            today = today,
            onDay = { epochDay = it.toEpochDays() },
            onDismiss = { openSheet = null },
        )

        ExpenseSheet.Leave -> LeaveSheet(
            onLeave = { close(onLeave) },
            onStay = { openSheet = null },
            body = stringResource(if (expense == null) Res.string.expense_leave else Res.string.expense_leave_edit),
        )

        null -> Unit
    }
}

/** O valor em grande, com a moeda ao lado. Encolhe quando é comprido ou a letra do sistema é grande. */
@Composable
private fun AmountField(
    amount: TextFieldState,
    currency: String,
    currencyName: String,
    decimals: Int,
    separator: Char,
    error: String?,
    onCurrency: () -> Unit,
    focus: FocusRequester,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.expense_amount)
    val currencyLabel = stringResource(Res.string.expense_currency, currencyName)
    val full = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp, letterSpacing = (-0.03).em)
    val measurer = rememberTextMeasurer()
    val hint = amountOf(0, decimals, separator)
    val onlyAmounts = remember(decimals, separator) {
        InputTransformation {
            val text = asCharSequence().toString()
            val typed = typedAmount(text, decimals, separator)
            when {
                typed == text -> Unit
                // Um ponto passa a vírgula sem tirar o cursor do sítio.
                typed?.length == text.length -> text.indices.forEach {
                    if (text[it] != typed[it]) replace(it, it + 1, typed[it].toString())
                }
                typed != null -> {
                    replace(0, length, typed)
                    placeCursorAtEnd()
                }
                // Apagar pode-se sempre, também quando a moeda nova não aceita o que já lá está.
                length >= originalText.length -> revertAllChanges()
            }
        }
    }
    Column(modifier.padding(horizontal = 4.dp)) {
        Text(
            text = label,
            modifier = Modifier.clearAndSetSemantics {},
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BoxWithConstraints(Modifier.weight(1f)) {
                val width = measurer.measure(amount.text.ifEmpty { hint }.toString(), full, maxLines = 1).size.width
                // Com uma folga, para o cursor caber no fim.
                val room = constraints.maxWidth - with(LocalDensity.current) { 6.dp.toPx() }
                val style = full.copy(fontSize = full.fontSize * (room / width).coerceIn(AMOUNT_MIN_SCALE, 1f))
                BasicTextField(
                    state = amount,
                    modifier = Modifier.focusRequester(focus).fillMaxWidth().semantics {
                        contentDescription = label
                        if (error != null) error(error)
                    },
                    inputTransformation = onlyAmounts,
                    textStyle = style.copy(color = colors.onBackground),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (decimals == 0) KeyboardType.Number else KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    interactionSource = remember { MutableInteractionSource() },
                    cursorBrush = SolidColor(colors.primary),
                    decorator = { innerField ->
                        Box(Modifier.heightIn(min = 76.dp), Alignment.CenterStart) {
                            if (amount.text.isEmpty()) {
                                Text(hint, Modifier.clearAndSetSemantics {}, colors.outline, maxLines = 1, style = style)
                            }
                            innerField()
                        }
                    },
                )
            }
            Button(
                onClick = onCurrency,
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = currencyLabel },
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            ) {
                Text(currency, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp))
            }
        }
        Spacer(Modifier.fillMaxWidth().height(3.dp).background(if (error == null) colors.primary else colors.error))
        // O leitor de ecrã já recebe o erro do próprio campo.
        if (error != null) ErrorText(error, Modifier.padding(top = 8.dp).clearAndSetSemantics {})
    }
}

/** Quatro por linha ou, se um nome não couber, as que couberem. */
@Composable
private fun CategoryPicker(
    selected: ExpenseCategory?,
    onSelect: (ExpenseCategory) -> Unit,
    wrong: Boolean,
    modifier: Modifier,
) {
    val message = stringResource(Res.string.expense_category_empty)
    val labels = ExpenseCategory.entries.associateWith { stringResource(it.label) }
    val style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, lineHeight = 1.25.em)
    val selectedStyle = style.copy(fontWeight = FontWeight.Bold)
    val measurer = rememberTextMeasurer()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FieldLabel(stringResource(Res.string.expense_category), Modifier.semantics { heading() })
        BoxWithConstraints {
            val widest = labels.values.maxOf { measurer.measure(it, selectedStyle).size.width }
            val columns = (constraints.maxWidth / widest.coerceAtLeast(1)).coerceIn(1, MAX_COLUMNS)
            Column(
                modifier = Modifier.selectableGroup().semantics { if (wrong) error(message) },
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ExpenseCategory.entries.chunked(columns).forEach { row ->
                    Row {
                        row.forEach { category ->
                            val isSelected = category == selected
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .selectable(isSelected, role = Role.RadioButton) { onSelect(category) },
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(Modifier.size(58.dp), Alignment.Center) {
                                    if (isSelected) ExpenseIcon(category, size = 58.dp) else PlainCategoryIcon(category)
                                }
                                Text(
                                    text = labels.getValue(category),
                                    textAlign = TextAlign.Center,
                                    style = if (isSelected) selectedStyle else style,
                                )
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        if (wrong) ErrorText(message)
    }
}

/** Só a categoria escolhida tem cor e forma. */
@Composable
private fun PlainCategoryIcon(category: ExpenseCategory) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.size(54.dp).background(colors.secondaryContainer, RoundedCornerShape(20.dp)), Alignment.Center) {
        Icon(painterResource(category.icon), contentDescription = null, Modifier.size(24.dp), colors.onSecondaryContainer)
    }
}

@Composable
private fun DayButton(text: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.expense_day, text)
    Button(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = label },
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
        contentPadding = PaddingValues(start = 14.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Icon(painterResource(Res.drawable.ic_calendar), contentDescription = null, Modifier.size(20.dp))
        Text(
            text = text,
            modifier = Modifier.padding(start = 8.dp).clearAndSetSemantics {},
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
        )
    }
}

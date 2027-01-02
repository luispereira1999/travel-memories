/**
 * Ecrã do texto de um dia, novo ou a editar. O que não se guarda fica em rascunho.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.diary_add_photos
import com.ipca.travelmemories.resources.diary_day_taken
import com.ipca.travelmemories.resources.diary_draft
import com.ipca.travelmemories.resources.diary_edit
import com.ipca.travelmemories.resources.diary_empty
import com.ipca.travelmemories.resources.diary_photo
import com.ipca.travelmemories.resources.diary_photos
import com.ipca.travelmemories.resources.diary_remove
import com.ipca.travelmemories.resources.diary_restore
import com.ipca.travelmemories.resources.diary_save
import com.ipca.travelmemories.resources.diary_title
import com.ipca.travelmemories.resources.ic_check
import com.ipca.travelmemories.resources.ic_plus
import com.ipca.travelmemories.resources.ic_trash
import com.ipca.travelmemories.trips.TextDraft
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.differsFrom
import com.ipca.travelmemories.ui.components.CompactButton
import com.ipca.travelmemories.ui.components.DateButton
import com.ipca.travelmemories.ui.components.ErrorText
import com.ipca.travelmemories.ui.components.ExitButton
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.PhotoTile
import com.ipca.travelmemories.ui.components.RoundIconButton
import com.ipca.travelmemories.ui.components.ScreenTitle
import com.ipca.travelmemories.ui.fullDate
import com.ipca.travelmemories.ui.rememberToday
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Muitas páginas. Só existe porque o sistema fecha a app se o que se está a escrever for enorme. */
private const val MAX_TEXT_LENGTH = 50_000

private val FieldShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp, bottomEnd = 30.dp, bottomStart = 12.dp)
private val FieldMinHeight = 160.dp
private val PhotoSize = 84.dp
private val PhotoShape = RoundedCornerShape(22.dp)

class DiaryActions(
    val onLeave: () -> Unit,
    /** Recebe o que está por guardar, ou nulo quando já não há nada. */
    val onDraft: (TextDraft?) -> Unit,
    val onSave: (LocalDate, String) -> Unit,
    val onRemove: () -> Unit,
    val onAddPhotos: (LocalDate) -> Unit,
)

@Composable
fun DiaryScreen(
    trip: Trip,
    /** O dia que se abriu. */
    day: LocalDate,
    /** O texto desse dia. Vazio quando ainda não há nenhum. */
    saved: String,
    /** O que ficou por guardar da última vez. */
    draft: TextDraft?,
    daysWithText: Set<LocalDate>,
    photosOf: (LocalDate) -> List<Photo>,
    actions: DiaryActions,
    today: LocalDate = rememberToday(),
) {
    val isNew = saved.isBlank()
    val text = rememberTextFieldState(draft?.text ?: saved)
    var epochDay by rememberSaveable {
        mutableStateOf((draft?.date ?: day).coerceIn(trip.start, trip.end).toEpochDays())
    }
    var choosingDay by rememberSaveable { mutableStateOf(false) }
    /** O erro só aparece depois de se carregar em "Guardar". */
    var tried by rememberSaveable { mutableStateOf(false) }
    var rejections by remember { mutableIntStateOf(0) }
    /** O ecrã ainda se vê enquanto fecha: um segundo toque não guarda outra vez nem sai também da viagem. */
    var closing by remember { mutableStateOf(false) }

    val date = LocalDate.fromEpochDays(epochDay)
    val isEmpty = text.text.isBlank()
    val wrong = tried && isNew && isEmpty
    fun unsaved() = TextDraft(text.text.toString(), LocalDate.fromEpochDays(epochDay)).takeIf { it.differsFrom(saved, day) }

    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    val focus = remember { FocusRequester() }

    fun close(then: () -> Unit) {
        if (closing) return
        closing = true
        focusManager.clearFocus()
        then()
    }

    fun leave() = close {
        actions.onDraft(unsaved())
        actions.onLeave()
    }

    fun remove() {
        if (closing) return
        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        close {
            // O "Anular" repõe também o rascunho, mas um vazio não servia para nada.
            actions.onDraft(unsaved()?.takeUnless { isEmpty })
            actions.onRemove()
        }
    }

    fun save() {
        if (closing) return
        when {
            !isEmpty -> {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                close { actions.onSave(date, text.text.toString()) }
            }

            isNew -> {
                tried = true
                rejections++
            }

            else -> remove()
        }
    }

    // Um texto novo abre pronto a escrever. Ao rodar o telemóvel, o teclado não volta a abrir.
    var opened by rememberSaveable { mutableStateOf(!isNew) }
    LaunchedEffect(Unit) {
        if (!opened) focus.requestFocus()
        opened = true
        // Guarda-se enquanto se escreve, e não só ao sair, porque o gesto de voltar não passa por aqui.
        snapshotFlow { unsaved() }.collect { if (!closing) actions.onDraft(it) }
    }
    LaunchedEffect(rejections) {
        if (rejections == 0) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        // Se o campo já tinha o foco, pedi-lo outra vez não abria o teclado.
        focusManager.clearFocus()
        focus.requestFocus()
    }

    val title = stringResource(if (isNew) Res.string.diary_title else Res.string.diary_edit)
    val sides = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    Column(Modifier.fillMaxSize().imePadding()) {
        // Não desliza, para o "Guardar" estar sempre à mão.
        Row(
            modifier = sides
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExitButton(HeaderExit.Cancel, ::leave)
            Spacer(Modifier.weight(1f))
            if (!isNew) RoundIconButton(Res.drawable.ic_trash, Res.string.diary_remove, ::remove)
            CompactButton(
                text = stringResource(Res.string.diary_save),
                onClick = ::save,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        }
        BoxWithConstraints(Modifier.weight(1f)) {
            GrowingField(
                minHeight = maxHeight,
                modifier = Modifier.verticalScroll(rememberScrollState()),
                above = {
                    Column(
                        modifier = sides.padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ScreenTitle(title)
                        DateButton(
                            text = fullDate(date),
                            onClick = {
                                if (!closing) {
                                    focusManager.clearFocus()
                                    choosingDay = true
                                }
                            },
                        )
                        if (date != day && date in daysWithText) Note(stringResource(Res.string.diary_day_taken))
                    }
                },
                field = {
                    DiaryField(
                        state = text,
                        label = title,
                        error = if (wrong) stringResource(Res.string.diary_empty) else null,
                        modifier = sides.padding(horizontal = 16.dp).focusRequester(focus),
                    )
                },
                below = {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                            .padding(bottom = 16.dp),
                    ) {
                        if (wrong) {
                            // O leitor de ecrã já recebe o erro do próprio campo.
                            ErrorText(
                                text = stringResource(Res.string.diary_empty),
                                modifier = sides.padding(start = 16.dp, end = 16.dp, top = 10.dp).clearAndSetSemantics {},
                            )
                        }
                        DayPhotosStrip(
                            photos = photosOf(date),
                            onAdd = {
                                if (!closing) {
                                    focusManager.clearFocus()
                                    actions.onAddPhotos(date)
                                }
                            },
                        )
                        AnimatedVisibility(unsaved() != null, Modifier.fillMaxWidth()) {
                            DraftNote(
                                onRestore = {
                                    text.setTextAndPlaceCursorAtEnd(saved)
                                    epochDay = day.toEpochDays()
                                }.takeUnless { isNew },
                                modifier = sides.padding(start = 16.dp, end = 16.dp, top = 18.dp),
                            )
                        }
                    }
                },
            )
        }
    }

    if (choosingDay) {
        ChangeDaySheet(
            trip = trip,
            day = date,
            today = today,
            onDay = { epochDay = it.toEpochDays() },
            onDismiss = { choosingDay = false },
        )
    }
}

/** O campo ocupa a altura que sobra e cresce com o texto: quem desliza é o ecrã, e não o campo dentro dele. */
@Composable
private fun GrowingField(
    minHeight: Dp,
    modifier: Modifier,
    above: @Composable () -> Unit,
    field: @Composable () -> Unit,
    below: @Composable () -> Unit,
) {
    Layout(contents = listOf(above, field, below), modifier = modifier) { (top, middle, bottom), constraints ->
        val loose = constraints.copy(minHeight = 0)
        val topItem = top.single().measure(loose)
        val bottomItem = bottom.single().measure(loose)
        val room = minHeight.roundToPx() - topItem.height - bottomItem.height
        val fieldItem = middle.single().measure(loose.copy(minHeight = maxOf(room, FieldMinHeight.roundToPx())))
        layout(constraints.maxWidth, topItem.height + fieldItem.height + bottomItem.height) {
            topItem.placeRelative(0, 0)
            fieldItem.placeRelative(0, topItem.height)
            bottomItem.placeRelative(0, topItem.height + fieldItem.height)
        }
    }
}

@Composable
private fun DiaryField(state: TextFieldState, label: String, error: String?, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val limit = remember {
        InputTransformation {
            // Um texto juntado a outro pode passar do limite: apagar pode-se sempre.
            if (length > MAX_TEXT_LENGTH && length > originalText.length) revertAllChanges()
        }
    }
    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth().semantics {
            contentDescription = label
            if (error != null) error(error)
        },
        inputTransformation = limit,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface, fontSize = 19.sp, lineHeight = 1.6.em),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        interactionSource = interactions,
        cursorBrush = SolidColor(colors.primary),
        decorator = { innerField ->
            Box(
                modifier = Modifier
                    .background(colors.surfaceContainerLowest, FieldShape)
                    .border(
                        width = 2.dp,
                        color = when {
                            error != null -> colors.error
                            focused -> colors.primary
                            else -> colors.outline
                        },
                        shape = FieldShape,
                    )
                    .padding(20.dp),
                propagateMinConstraints = true,
            ) {
                innerField()
            }
        },
    )
}

/** As fotos do dia escolhido, para ajudar a lembrar, e o botão de juntar mais. */
@Composable
private fun DayPhotosStrip(photos: List<Photo>, onAdd: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val addLabel = stringResource(Res.string.diary_add_photos)
    Column(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(Res.string.diary_photos),
            modifier = Modifier.padding(horizontal = 20.dp).semantics { heading() },
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(photos, key = { _, photo -> photo.fileName }) { index, photo ->
                PhotoTile(
                    photo = photo,
                    label = photo.caption.ifBlank { stringResource(Res.string.diary_photo, index + 1, photos.size) },
                    shape = PhotoShape,
                    onClick = null,
                    modifier = Modifier.size(PhotoSize),
                )
            }
            item {
                Surface(
                    onClick = onAdd,
                    modifier = Modifier.size(PhotoSize).semantics { contentDescription = addLabel },
                    shape = PhotoShape,
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(painterResource(Res.drawable.ic_plus), contentDescription = null, Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DraftNote(onRestore: (() -> Unit)?, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(Res.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Note(stringResource(Res.string.diary_draft), Modifier.weight(1f, fill = false))
        }
        if (onRestore != null) CompactButton(stringResource(Res.string.diary_restore), onRestore)
    }
}

/** Uma frase discreta, que o leitor de ecrã diz quando aparece. */
@Composable
private fun Note(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
    )
}

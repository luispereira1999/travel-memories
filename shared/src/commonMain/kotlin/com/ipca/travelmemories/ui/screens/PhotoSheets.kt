/**
 * Painéis de "Ver foto": escrever a legenda e mudar o dia, que serve também para as despesas.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.add_photos_caption
import com.ipca.travelmemories.resources.add_photos_done
import com.ipca.travelmemories.resources.photo_caption
import com.ipca.travelmemories.resources.photo_caption_body
import com.ipca.travelmemories.resources.photo_change_day
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppSheet
import com.ipca.travelmemories.ui.components.AppTextField
import com.ipca.travelmemories.ui.relativeDate
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private const val MAX_CAPTION_LENGTH = 120

/** Guarda ao fechar, seja de que maneira for. */
@Composable
internal fun CaptionSheet(caption: String, onCaption: (String) -> Unit, onDismiss: () -> Unit) {
    val text = rememberTextFieldState(caption)
    AppSheet(
        title = stringResource(Res.string.photo_caption),
        body = stringResource(Res.string.photo_caption_body),
        onDismiss = {
            onCaption(text.text.toString())
            onDismiss()
        },
        modifier = Modifier.imePadding().verticalScroll(rememberScrollState()),
    ) { close ->
        CaptionField(text, Modifier.padding(horizontal = 20.dp), onDone = close)
        DoneButton(close)
    }
}

/** O dia em que se toca fica logo. */
@Composable
internal fun ChangeDaySheet(
    trip: Trip,
    day: LocalDate,
    today: LocalDate,
    onDay: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(
        title = stringResource(Res.string.photo_change_day),
        body = relativeDate(day, today),
        onDismiss = onDismiss,
        modifier = Modifier.verticalScroll(rememberScrollState()),
    ) { close ->
        DaysRow(trip, day, today, onSelect = onDay)
        DoneButton(close)
    }
}

@Composable
private fun DoneButton(onClick: () -> Unit) {
    AppButton(stringResource(Res.string.add_photos_done), onClick, Modifier.padding(horizontal = 20.dp).fillMaxWidth())
}

/** Campo da legenda, igual em "Juntar fotos" e em "Ver foto". */
@Composable
internal fun CaptionField(caption: TextFieldState, modifier: Modifier = Modifier, onDone: () -> Unit = {}) {
    val focusManager = LocalFocusManager.current
    AppTextField(
        state = caption,
        label = stringResource(Res.string.add_photos_caption),
        modifier = modifier,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        onKeyboardAction = {
            focusManager.clearFocus()
            onDone()
        },
        inputTransformation = InputTransformation.maxLengthTrim(MAX_CAPTION_LENGTH),
    )
}

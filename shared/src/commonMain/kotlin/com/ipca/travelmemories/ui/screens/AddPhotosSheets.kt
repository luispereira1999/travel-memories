/**
 * Painéis de "Juntar fotos": o dia e a legenda de uma foto, um dia para várias, sair sem guardar, e o
 * aviso de que as fotos estão só neste telemóvel.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ipca.travelmemories.photos.AddPhotosModel
import com.ipca.travelmemories.photos.NewPhoto
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.add_photos_caption
import com.ipca.travelmemories.resources.add_photos_done
import com.ipca.travelmemories.resources.add_photos_edit_title
import com.ipca.travelmemories.resources.add_photos_leave
import com.ipca.travelmemories.resources.add_photos_leave_lost
import com.ipca.travelmemories.resources.add_photos_leave_stay
import com.ipca.travelmemories.resources.add_photos_no_day
import com.ipca.travelmemories.resources.add_photos_remove
import com.ipca.travelmemories.resources.add_photos_same_day
import com.ipca.travelmemories.resources.add_photos_undated_many_ask
import com.ipca.travelmemories.resources.add_photos_use_day
import com.ipca.travelmemories.resources.photos_here_body
import com.ipca.travelmemories.resources.photos_here_ok
import com.ipca.travelmemories.resources.photos_here_title
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppSheet
import com.ipca.travelmemories.ui.components.AppTextField
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.isLowWindow
import com.ipca.travelmemories.ui.relativeDate
import com.ipca.travelmemories.ui.theme.LocalAppStateColors
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val MAX_CAPTION_LENGTH = 120

private val PreviewShape = RoundedCornerShape(30.dp)

/** O que se muda fica logo: fechar o painel de qualquer maneira não perde nada. */
@Composable
internal fun EditPhotoSheet(
    trip: Trip,
    photo: NewPhoto,
    today: LocalDate,
    onDay: (LocalDate) -> Unit,
    onCaption: (String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val photos = rememberPhotoStore()
    val focusManager = LocalFocusManager.current
    val caption = rememberTextFieldState(photo.photo.caption)
    val save by rememberUpdatedState(onCaption)
    LaunchedEffect(caption) { snapshotFlow { caption.text.toString() }.collect { save(it) } }
    AppSheet(
        title = stringResource(Res.string.add_photos_edit_title),
        body = photo.day?.let { relativeDate(it, today) } ?: stringResource(Res.string.add_photos_no_day),
        onDismiss = onDismiss,
        modifier = Modifier.imePadding().verticalScroll(rememberScrollState()),
    ) { close ->
        AsyncImage(
            model = remember(photo.photo.fileName) { photos.pathOf(photo.photo) },
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .height(if (isLowWindow()) 140.dp else 200.dp)
                .clip(PreviewShape)
                .background(LocalAppStateColors.current.skeleton),
            contentScale = ContentScale.Crop,
        )
        DaysRow(trip, photo.day, today, onSelect = onDay)
        AppTextField(
            state = caption,
            label = stringResource(Res.string.add_photos_caption),
            modifier = Modifier.padding(horizontal = 20.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { focusManager.clearFocus() },
            inputTransformation = InputTransformation.maxLengthTrim(MAX_CAPTION_LENGTH),
        )
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton(stringResource(Res.string.add_photos_done), onClick = close, modifier = Modifier.fillMaxWidth())
            AppButton(
                text = stringResource(Res.string.add_photos_remove),
                onClick = onRemove,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.SecondaryDanger,
            )
        }
    }
}

/** Dá o mesmo dia a todas as que ainda não têm. */
@Composable
internal fun ChooseDaySheet(
    trip: Trip,
    count: Int,
    today: LocalDate,
    onChoose: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // Ao escolher, deixa de haver fotos sem dia, mas o painel ainda se vê enquanto desce.
    val shownCount = remember { count }
    var chosen by rememberSaveable { mutableStateOf<Long?>(null) }
    val day = chosen?.let(LocalDate::fromEpochDays)
    AppSheet(
        title = stringResource(Res.string.add_photos_undated_many_ask),
        body = day?.let { relativeDate(it, today) }
            ?: pluralStringResource(Res.plurals.add_photos_same_day, shownCount, shownCount),
        onDismiss = onDismiss,
        modifier = Modifier.verticalScroll(rememberScrollState()),
    ) { close ->
        DaysRow(trip, day, today, onSelect = { chosen = it.toEpochDays() })
        AppButton(
            text = stringResource(Res.string.add_photos_use_day),
            onClick = {
                if (day != null) {
                    onChoose(day)
                    close()
                }
            },
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
            enabled = day != null,
        )
    }
}

@Composable
internal fun LeavePhotosSheet(model: AddPhotosModel, onLeave: () -> Unit, onStay: () -> Unit) {
    LeaveSheet(
        onLeave = onLeave,
        onStay = onStay,
        body = if (model.ready.all { it.inGallery }) {
            pluralStringResource(Res.plurals.add_photos_leave, model.total, model.total)
        } else {
            stringResource(Res.string.add_photos_leave_lost)
        },
        stay = stringResource(Res.string.add_photos_leave_stay),
    )
}

/** Depois de guardar as primeiras fotos. Quando houver cópia no Google Drive, é aqui que se oferece. */
@Composable
internal fun PhotosOnlyHereSheet(onDismiss: () -> Unit) {
    AppSheet(
        title = stringResource(Res.string.photos_here_title),
        body = stringResource(Res.string.photos_here_body),
        onDismiss = onDismiss,
        modifier = Modifier.verticalScroll(rememberScrollState()),
    ) { close ->
        AppButton(
            text = stringResource(Res.string.photos_here_ok),
            onClick = close,
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
        )
    }
}

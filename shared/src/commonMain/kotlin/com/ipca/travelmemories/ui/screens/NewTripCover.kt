/**
 * Capa do formulário "Nova viagem": escolher, tirar ou retirar a foto.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.photos.CoverModel
import com.ipca.travelmemories.photos.CoverNotice
import com.ipca.travelmemories.photos.PhotoPicker
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_camera
import com.ipca.travelmemories.resources.ic_gallery
import com.ipca.travelmemories.resources.ic_trash
import com.ipca.travelmemories.resources.new_trip_cover
import com.ipca.travelmemories.resources.new_trip_cover_camera
import com.ipca.travelmemories.resources.new_trip_cover_gallery
import com.ipca.travelmemories.resources.new_trip_cover_remove
import com.ipca.travelmemories.resources.photo_camera_failed
import com.ipca.travelmemories.resources.photo_not_in_gallery
import com.ipca.travelmemories.resources.photo_preparing
import com.ipca.travelmemories.resources.photo_unusable
import com.ipca.travelmemories.ui.components.ErrorText
import com.ipca.travelmemories.ui.components.NEW_TRIP_COVER_HEIGHT
import com.ipca.travelmemories.ui.components.NewTripArt
import com.ipca.travelmemories.ui.components.RoundIconButton
import com.ipca.travelmemories.ui.components.TripChip
import com.ipca.travelmemories.ui.components.TripCover
import com.ipca.travelmemories.ui.theme.LocalAppGradient
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val CoverShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 12.dp)

/** Acima deste aumento da letra, o nome da capa chegava à rota desenhada, e o desenho sai. */
private const val ART_MAX_FONT_SCALE = 1.5f

/** Uma foto pronta antes disto aparece logo, sem o aviso a piscar. */
private const val PREPARING_DELAY_MILLIS = 300L

@Composable
internal fun NewTripCover(
    cover: CoverModel,
    /** Sem ele, a capa é só o desenho. */
    picker: PhotoPicker?,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TripCover(
            shape = CoverShape,
            height = NEW_TRIP_COVER_HEIGHT.dp,
            photo = cover.photo,
            photoDescription = stringResource(Res.string.new_trip_cover),
        ) {
            if (cover.photo == null && LocalDensity.current.fontScale <= ART_MAX_FONT_SCALE) {
                // Num ecrã largo, o desenho não cresce: fica à direita e a capa mantém a altura.
                NewTripArt(
                    color = LocalAppGradient.current.onGradient,
                    modifier = Modifier.align(Alignment.TopEnd).widthIn(max = 420.dp).fillMaxWidth(),
                )
            }
            if (picker != null) CoverActions(cover, picker)
        }
        cover.notice?.let { CoverNoticeText(it) }
    }
}

@Composable
private fun CoverActions(cover: CoverModel, picker: PhotoPicker) {
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = NEW_TRIP_COVER_HEIGHT.dp).padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(Modifier.weight(1f)) {
                when {
                    showsPreparing(cover.preparing) -> TripChip(
                        text = stringResource(Res.string.photo_preparing),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )

                    cover.photo == null -> Text(
                        text = stringResource(Res.string.new_trip_cover),
                        modifier = Modifier.padding(start = 6.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
            if (cover.photo != null) {
                RoundIconButton(
                    icon = Res.drawable.ic_trash,
                    label = Res.string.new_trip_cover_remove,
                    onClick = cover::remove,
                    containerColor = MaterialTheme.colorScheme.background,
                )
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CoverButton(Res.string.new_trip_cover_gallery, Res.drawable.ic_gallery, picker::openGallery)
            if (picker.hasCamera) {
                CoverButton(Res.string.new_trip_cover_camera, Res.drawable.ic_camera, picker::openCamera)
            }
        }
    }
}

/** Tem a cor do fundo do ecrã, para se ver bem tanto no gradiente como em cima de uma foto. */
@Composable
private fun CoverButton(text: StringResource, icon: DrawableResource, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, Modifier.padding(end = 8.dp).size(20.dp))
        Text(stringResource(text), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun CoverNoticeText(notice: CoverNotice) {
    val text = stringResource(
        when (notice) {
            CoverNotice.PhotoUnusable -> Res.string.photo_unusable
            CoverNotice.CameraUnavailable -> Res.string.photo_camera_failed
            CoverNotice.NotInGallery -> Res.string.photo_not_in_gallery
        },
    )
    val announced = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    if (notice.isError) {
        ErrorText(text, announced)
    } else {
        Text(
            text = text,
            modifier = announced.padding(horizontal = 4.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun showsPreparing(preparing: Boolean): Boolean {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(preparing) {
        if (preparing) delay(PREPARING_DELAY_MILLIS)
        shown = preparing
    }
    return shown && preparing
}

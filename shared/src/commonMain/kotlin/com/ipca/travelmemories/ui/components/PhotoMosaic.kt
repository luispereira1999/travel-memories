/**
 * Grelha das fotos de um dia, igual na viagem e em "Juntar fotos".
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.ui.theme.LocalAppStateColors

/** Quantas fotos cabem num [PhotoMosaic]. */
const val MOSAIC_MAX = 3

val PhotoGap = 6.dp
private val Outer = 30.dp
private val Inner = 10.dp

/** Uma foto ocupa a largura toda, duas ficam lado a lado e três são uma grande e duas pequenas. */
@Composable
fun PhotoMosaic(count: Int, height: Dp, tile: @Composable (index: Int, shape: Shape, modifier: Modifier) -> Unit) {
    if (count < MOSAIC_MAX) {
        PhotoRow(count, height, tile = tile)
        return
    }
    Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(PhotoGap)) {
        tile(0, rowShape(isFirst = true, isLast = false), Modifier.weight(1.45f).fillMaxHeight())
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(PhotoGap)) {
            val small = Modifier.weight(1f).fillMaxWidth()
            tile(1, RoundedCornerShape(topStart = Inner, topEnd = Outer, bottomEnd = Inner, bottomStart = Inner), small)
            tile(2, RoundedCornerShape(topStart = Inner, topEnd = Inner, bottomEnd = Outer, bottomStart = Inner), small)
        }
    }
}

/** Quantas fotos leva cada fila: três, ou duas onde for preciso para nenhuma ficar sozinha. */
fun photosPerRow(count: Int): List<Int> = when {
    count <= 0 -> emptyList()
    count <= MOSAIC_MAX -> listOf(count)
    count % MOSAIC_MAX == 1 -> List(count / MOSAIC_MAX - 1) { MOSAIC_MAX } + listOf(2, 2)
    count % MOSAIC_MAX == 2 -> List(count / MOSAIC_MAX) { MOSAIC_MAX } + 2
    else -> List(count / MOSAIC_MAX) { MOSAIC_MAX }
}

/** Fotos lado a lado, todas da mesma largura. Numa grelha de várias filas, só as pontas dela são bem redondas. */
@Composable
fun PhotoRow(
    count: Int,
    height: Dp,
    isTop: Boolean = true,
    isBottom: Boolean = true,
    tile: @Composable (index: Int, shape: Shape, modifier: Modifier) -> Unit,
) {
    Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(PhotoGap)) {
        repeat(count) { index ->
            tile(index, rowShape(index == 0, index == count - 1, isTop, isBottom), Modifier.weight(1f).fillMaxHeight())
        }
    }
}

/** Só os cantos de fora são bem redondos. */
private fun rowShape(isFirst: Boolean, isLast: Boolean, isTop: Boolean = true, isBottom: Boolean = true): Shape {
    fun corner(isOuter: Boolean) = if (isOuter) Outer else Inner
    return RoundedCornerShape(
        topStart = corner(isFirst && isTop),
        topEnd = corner(isLast && isTop),
        bottomEnd = corner(isLast && isBottom),
        bottomStart = corner(isFirst && isBottom),
    )
}

@Composable
fun PhotoTile(
    photo: Photo,
    label: String,
    shape: Shape,
    /** Nulo quando a foto só serve para ver. */
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    /** O que o toque faz, quando não é abrir a foto. */
    clickLabel: String? = null,
    /** Por cima da foto. */
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    val photos = rememberPhotoStore()
    Box(
        modifier = modifier
            .clip(shape)
            // Enquanto a foto não carrega, e se faltar neste telemóvel.
            .background(LocalAppStateColors.current.skeleton)
            .then(
                if (onClick == null) Modifier.semantics { role = Role.Image }
                else Modifier.clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onClick),
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            // Ao retirar a foto, o ficheiro sai antes do quadrado, que não pode piscar.
            model = remember(photo.fileName) { photos.pathOf(photo) },
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        overlay()
    }
}

/**
 * O separador "Fotos" de uma viagem: todas as fotos, por dias, e o convite quando ainda não há nenhuma.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.trip_no_photos
import com.ipca.travelmemories.resources.trip_no_photos_body
import com.ipca.travelmemories.resources.trip_open_photo
import com.ipca.travelmemories.resources.trip_open_photo_named
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.trips.TripFocus
import com.ipca.travelmemories.trips.TripPhoto
import com.ipca.travelmemories.trips.photosInOrder
import com.ipca.travelmemories.ui.components.MOSAIC_MAX
import com.ipca.travelmemories.ui.components.PhotoGap
import com.ipca.travelmemories.ui.components.PhotoRow
import com.ipca.travelmemories.ui.components.PhotoTile
import com.ipca.travelmemories.ui.components.photosPerRow
import com.ipca.travelmemories.ui.sharedPhoto
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/** Uma foto sozinha, ou duas a fazer o dia todo. */
private val LargeRow = 206.dp
private val MediumRow = 150.dp

/** As que ficam por baixo da foto grande. */
private val SmallRow = 132.dp

/** Ao anular, a foto volta a aparecer. */
private const val RETURN_MILLIS = 250
private const val RETURN_SCALE = 0.9f

/** Uma linha da lista. As fotos de um dia ocupam várias, para só se desenharem as que estão à vista. */
internal sealed interface TripPhotosRow {
    val date: LocalDate
    val key: String

    data class Heading(override val date: LocalDate, val count: Int) : TripPhotosRow {
        override val key get() = "dia $date"
    }

    data class Photos(
        override val date: LocalDate,
        val photos: List<TripPhoto>,
        /** Posição da primeira nas fotos da viagem toda. */
        val from: Int,
        /** Se é a primeira e a última fila do dia. */
        val isTop: Boolean,
        val isBottom: Boolean,
        val height: Dp,
        /** Posição da fila no dia. */
        val number: Int,
    ) : TripPhotosRow {
        override val key get() = "fotos $date $number"
    }
}

/** Os dias do mais recente para o mais antigo. Com três fotos ou mais, o mais recente abre com uma grande. */
internal fun tripPhotosRows(days: List<TripDay>): List<TripPhotosRow> = buildList {
    val all = photosInOrder(days)
    val newest = all.firstOrNull()?.date
    var from = 0
    all.groupBy { it.date }.forEach { (date, photos) ->
        add(TripPhotosRow.Heading(date, photos.size))
        val isFeatured = date == newest && photos.size >= MOSAIC_MAX
        val sizes = if (isFeatured) listOf(1) + photosPerRow(photos.size - 1) else photosPerRow(photos.size)
        var inDay = 0
        sizes.forEachIndexed { number, size ->
            add(
                TripPhotosRow.Photos(
                    date = date,
                    photos = photos.subList(inDay, inDay + size),
                    from = from,
                    isTop = number == 0,
                    isBottom = number == sizes.lastIndex,
                    height = when {
                        isFeatured && number > 0 -> SmallRow
                        size == 1 || photos.size == 2 -> LargeRow
                        else -> MediumRow
                    },
                    number = number,
                ),
            )
            inDay += size
            from += size
        }
    }
}

/**
 * A fila para onde a lista tem de ir, ou nulo se pode ficar onde está. Uma foto removida já não tem fila, e
 * nesse caso conta o dia dela.
 */
internal fun rowToShow(rows: List<TripPhotosRow>, focus: TripFocus, visible: IntRange): Int? {
    val ofPhoto = rows.indexOfFirst { row ->
        row is TripPhotosRow.Photos && row.photos.any { it.photo.fileName == focus.fileName }
    }
    if (ofPhoto >= 0) return ofPhoto.takeIf { it !in visible }
    val ofDay = rows.indices.filter { rows[it] is TripPhotosRow.Photos && rows[it].date == focus.date }
    // Mais uma, porque a fila da foto removida pode ter saído com ela.
    val isInView = focus.fileName != null && ofDay.any { it in visible || it + 1 in visible }
    return if (isInView) null else ofDay.firstOrNull()
}

@Composable
internal fun TripPhotosPage(
    days: List<TripDay>,
    today: LocalDate,
    list: LazyListState,
    /** A foto ou o dia que têm de ficar à vista. */
    focus: TripFocus?,
    /** O espaço que o botão tapa em baixo. */
    bottomSpace: Dp,
    onOpenPhoto: (String) -> Unit,
    header: @Composable () -> Unit,
) {
    val rows = remember(days) { tripPhotosRows(days) }
    val total = days.sumOf { it.photos.size }
    // As filas que se viam ao abrir uma foto. Ao voltar, a lista ainda não sabe quais são.
    var seenFrom by rememberSaveable { mutableStateOf(0) }
    var seenTo by rememberSaveable { mutableStateOf(-1) }
    var isSettled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isSettled = true }
    // Ao anular, o pedido chega um instante antes de a foto estar outra vez nos dias.
    var awaited by remember { mutableStateOf<TripFocus?>(null) }
    val goal = focus ?: awaited
    // Antes de a lista se medir, para a foto que se fecha encontrar logo o lugar dela.
    DisposableEffect(goal, rows) {
        val isMissing = goal?.fileName != null && days.none { day -> day.photos.any { it.fileName == goal.fileName } }
        awaited = goal.takeIf { isSettled && isMissing }
        if (goal != null && awaited == null) {
            val visible = if (isSettled) list.wholeRows() else seenFrom..seenTo
            rowToShow(rows, goal, visible)?.let { list.requestScrollToItem(rows.itemAt(it)) }
        }
        onDispose {}
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().sideMargins(),
        state = list,
        contentPadding = PaddingValues(
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
            bottom = bottomSpace + 16.dp,
        ),
    ) {
        item(key = "topo") { header() }
        if (rows.isEmpty()) {
            item(key = "vazio") {
                Box(Modifier.animateItem().padding(top = 18.dp)) {
                    EmptyCard(Res.string.trip_no_photos, Res.string.trip_no_photos_body)
                }
            }
        }
        items(rows, key = { it.key }, contentType = { it::class }) { row ->
            when (row) {
                is TripPhotosRow.Heading -> Box(Modifier.animateItem().padding(top = 18.dp)) {
                    DayTitle(row.date, row.count, today, Arrangement.SpaceBetween)
                }

                is TripPhotosRow.Photos -> Box(Modifier.animateItem().padding(top = if (row.isTop) 10.dp else PhotoGap)) {
                    PhotoRow(row.photos.size, row.height, row.isTop, row.isBottom) { index, shape, modifier ->
                        val photo = row.photos[index]
                        val name = photo.photo.fileName
                        // Ao remover outra, a foto muda de lugar na fila sem se carregar outra vez.
                        key(name) {
                            TripPhotoTile(
                                photo = photo,
                                number = row.from + index + 1,
                                total = total,
                                shape = shape,
                                returns = isSettled && goal?.fileName == name,
                                modifier = modifier,
                                onClick = {
                                    val seen = list.wholeRows()
                                    val opened = rows.indexOf(row)
                                    seenFrom = minOf(opened, if (seen.isEmpty()) opened else seen.first)
                                    seenTo = maxOf(opened, seen.last)
                                    onOpenPhoto(name)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TripPhotoTile(
    photo: TripPhoto,
    number: Int,
    total: Int,
    shape: Shape,
    /** Acabou de voltar com o "Anular". Só conta quando o quadrado aparece. */
    returns: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shown = remember { Animatable(if (returns) 0f else 1f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, tween(RETURN_MILLIS)) }
    val caption = photo.photo.caption
    PhotoTile(
        photo = photo.photo,
        label = if (caption.isEmpty()) {
            stringResource(Res.string.trip_open_photo, number, total)
        } else {
            stringResource(Res.string.trip_open_photo_named, caption)
        },
        shape = shape,
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                alpha = shown.value
                scaleX = RETURN_SCALE + (1f - RETURN_SCALE) * shown.value
                scaleY = scaleX
            }
            .sharedPhoto(photo.photo.fileName, shape),
    )
}

/** As filas que estão inteiras à vista, por cima do botão. O primeiro lugar da lista é do cabeçalho. */
private fun LazyListState.wholeRows(): IntRange {
    val layout = layoutInfo
    val whole = layout.visibleItemsInfo.filter {
        it.offset >= 0 && it.offset + it.size <= layout.viewportEndOffset - layout.afterContentPadding
    }
    return if (whole.isEmpty()) IntRange.EMPTY else whole.first().index - 1..whole.last().index - 1
}

/** O lugar na lista que deixa a fila à vista, com o título do dia e, no primeiro dia, com o cabeçalho. */
private fun List<TripPhotosRow>.itemAt(row: Int): Int {
    val first = if ((this[row] as? TripPhotosRow.Photos)?.isTop == true) row - 1 else row
    return if (first <= 0) 0 else first + 1
}

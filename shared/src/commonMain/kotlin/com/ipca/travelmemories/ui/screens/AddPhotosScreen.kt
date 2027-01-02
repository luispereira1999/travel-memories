/**
 * Ecrã "Juntar fotos": escolhe-se na galeria ou tira-se agora, e cada foto aparece já no seu dia. Os
 * painéis estão no AddPhotosSheets.kt.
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.ipca.travelmemories.photos.AddPhotosModel
import com.ipca.travelmemories.photos.AddPhotosNotice
import com.ipca.travelmemories.photos.NewPhoto
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.PhotoDays
import com.ipca.travelmemories.photos.PhotoPicker
import com.ipca.travelmemories.photos.byTime
import com.ipca.travelmemories.photos.rememberPhotoPicker
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.add_photos_body
import com.ipca.travelmemories.resources.add_photos_camera
import com.ipca.travelmemories.resources.add_photos_camera_body
import com.ipca.travelmemories.resources.add_photos_choose
import com.ipca.travelmemories.resources.add_photos_day_missing
import com.ipca.travelmemories.resources.add_photos_edit
import com.ipca.travelmemories.resources.add_photos_gallery_body
import com.ipca.travelmemories.resources.add_photos_more
import com.ipca.travelmemories.resources.add_photos_not_in_gallery
import com.ipca.travelmemories.resources.add_photos_originals
import com.ipca.travelmemories.resources.add_photos_outside
import com.ipca.travelmemories.resources.add_photos_outside_ask
import com.ipca.travelmemories.resources.add_photos_outside_many
import com.ipca.travelmemories.resources.add_photos_outside_many_ask
import com.ipca.travelmemories.resources.add_photos_photo
import com.ipca.travelmemories.resources.add_photos_preparing
import com.ipca.travelmemories.resources.add_photos_progress
import com.ipca.travelmemories.resources.add_photos_progress_body
import com.ipca.travelmemories.resources.add_photos_save
import com.ipca.travelmemories.resources.add_photos_sorted
import com.ipca.travelmemories.resources.add_photos_sorted_body
import com.ipca.travelmemories.resources.add_photos_title
import com.ipca.travelmemories.resources.add_photos_undated
import com.ipca.travelmemories.resources.add_photos_undated_ask
import com.ipca.travelmemories.resources.add_photos_undated_many
import com.ipca.travelmemories.resources.add_photos_undated_many_ask
import com.ipca.travelmemories.resources.add_photos_unsorted
import com.ipca.travelmemories.resources.add_photos_unsorted_body
import com.ipca.travelmemories.resources.add_photos_unusable
import com.ipca.travelmemories.resources.add_photos_waiting
import com.ipca.travelmemories.resources.ic_camera
import com.ipca.travelmemories.resources.ic_gallery
import com.ipca.travelmemories.resources.new_trip_cover_camera
import com.ipca.travelmemories.resources.new_trip_cover_gallery
import com.ipca.travelmemories.resources.photo_camera_failed
import com.ipca.travelmemories.resources.trip_photos
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.CompactButton
import com.ipca.travelmemories.ui.components.ErrorText
import com.ipca.travelmemories.ui.components.ExitButton
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.MOSAIC_MAX
import com.ipca.travelmemories.ui.components.PhotoGap
import com.ipca.travelmemories.ui.components.PhotoMosaic
import com.ipca.travelmemories.ui.components.PhotoRow
import com.ipca.travelmemories.ui.components.PhotoTile
import com.ipca.travelmemories.ui.components.RoundIconButton
import com.ipca.travelmemories.ui.components.ScreenHeader
import com.ipca.travelmemories.ui.components.ScreenLayout
import com.ipca.travelmemories.ui.components.ScreenTitle
import com.ipca.travelmemories.ui.components.isLowWindow
import com.ipca.travelmemories.ui.relativeDate
import com.ipca.travelmemories.ui.rememberToday
import com.ipca.travelmemories.ui.theme.LocalAppStateColors
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Quantas se podem escolher de uma vez. Para mais, há o "Escolher mais". */
private const val MAX_PHOTOS_AT_ONCE = 50

/** Fotos por fila, abaixo das três primeiras de um dia. */
private const val PHOTOS_PER_ROW = 3

/** Acima deste aumento da letra, o que está lado a lado passa a ficar por baixo. */
private const val STACK_FONT_SCALE = 1.2f

private val MosaicHeight = 190.dp
private val PairHeight = 122.dp
private val RowHeight = 110.dp
private val ThumbnailSize = 72.dp
private val ThumbnailShape = RoundedCornerShape(20.dp)
private val GalleryShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomEnd = 10.dp, bottomStart = 10.dp)
private val CameraShape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomEnd = 32.dp, bottomStart = 32.dp)

private const val SAVED_FIELDS = 6

private val NewPhotosSaver = listSaver<List<NewPhoto>, String>(
    save = { photos ->
        photos.flatMap {
            listOf(
                it.source,
                it.photo.fileName,
                it.photo.takenAt?.toString().orEmpty(),
                it.photo.caption,
                it.day?.toString().orEmpty(),
                it.inGallery.toString(),
            )
        }
    },
    restore = { saved ->
        saved.chunked(SAVED_FIELDS) { (source, file, takenAt, caption, day, inGallery) ->
            NewPhoto(
                source = source,
                photo = Photo(file, takenAt.ifEmpty { null }?.let(LocalDateTime::parse), caption),
                day = day.ifEmpty { null }?.let(LocalDate::parse),
                inGallery = inGallery.toBoolean(),
            )
        }
    },
)

private operator fun List<String>.component6(): String = this[5]

@Composable
fun AddPhotosScreen(
    trip: Trip,
    /** O dia que estava à vista na viagem. */
    shownDay: LocalDate,
    onLeave: () -> Unit,
    onSave: (Map<LocalDate, List<Photo>>) -> Unit,
    today: LocalDate = rememberToday(),
) {
    val photos = rememberPhotoStore()
    var savedPhotos by rememberSaveable(stateSaver = NewPhotosSaver) { mutableStateOf(emptyList()) }
    var savedWaiting by rememberSaveable { mutableIntStateOf(0) }
    val model = viewModel {
        AddPhotosModel(photos, PhotoDays(trip.start, trip.end, shownDay), savedPhotos, savedWaiting)
    }
    LaunchedEffect(model.ready, model.waitingCount) {
        savedPhotos = model.ready
        savedWaiting = model.waitingCount
    }

    /** O nome do ficheiro da foto que está aberta no painel. */
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var choosingDay by rememberSaveable { mutableStateOf(false) }
    var leaving by rememberSaveable { mutableStateOf(false) }
    /** O erro do dia em falta só aparece depois de se carregar em "Guardar". */
    var tried by rememberSaveable { mutableStateOf(false) }
    var rejections by remember { mutableIntStateOf(0) }
    /** Carregou-se em "Guardar" com fotos ainda a ser preparadas. */
    var waitingToSave by remember { mutableStateOf(false) }
    var noticeBefore by remember { mutableStateOf<AddPhotosNotice?>(null) }
    var saved by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val list = rememberLazyListState()

    val picker = rememberPhotoPicker(
        onPicked = { sources ->
            tried = false
            model.add(sources, today)
        },
        onFailed = model::pickerFailed,
        maxPhotos = MAX_PHOTOS_AT_ONCE,
    )

    fun leave() {
        // Quem quer sair, ou ainda muda alguma coisa, já não quer guardar quando as fotos acabarem.
        waitingToSave = false
        if (model.total == 0) onLeave() else leaving = true
    }

    fun edit(photo: NewPhoto) {
        waitingToSave = false
        editing = photo.photo.fileName
    }

    fun save() {
        // Ao guardar, o ecrã ainda se vê enquanto fecha: um segundo toque não guarda outra vez.
        if (saved) return
        tried = true
        if (model.undated.isNotEmpty()) {
            rejections++
            return
        }
        if (model.waitingCount > 0) {
            noticeBefore = model.notice
            waitingToSave = true
            return
        }
        val byDay = model.save()
        if (byDay == null) {
            rejections++
            return
        }
        saved = true
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        onSave(byDay)
    }

    val rows = remember(model.ready, model.waitingCount) { photoRows(model) }
    LaunchedEffect(rejections) {
        if (rejections == 0) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        // Sem nenhuma por arrumar, o que falhou foi uma foto, e isso diz-se no topo.
        list.animateScrollToItem(rows.indexOf(PhotosRow.Undated) + 1)
    }
    LaunchedEffect(waitingToSave, model.waitingCount) {
        if (!waitingToSave || model.waitingCount > 0) return@LaunchedEffect
        waitingToSave = false
        // Se alguma falhou entretanto, fica-se aqui, para não faltar na viagem sem explicação.
        if (model.notice != noticeBefore) rejections++ else save()
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = model.total > 0 && !saved,
        onBackCompleted = ::leave,
    )

    if (model.total == 0) {
        NoPhotosYet(picker, model.notice, onLeave)
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Com pouca altura, só o botão fica preso em baixo.
            val noteInList = isLowWindow() || LocalDensity.current.fontScale > STACK_FONT_SCALE
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = list,
                contentPadding = PaddingValues(16.dp),
            ) {
                item(key = "topo") { PhotosHeader(model, picker, onExit = ::leave) }
                items(rows, key = { it.key }, contentType = { it::class }) { row ->
                    Box(Modifier.animateItem().padding(top = row.spaceAbove)) {
                        when (row) {
                            is PhotosRow.Heading -> DayTitle(row.day, row.count, today)
                            is PhotosRow.Photos -> DayPhotosRow(row, onEdit = ::edit)
                            PhotosRow.Undated -> UndatedCard(
                                photos = model.undated,
                                wrong = tried,
                                onEdit = ::edit,
                                onChooseDay = {
                                    waitingToSave = false
                                    choosingDay = true
                                },
                            )
                            is PhotosRow.Preparing -> PreparingBlocks(row.count)
                        }
                    }
                }
                if (noteInList) item(key = "nota") { GalleryNote(model, Modifier.padding(top = 20.dp)) }
            }
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!noteInList) GalleryNote(model)
                AppButton(
                    text = if (waitingToSave) {
                        stringResource(Res.string.add_photos_waiting)
                    } else {
                        pluralStringResource(Res.plurals.add_photos_save, model.total, model.total)
                    },
                    onClick = ::save,
                    modifier = Modifier.fillMaxWidth(),
                    busy = waitingToSave,
                )
            }
        }
    }

    model.ready.firstOrNull { it.photo.fileName == editing }?.let { open ->
        EditPhotoSheet(
            trip = trip,
            photo = open,
            today = today,
            onDay = { model.setDay(listOf(open.photo.fileName), it) },
            onCaption = { model.setCaption(open.photo.fileName, it) },
            onRemove = {
                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                editing = null
                model.remove(open.photo.fileName)
            },
            onDismiss = { editing = null },
        )
    }
    if (choosingDay) {
        ChooseDaySheet(
            trip = trip,
            count = model.undated.size,
            today = today,
            onChoose = { day -> model.setDay(model.undated.map { it.photo.fileName }, day) },
            onDismiss = { choosingDay = false },
        )
    }
    if (leaving) LeavePhotosSheet(model, onLeave = onLeave, onStay = { leaving = false })
}

/** Uma linha da lista. As fotos de um dia ocupam várias, para só se desenharem as que estão à vista. */
private sealed interface PhotosRow {
    val key: String

    data class Heading(val day: LocalDate, val count: Int) : PhotosRow {
        override val key = "dia $day"
    }

    data class Photos(
        val day: LocalDate,
        /** Posição da primeira no dia. */
        val from: Int,
        val photos: List<NewPhoto>,
        val inDay: Int,
    ) : PhotosRow {
        override val key = "fotos $day $from"
    }

    data object Undated : PhotosRow {
        override val key = "sem dia"
    }

    data class Preparing(val count: Int) : PhotosRow {
        override val key = "a preparar"
    }

    val spaceAbove
        get() = when (this) {
            is Photos -> if (from == 0) 10.dp else PhotoGap
            else -> 20.dp
        }
}

/** Os dias do mais recente para o mais antigo, depois as que não têm dia e, no fim, as que faltam preparar. */
private fun photoRows(model: AddPhotosModel): List<PhotosRow> = buildList {
    val byDay = model.ready.filter { it.day != null }.groupBy { checkNotNull(it.day) }
    byDay.entries.sortedByDescending { it.key }.forEach { (day, photos) ->
        val files = photos.associateBy { it.photo }
        val sorted = photos.map { it.photo }.byTime().map(files::getValue)
        add(PhotosRow.Heading(day, sorted.size))
        add(PhotosRow.Photos(day, 0, sorted.take(MOSAIC_MAX), sorted.size))
        sorted.drop(MOSAIC_MAX).chunked(PHOTOS_PER_ROW).forEachIndexed { index, chunk ->
            add(PhotosRow.Photos(day, MOSAIC_MAX + index * PHOTOS_PER_ROW, chunk, sorted.size))
        }
    }
    if (model.undated.isNotEmpty()) add(PhotosRow.Undated)
    if (model.waitingCount > 0) add(PhotosRow.Preparing(model.waitingCount))
}

@Composable
private fun NoPhotosYet(picker: PhotoPicker?, notice: AddPhotosNotice?, onLeave: () -> Unit) {
    ScreenLayout(spacing = 20.dp) {
        ScreenHeader(
            exit = HeaderExit.Cancel,
            onExit = onLeave,
            title = stringResource(Res.string.add_photos_title),
            body = stringResource(Res.string.add_photos_body),
        )
        if (notice != null) NoticeText(notice)
        if (picker != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SourceOption(
                    icon = Res.drawable.ic_gallery,
                    title = Res.string.new_trip_cover_gallery,
                    detail = Res.string.add_photos_gallery_body,
                    shape = if (picker.hasCamera) GalleryShape else RoundedCornerShape(32.dp),
                    onClick = picker::openGallery,
                )
                if (picker.hasCamera) {
                    SourceOption(
                        icon = Res.drawable.ic_camera,
                        title = Res.string.new_trip_cover_camera,
                        detail = Res.string.add_photos_camera_body,
                        shape = CameraShape,
                        onClick = picker::openCamera,
                    )
                }
            }
        }
        NoteText(stringResource(Res.string.add_photos_originals))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SourceOption(
    icon: DrawableResource,
    title: StringResource,
    detail: StringResource,
    shape: Shape,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
        shape = shape,
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 96.dp).padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(56.dp).background(colors.tertiaryContainer, MaterialShapes.Cookie12Sided.toShape()),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), contentDescription = null, Modifier.size(24.dp), tint = colors.onTertiaryContainer)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(detail),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun PhotosHeader(model: AddPhotosModel, picker: PhotoPicker?, onExit: () -> Unit) {
    val ready = model.ready.size
    val total = model.total
    /** Nenhuma ficou arrumada pela data. */
    val unsorted = model.undated.size == total
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExitButton(HeaderExit.Cancel, onExit)
            // Com a letra muito grande, "Escolher mais" passa para baixo da câmara.
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (picker?.hasCamera == true) {
                    RoundIconButton(Res.drawable.ic_camera, Res.string.add_photos_camera, picker::openCamera)
                }
                if (picker != null) {
                    CompactButton(stringResource(Res.string.add_photos_more), picker::openGallery, icon = Res.drawable.ic_gallery)
                }
            }
        }
        Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ScreenTitle(
                when {
                    unsorted -> pluralStringResource(Res.plurals.add_photos_unsorted, total, total)
                    ready == total -> pluralStringResource(Res.plurals.add_photos_sorted, total, total)
                    ready == 0 -> pluralStringResource(Res.plurals.add_photos_preparing, total, total)
                    else -> pluralStringResource(Res.plurals.add_photos_progress, total, ready, total)
                },
            )
            Text(
                text = stringResource(
                    when {
                        unsorted -> Res.string.add_photos_unsorted_body
                        ready == total -> Res.string.add_photos_sorted_body
                        else -> Res.string.add_photos_progress_body
                    },
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        model.notice?.let { NoticeText(it) }
    }
}

@Composable
private fun NoticeText(notice: AddPhotosNotice) {
    ErrorText(
        text = when (notice) {
            is AddPhotosNotice.Unusable -> pluralStringResource(Res.plurals.add_photos_unusable, notice.count, notice.count)
            AddPhotosNotice.CameraUnavailable -> stringResource(Res.string.photo_camera_failed)
        },
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** Diz onde estão as originais. Se uma foto tirada agora não chegou à galeria, diz isso em vez. */
@Composable
private fun GalleryNote(model: AddPhotosModel, modifier: Modifier = Modifier) = NoteText(
    text = stringResource(
        if (model.ready.all { it.inGallery }) Res.string.add_photos_originals else Res.string.add_photos_not_in_gallery,
    ),
    modifier = modifier,
)

@Composable
private fun NoteText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
    )
}

/** O dia e quantas fotos tem. Se não couberem lado a lado, o número passa para baixo. */
@Composable
internal fun DayTitle(
    day: LocalDate,
    count: Int,
    today: LocalDate,
    arrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
) = DayTitle(
    day = day,
    detail = pluralStringResource(Res.plurals.trip_photos, count, count),
    today = today,
    arrangement = arrangement,
)

/** O dia e, ao lado, o que se sabe dele. Se não couberem na mesma linha, passa para baixo. */
@Composable
internal fun DayTitle(
    day: LocalDate,
    detail: String,
    today: LocalDate,
    arrangement: Arrangement.Horizontal,
    detailStyle: TextStyle = MaterialTheme.typography.bodySmall,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = arrangement,
    ) {
        Text(
            text = relativeDate(day, today),
            // O "SpaceBetween" não garante espaço nenhum quando os dois cabem à justa.
            modifier = Modifier.alignByBaseline().padding(end = if (arrangement == Arrangement.SpaceBetween) 12.dp else 0.dp),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = detail,
            modifier = Modifier.alignByBaseline(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = detailStyle,
        )
    }
}

@Composable
private fun DayPhotosRow(row: PhotosRow.Photos, onEdit: (NewPhoto) -> Unit) {
    val tile: @Composable (Int, Shape, Modifier) -> Unit = { index, shape, modifier ->
        NewPhotoTile(row.photos[index], row.from + index + 1, row.inDay, shape, modifier, onEdit)
    }
    when {
        row.from > 0 -> PhotoRow(row.photos.size, RowHeight, tile = tile)
        else -> PhotoMosaic(row.photos.size, if (row.photos.size == 2) PairHeight else MosaicHeight, tile)
    }
}

@Composable
private fun NewPhotoTile(
    photo: NewPhoto,
    number: Int,
    total: Int,
    shape: Shape,
    modifier: Modifier,
    onEdit: (NewPhoto) -> Unit,
) {
    val position = stringResource(Res.string.add_photos_photo, number, total)
    PhotoTile(
        photo = photo.photo,
        label = listOf(position, photo.photo.caption).filter(String::isNotBlank).joinToString(". "),
        shape = shape,
        onClick = { onEdit(photo) },
        modifier = modifier,
        clickLabel = stringResource(Res.string.add_photos_edit),
    )
}

/**
 * As que não têm data e as que são de fora da viagem. "Escolher" dá o mesmo dia a todas, e tocar numa muda
 * só essa.
 */
@Composable
private fun UndatedCard(
    photos: List<NewPhoto>,
    wrong: Boolean,
    onEdit: (NewPhoto) -> Unit,
    onChooseDay: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val single = photos.singleOrNull()
    val withoutDate = photos.all { it.photo.takenAt == null }
    val stacked = LocalDensity.current.fontScale > STACK_FONT_SCALE
    val thumbnail: @Composable (Int) -> Unit = { index ->
        NewPhotoTile(photos[index], index + 1, photos.size, ThumbnailShape, Modifier.size(ThumbnailSize), onEdit)
    }
    val button: @Composable (Modifier) -> Unit = { modifier ->
        CompactButton(
            text = stringResource(Res.string.add_photos_choose),
            onClick = { if (single != null) onEdit(single) else onChooseDay() },
            modifier = modifier,
            containerColor = colors.tertiary,
            contentColor = colors.onTertiary,
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.tertiaryContainer, RoundedCornerShape(28.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (single != null) thumbnail(0)
            Column(Modifier.weight(1f).padding(start = if (single == null) 8.dp else 0.dp)) {
                Text(
                    text = when {
                        single == null -> pluralStringResource(
                            if (withoutDate) Res.plurals.add_photos_undated_many else Res.plurals.add_photos_outside_many,
                            photos.size,
                            photos.size,
                        )
                        withoutDate -> stringResource(Res.string.add_photos_undated)
                        else -> stringResource(Res.string.add_photos_outside)
                    },
                    modifier = Modifier.semantics { heading() },
                    color = colors.onTertiaryContainer,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        when {
                            single == null && withoutDate -> Res.string.add_photos_undated_many_ask
                            single == null -> Res.string.add_photos_outside_many_ask
                            withoutDate -> Res.string.add_photos_undated_ask
                            else -> Res.string.add_photos_outside_ask
                        },
                    ),
                    color = colors.onTertiaryContainer,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (!stacked) button(Modifier)
        }
        if (single == null) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(PhotoGap),
                verticalArrangement = Arrangement.spacedBy(PhotoGap),
            ) {
                repeat(photos.size) { thumbnail(it) }
            }
        }
        if (stacked) button(Modifier.fillMaxWidth())
        if (wrong) {
            ErrorText(
                text = pluralStringResource(Res.plurals.add_photos_day_missing, photos.size),
                modifier = Modifier.padding(bottom = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** O lugar das que ainda se estão a copiar. Até três, que é o que cabe numa fila. */
@Composable
private fun PreparingBlocks(count: Int) {
    val label = pluralStringResource(Res.plurals.add_photos_preparing, count, count)
    Box(Modifier.alpha(skeletonAlpha()).semantics { contentDescription = label }) {
        PhotoRow(count.coerceAtMost(PHOTOS_PER_ROW), RowHeight) { _, shape, modifier ->
            Box(modifier.background(LocalAppStateColors.current.skeleton, shape))
        }
    }
}

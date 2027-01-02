/**
 * Ecrã "Ver foto": as fotos da viagem, uma a uma, com a legenda, o dia e o remover.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.action_back
import com.ipca.travelmemories.resources.ic_back
import com.ipca.travelmemories.resources.ic_calendar
import com.ipca.travelmemories.resources.ic_pencil
import com.ipca.travelmemories.resources.ic_trash
import com.ipca.travelmemories.resources.photo_caption
import com.ipca.travelmemories.resources.photo_change_day
import com.ipca.travelmemories.resources.photo_date_at
import com.ipca.travelmemories.resources.photo_description
import com.ipca.travelmemories.resources.photo_position
import com.ipca.travelmemories.resources.photo_remove
import com.ipca.travelmemories.resources.trip_day_in
import com.ipca.travelmemories.resources.trip_day_number
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripFocus
import com.ipca.travelmemories.trips.TripPhoto
import com.ipca.travelmemories.trips.tripDays
import com.ipca.travelmemories.ui.aboveSharedPhoto
import com.ipca.travelmemories.ui.components.MostlyWholePhoto
import com.ipca.travelmemories.ui.components.RoundIconButton
import com.ipca.travelmemories.ui.components.isLowWindow
import com.ipca.travelmemories.ui.fullDate
import com.ipca.travelmemories.ui.rememberToday
import com.ipca.travelmemories.ui.sharedPhoto
import com.ipca.travelmemories.ui.theme.LocalAppStateColors
import com.ipca.travelmemories.ui.timeText
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** A parte da altura que é da foto. Com a letra grande fica menos, para o texto e os botões caberem. */
private const val PHOTO_HEIGHT = 0.65f
private const val PHOTO_HEIGHT_LARGE_TEXT = 0.5f
private const val LARGE_TEXT_SCALE = 1.2f

private val PhotoShape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)

/** Com o telemóvel deitado, a foto fica à esquerda e encosta às três bordas. */
private val SidePhotoShape = RoundedCornerShape(topEnd = 40.dp, bottomEnd = 40.dp)

/** Quanto se desliza para baixo, ou a que velocidade, para fechar. */
private val CloseDistance = 120.dp
private val CloseSpeed = 800.dp

private enum class PhotoSheet { Caption, Day }

/** O que se pode fazer a uma foto, sempre pelo nome do ficheiro. */
class PhotoActions(
    val onBack: () -> Unit,
    /** A foto à vista, que é onde a viagem fica ao voltar. */
    val onShown: (TripFocus) -> Unit,
    val onCaption: (String, String) -> Unit,
    val onDay: (String, LocalDate) -> Unit,
    val onRemove: (String) -> Unit,
)

@Composable
fun PhotoScreen(
    trip: Trip,
    /** Nunca vazia. */
    photos: List<TripPhoto>,
    initialPhoto: String,
    actions: PhotoActions,
    today: LocalDate = rememberToday(),
) {
    // Segue-se a foto e não a posição, que muda quando ela passa para outro dia.
    var shownName by rememberSaveable { mutableStateOf(initialPhoto) }
    val index = photos.indexOfFirst { it.photo.fileName == shownName }.coerceAtLeast(0)
    val shown = photos[index]
    val pager = rememberPagerState(initialPage = index) { photos.size }
    val current by rememberUpdatedState(photos)
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.collect { page -> current.getOrNull(page)?.let { shownName = it.photo.fileName } }
    }
    LaunchedEffect(photos) { if (!pager.isScrollInProgress && pager.currentPage != index) pager.scrollToPage(index) }
    val onShown by rememberUpdatedState(actions.onShown)
    val focus = TripFocus(shown.date, shown.photo.fileName)
    LaunchedEffect(focus) { onShown(focus) }

    var openSheet by rememberSaveable { mutableStateOf<PhotoSheet?>(null) }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val close by rememberUpdatedState(actions.onBack)
    val drag = remember(scope, density) {
        DragToClose(scope, with(density) { CloseDistance.toPx() }, with(density) { CloseSpeed.toPx() }) { close() }
    }
    val buttons: @Composable (Modifier) -> Unit = { modifier ->
        PhotoButtons(
            onCaption = { openSheet = PhotoSheet.Caption },
            onDay = { openSheet = PhotoSheet.Day },
            onRemove = {
                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                actions.onRemove(shown.photo.fileName)
            },
            modifier = modifier.graphicsLayer { alpha = drag.fade },
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize().nestedScroll(drag)) {
        val screenHeight = maxHeight
        if (isLowWindow()) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1.4f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                    PhotoPager(pager, photos, shownName, SidePhotoShape, screenHeight, drag)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = screenHeight)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.Bottom),
                ) {
                    PhotoText(trip, shown, Modifier.graphicsLayer { alpha = drag.fade })
                    buttons(Modifier)
                }
            }
        } else {
            val share = if (density.fontScale > LARGE_TEXT_SCALE) PHOTO_HEIGHT_LARGE_TEXT else PHOTO_HEIGHT
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = screenHeight),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    PhotoPager(pager, photos, shownName, PhotoShape, screenHeight * share, drag)
                    PhotoText(
                        trip = trip,
                        shown = shown,
                        modifier = Modifier
                            .graphicsLayer { alpha = drag.fade }
                            .sideMargins()
                            .padding(start = 6.dp, end = 6.dp, top = 24.dp, bottom = 20.dp),
                    )
                }
                buttons(Modifier.sideMargins().navigationBarsPadding().padding(bottom = 16.dp))
            }
        }
        Box(Modifier.aboveSharedPhoto()) { StatusBarVeil() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .aboveSharedPhoto()
                .statusBarsPadding()
                .sideMargins()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val background = MaterialTheme.colorScheme.background
            RoundIconButton(Res.drawable.ic_back, Res.string.action_back, actions.onBack, background)
            Text(
                text = stringResource(Res.string.photo_position, index + 1, photos.size),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(background)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }

    when (openSheet) {
        PhotoSheet.Caption -> CaptionSheet(
            caption = shown.photo.caption,
            onCaption = { actions.onCaption(shown.photo.fileName, it) },
            onDismiss = { openSheet = null },
        )

        PhotoSheet.Day -> ChangeDaySheet(
            trip = trip,
            day = shown.date,
            today = today,
            onDay = { actions.onDay(shown.photo.fileName, it) },
            onDismiss = { openSheet = null },
        )

        null -> Unit
    }
}

@Composable
private fun PhotoPager(
    pager: PagerState,
    photos: List<TripPhoto>,
    shownName: String,
    shape: Shape,
    height: Dp,
    drag: DragToClose,
) {
    val store = rememberPhotoStore()
    BoxWithConstraints(Modifier.fillMaxWidth().height(height)) {
        val scale = MostlyWholePhoto(Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()))
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxSize().offset { IntOffset(0, drag.offset.roundToInt()) },
            // A seguinte já está pronta quando se começa a deslizar.
            beyondViewportPageCount = 1,
            pageSpacing = 8.dp,
            key = { photos[it].photo.fileName },
        ) { page ->
            val photo = photos[page].photo
            // Só a que está à vista se liga à grelha: as do lado também lá podem estar, e voavam para fora do ecrã.
            val shared = if (photo.fileName == shownName) Modifier.sharedPhoto(photo.fileName, shape) else Modifier
            AsyncImage(
                model = remember(photo.fileName) { store.pathOf(photo) },
                contentDescription = photo.caption.ifEmpty { stringResource(Res.string.photo_description, page + 1, photos.size) },
                modifier = shared
                    .fillMaxSize()
                    .clip(shape)
                    // À volta de uma foto que não enche o espaço, e enquanto ela não carrega.
                    .background(LocalAppStateColors.current.skeleton),
                contentScale = scale,
            )
        }
    }
}

/** A legenda faz de título. Sem ela, é a data. */
@Composable
private fun PhotoText(trip: Trip, shown: TripPhoto, modifier: Modifier) {
    val date = fullDate(shown.date)
    val number = tripDays(trip.start, shown.date)
    val time = shown.time?.let { timeText(it) }
    val caption = shown.photo.caption
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = caption.ifEmpty { date },
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = when {
                caption.isEmpty() && time == null -> stringResource(Res.string.trip_day_number, number)
                caption.isEmpty() -> stringResource(Res.string.trip_day_in, time.orEmpty().replaceFirstChar(Char::uppercase), number)
                time == null -> stringResource(Res.string.trip_day_in, date, number)
                else -> stringResource(Res.string.photo_date_at, date, time, number)
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun PhotoButtons(onCaption: () -> Unit, onDay: () -> Unit, onRemove: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val each = Modifier.weight(1f)
        PhotoButton(Res.string.photo_caption, Res.drawable.ic_pencil, colors.onSecondaryContainer, each, onCaption)
        PhotoButton(Res.string.photo_change_day, Res.drawable.ic_calendar, colors.onSecondaryContainer, each, onDay)
        PhotoButton(Res.string.photo_remove, Res.drawable.ic_trash, colors.error, each, onRemove)
    }
}

@Composable
private fun PhotoButton(label: StringResource, icon: DrawableResource, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = color,
    ) {
        Column(
            modifier = Modifier.heightIn(min = 76.dp).padding(horizontal = 4.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(24.dp))
            OneLineLabel(label)
        }
    }
}

/** Deslizar para baixo leva a foto com o dedo e fecha. Só começa quando o ecrã já está no topo. */
private class DragToClose(
    private val scope: CoroutineScope,
    private val distance: Float,
    private val speed: Float,
    private val onClose: () -> Unit,
) : NestedScrollConnection {
    private val moved = Animatable(0f)
    private var closing = false
    val offset: Float get() = moved.value

    /** O texto e os botões desvanecem à medida que a foto desce. */
    val fade: Float get() = (1f - offset / (distance * 2)).coerceIn(0f, 1f)

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (offset <= 0f || available.y >= 0f) return Offset.Zero
        return move(available.y)
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (available.y <= 0f || source != NestedScrollSource.UserInput) return Offset.Zero
        return move(available.y)
    }

    private fun move(by: Float): Offset {
        val target = (offset + by).coerceAtLeast(0f)
        val used = target - offset
        scope.launch { moved.snapTo(target) }
        return Offset(0f, used)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (offset <= 0f || closing) return Velocity.Zero
        if (offset > distance || available.y > speed) {
            closing = true
            onClose()
        } else {
            moved.animateTo(0f, initialVelocity = available.y)
        }
        return available
    }
}

/**
 * Ecrã "As tuas viagens", com os estados dele.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_plane
import com.ipca.travelmemories.resources.ic_plus
import com.ipca.travelmemories.resources.trips_day_of
import com.ipca.travelmemories.resources.trips_days_away
import com.ipca.travelmemories.resources.trips_empty_body
import com.ipca.travelmemories.resources.trips_empty_create
import com.ipca.travelmemories.resources.trips_empty_title
import com.ipca.travelmemories.resources.trips_in_progress
import com.ipca.travelmemories.resources.trips_loading
import com.ipca.travelmemories.resources.trips_new
import com.ipca.travelmemories.resources.trips_next
import com.ipca.travelmemories.resources.trips_open_profile
import com.ipca.travelmemories.resources.trips_past
import com.ipca.travelmemories.resources.trips_title
import com.ipca.travelmemories.ui.animationsEnabled
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.EmptyTripsArt
import com.ipca.travelmemories.ui.components.OfflineBanner
import com.ipca.travelmemories.ui.components.Plane
import com.ipca.travelmemories.ui.components.ScreenTitle
import com.ipca.travelmemories.ui.components.TripChip
import com.ipca.travelmemories.ui.components.TripCover
import com.ipca.travelmemories.ui.components.UpcomingTripArt
import com.ipca.travelmemories.ui.theme.LocalAppGradient
import com.ipca.travelmemories.ui.theme.LocalAppStateColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// Os cantos dos cartões vêm do design: o canto de baixo à esquerda é sempre o mais fechado, para o
// cartão apontar para o canto onde nasce o botão de criar.
private val HighlightShape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp, bottomEnd = 40.dp, bottomStart = 14.dp)
private val BigPastShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp, bottomEnd = 12.dp, bottomStart = 30.dp)
private val FirstSmallPastShape = RoundedCornerShape(topStart = 12.dp, topEnd = 30.dp, bottomEnd = 30.dp, bottomStart = 30.dp)
private val SmallPastShape = RoundedCornerShape(30.dp)

/** Espaço que o botão de criar ocupa em baixo, para não tapar o fim da lista. */
private val FabRoom = 106.dp

/** Larguras das duas colunas das viagens anteriores, iguais no bloco do topo e nas linhas seguintes. */
private const val LEFT_COLUMN = 1.12f
private const val RIGHT_COLUMN = 1f

@Composable
fun TripsScreen(
    state: TripsState,
    profileInitial: String,
    onOpenProfile: () -> Unit,
    onCreateTrip: () -> Unit,
    onOpenTrip: (String) -> Unit,
    modifier: Modifier = Modifier,
    offline: Boolean = false,
) {
    Box(modifier.fillMaxSize()) {
        when (state) {
            TripsState.Loading -> LoadingTrips(profileInitial, offline, onOpenProfile)
            TripsState.Empty -> NoTrips(profileInitial, offline, onOpenProfile, onCreateTrip)
            is TripsState.Ready -> ReadyTrips(state, profileInitial, offline, onOpenProfile, onOpenTrip)
        }
        if (state is TripsState.Ready) {
            NewTripButton(
                onClick = onCreateTrip,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .safeDrawingPadding()
                    .padding(end = 16.dp, bottom = 28.dp),
            )
        }
    }
}

@Composable
private fun ReadyTrips(
    state: TripsState.Ready,
    profileInitial: String,
    offline: Boolean,
    onOpenProfile: () -> Unit,
    onOpenTrip: (String) -> Unit,
) {
    TripsColumn(Modifier.padding(bottom = FabRoom)) {
        TripsHeader(profileInitial, onOpenProfile)
        if (offline) OfflineBanner()
        state.highlight?.let { HighlightCard(it, offline, onOpenTrip) }
        if (state.past.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.trips_past),
                modifier = Modifier.padding(start = 4.dp, top = 6.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            PastTripsGrid(state.past, onOpenTrip)
        }
    }
}

@Composable
private fun NoTrips(
    profileInitial: String,
    offline: Boolean,
    onOpenProfile: () -> Unit,
    onCreateTrip: () -> Unit,
) {
    // Aqui o painel ocupa o resto do ecrã, por isso esta coluna não desliza: quem desliza, se for
    // preciso, é o texto dentro do painel.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TripsHeader(profileInitial, onOpenProfile)
        if (offline) OfflineBanner()
        val gradient = LocalAppGradient.current
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(HighlightShape)
                .background(gradient.brush),
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight)) {
                    // O desenho fica com a altura que o texto deixa livre, e encolhe se for preciso.
                    EmptyTripsArt(
                        color = gradient.onGradient,
                        startDotColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                    Column(Modifier.padding(24.dp)) {
                        Text(
                            text = stringResource(Res.string.trips_empty_title),
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.headlineLarge,
                            color = gradient.onGradient,
                        )
                        Text(
                            text = stringResource(Res.string.trips_empty_body),
                            modifier = Modifier.padding(top = 14.dp, bottom = 22.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = gradient.onGradient,
                        )
                        AppButton(
                            text = stringResource(Res.string.trips_empty_create),
                            onClick = onCreateTrip,
                            modifier = Modifier.fillMaxWidth(),
                            kind = ButtonKind.Create,
                            leading = { PlusIcon() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingTrips(profileInitial: String, offline: Boolean, onOpenProfile: () -> Unit) {
    val skeleton = LocalAppStateColors.current
    val pulse = skeletonAlpha()
    TripsColumn {
        TripsHeader(profileInitial, onOpenProfile)
        if (offline) OfflineBanner()
        Box(Modifier.fillMaxWidth().alpha(pulse)) {
            Box(Modifier.fillMaxWidth().height(304.dp).clip(HighlightShape).background(skeleton.skeleton))
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SkeletonBar(width = 140.dp, height = 34.dp, color = skeleton.skeletonBar)
                SkeletonBar(width = 190.dp, height = 16.dp, color = skeleton.skeletonBar)
            }
        }
        Row(
            modifier = Modifier
                .padding(start = 4.dp, top = 6.dp)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Plane(MaterialTheme.colorScheme.primary, Modifier.width(34.dp))
            Text(stringResource(Res.string.trips_loading), style = MaterialTheme.typography.bodyLarge)
        }
        Row(
            modifier = Modifier.fillMaxWidth().alpha(pulse),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.weight(1.12f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.fillMaxWidth().height(252.dp).clip(BigPastShape).background(skeleton.skeleton))
                SkeletonBar(width = 120.dp, height = 14.dp, color = skeleton.skeleton)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.fillMaxWidth().height(96.dp).clip(FirstSmallPastShape).background(skeleton.skeleton))
                SkeletonBar(width = 120.dp, height = 14.dp, color = skeleton.skeleton)
                Box(Modifier.fillMaxWidth().height(96.dp).clip(SmallPastShape).background(skeleton.skeleton))
                SkeletonBar(width = 96.dp, height = 14.dp, color = skeleton.skeleton)
            }
        }
    }
}

/** A coluna que desliza, com as margens dos ecrãs de lista. */
@Composable
private fun TripsColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(horizontal = 16.dp)
            .then(modifier),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
private fun TripsHeader(profileInitial: String, onOpenProfile: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScreenTitle(stringResource(Res.string.trips_title), Modifier.weight(1f))
        ProfileButton(profileInitial, onOpenProfile)
    }
}

@Composable
private fun ProfileButton(initial: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.trips_open_profile)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(colors.primaryContainer)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(initial, color = colors.onPrimaryContainer, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun HighlightCard(trip: TripHighlight, offline: Boolean, onOpenTrip: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val gradient = LocalAppGradient.current
    // Com o aviso de sem internet em cima, o cartão encolhe para o resto continuar a caber.
    val height = if (offline) 248.dp else 304.dp
    Box(
        modifier = Modifier
            .clip(HighlightShape)
            .clickable { onOpenTrip(trip.id) }
            .semantics(mergeDescendants = true) { role = Role.Button },
    ) {
        TripCover(shape = HighlightShape, height = height) {
            // Etiqueta e desenho em cima, texto em baixo. Se não couberem, é o cartão que cresce.
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(min = height),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box {
                    when (trip.stage) {
                        is TripStage.InProgress -> TripChip(
                            text = stringResource(Res.string.trips_in_progress),
                            containerColor = colors.tertiary,
                            contentColor = colors.onTertiary,
                            modifier = Modifier.padding(16.dp),
                        )

                        is TripStage.Upcoming -> {
                            UpcomingTripArt(gradient.onGradient, Modifier.fillMaxWidth())
                            TripChip(
                                text = stringResource(Res.string.trips_next),
                                containerColor = colors.background,
                                contentColor = colors.onBackground,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
                Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 18.dp)) {
                    if (trip.stage is TripStage.Upcoming) {
                        Text(
                            text = pluralStringResource(
                                Res.plurals.trips_days_away,
                                trip.stage.daysAway,
                                trip.stage.daysAway,
                            ),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(trip.destination, style = MaterialTheme.typography.displaySmall)
                    Text(trip.subtitle, style = MaterialTheme.typography.bodyMedium)
                    if (trip.stage is TripStage.InProgress) {
                        TripProgress(trip.stage.day, trip.stage.days, Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

/**
 * A linha do caminho da viagem: feito a cheio, o que falta a tracejado e o avião no dia de hoje.
 * Desenha-se nas coordenadas do design, de 246 por 40, e a tela trata da escala.
 */
@Composable
private fun TripProgress(day: Int, days: Int, modifier: Modifier = Modifier) {
    val ink = LocalContentColor.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val plane = painterResource(Res.drawable.ic_plane)
        Canvas(Modifier.weight(1f).height(40.dp)) {
            val s = size.width / 246f
            val y = 20f * s
            // O avião ocupa 44 das 238 unidades do caminho; o resto reparte-se pelos dias.
            val done = 4f + (day.toFloat() / days) * 194f
            drawLine(ink, Offset(4f * s, y), Offset(done * s, y), 3f * s, StrokeCap.Round)
            drawLine(
                color = ink.copy(alpha = 0.75f),
                start = Offset((done + 40f) * s, y),
                end = Offset(242f * s, y),
                strokeWidth = 3f * s,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f * s, 9f * s)),
            )
            drawCircle(ink, radius = 5f * s, center = Offset(5f * s, y))
            drawCircle(ink.copy(alpha = 0.75f), radius = 5f * s, center = Offset(241f * s, y))
            translate(left = (done + 4f) * s, top = 7f * s) {
                with(plane) {
                    draw(size = Size(36f * s, 24f * s), colorFilter = ColorFilter.tint(ink))
                }
            }
        }
        Text(
            text = stringResource(Res.string.trips_day_of, day, days),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
        )
    }
}

/**
 * As três mais recentes ficam como no design, uma grande e duas pequenas. As outras seguem por baixo,
 * duas a duas, para se lerem por ordem e nenhuma coluna ficar vazia.
 */
@Composable
private fun PastTripsGrid(past: List<PastTrip>, onOpenTrip: (String) -> Unit) {
    PastTripsRow {
        Column(Modifier.weight(LEFT_COLUMN)) {
            PastTripItem(past.first(), 252.dp, BigPastShape, onOpenTrip)
        }
        Column(Modifier.weight(RIGHT_COLUMN), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            past.drop(1).take(2).forEachIndexed { index, trip ->
                PastTripItem(trip, 96.dp, if (index == 0) FirstSmallPastShape else SmallPastShape, onOpenTrip)
            }
        }
    }
    past.drop(3).chunked(2).forEach { pair ->
        PastTripsRow {
            Box(Modifier.weight(LEFT_COLUMN)) { PastTripItem(pair[0], 96.dp, SmallPastShape, onOpenTrip) }
            Box(Modifier.weight(RIGHT_COLUMN)) {
                pair.getOrNull(1)?.let { PastTripItem(it, 96.dp, SmallPastShape, onOpenTrip) }
            }
        }
    }
}

@Composable
private fun PastTripsRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
private fun PastTripItem(trip: PastTrip, height: Dp, shape: Shape, onOpenTrip: (String) -> Unit) {
    // Toca-se na capa e no texto, mas o efeito aparece só na capa, para seguir os cantos dela.
    val interactions = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactions, indication = null) { onOpenTrip(trip.id) }
            .semantics(mergeDescendants = true) { role = Role.Button },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TripCover(
            shape = shape,
            height = height,
            modifier = Modifier.clip(shape).indication(interactions, LocalIndication.current),
        ) {}
        Column(Modifier.padding(horizontal = 4.dp)) {
            Text(trip.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = trip.period,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NewTripButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 62.dp),
        shape = RoundedCornerShape(22.dp),
        containerColor = colors.tertiary,
        contentColor = colors.onTertiary,
    ) {
        PlusIcon()
        Text(
            text = stringResource(Res.string.trips_new),
            modifier = Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun PlusIcon() {
    Icon(painterResource(Res.drawable.ic_plus), contentDescription = null, Modifier.size(24.dp))
}

@Composable
private fun SkeletonBar(width: Dp, height: Dp, color: Color) {
    Box(Modifier.width(width).height(height).clip(CircleShape).background(color))
}

/** Opacidade dos blocos enquanto se espera. Fica parada se o sistema tiver o movimento reduzido. */
@Composable
private fun skeletonAlpha(): Float {
    if (!animationsEnabled()) return 1f
    val transition = rememberInfiniteTransition(label = "blocos a carregar")
    return transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Reverse),
        label = "opacidade",
    ).value
}

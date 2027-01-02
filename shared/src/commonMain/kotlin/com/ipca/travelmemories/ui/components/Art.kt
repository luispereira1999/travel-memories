/**
 * Desenhos do avião e das rotas.
 * Vêm em coordenadas de um ecrã de 412 de largura e multiplicam-se pela escala da tela.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_plane
import org.jetbrains.compose.resources.painterResource

/** Proporção do avião, para quem só lhe quer dar a largura. */
const val PLANE_RATIO = 501f / 332f

/** O avião do ícone, sozinho. É decoração: não se anuncia. */
@Composable
fun Plane(color: Color, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Res.drawable.ic_plane),
        contentDescription = null,
        modifier = modifier.aspectRatio(PLANE_RATIO),
        colorFilter = ColorFilter.tint(color),
    )
}

private fun DrawScope.drawPlane(painter: Painter, color: Color, x: Float, y: Float, width: Float, scale: Float) {
    translate(left = x * scale, top = y * scale) {
        with(painter) {
            draw(size = Size(width * scale, width / PLANE_RATIO * scale), colorFilter = ColorFilter.tint(color))
        }
    }
}

private fun DrawScope.drawDashedRoute(color: Color, scale: Float, strokeWidth: Float, gap: Float, route: Path) {
    drawPath(
        path = route,
        color = color,
        style = Stroke(
            width = strokeWidth * scale,
            cap = StrokeCap.Round,
            // Traço de 1 com ponta redonda dá um ponto da grossura do traço.
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f * scale, gap * scale)),
        ),
    )
}

/** Rota e avião da entrada. A tela ocupa a foto toda, que no design tem 412 por 534. */
@Composable
fun WelcomeArt(color: Color, modifier: Modifier = Modifier) {
    val painter = painterResource(Res.drawable.ic_plane)
    Canvas(modifier) {
        val s = size.width / 412f
        val route = Path().apply {
            moveTo(-10f * s, 344f * s)
            cubicTo(70f * s, 366f * s, 150f * s, 352f * s, 210f * s, 302f * s)
            cubicTo(238f * s, 278f * s, 262f * s, 258f * s, 292f * s, 242f * s)
        }
        drawDashedRoute(color, s, strokeWidth = 3f, gap = 11f, route = route)
        drawPlane(painter, color, x = 296f, y = 196f, width = 74f, scale = s)
    }
}

/** Altura do desenho da app sem viagens, do topo do painel até ao ponto de partida, na escala de 380. */
private const val EMPTY_TRIPS_HEIGHT = 340f

/** Abaixo desta escala o desenho já não se percebe, e não aparece. */
private const val EMPTY_TRIPS_MIN_SCALE = 0.4f

/**
 * Laço, ponto de partida e avião da app sem viagens. Ocupa a largura do painel, como no design, e só
 * encolhe quando a altura não chega. Com a letra muito grande, desaparece para dar lugar ao texto.
 */
@Composable
fun EmptyTripsArt(color: Color, startDotColor: Color, modifier: Modifier = Modifier) {
    val painter = painterResource(Res.drawable.ic_plane)
    Canvas(modifier) {
        val s = minOf(size.width / 380f, size.height / EMPTY_TRIPS_HEIGHT)
        if (s < EMPTY_TRIPS_MIN_SCALE) return@Canvas
        val route = Path().apply {
            moveTo(-10f * s, 330f * s)
            cubicTo(90f * s, 350f * s, 60f * s, 210f * s, 150f * s, 218f * s)
            cubicTo(236f * s, 226f * s, 190f * s, 320f * s, 120f * s, 284f * s)
            cubicTo(60f * s, 250f * s, 170f * s, 130f * s, 262f * s, 104f * s)
        }
        drawDashedRoute(color, s, strokeWidth = 4f, gap = 13f, route = route)
        drawCircle(color = startDotColor, radius = 9f * s, center = Offset(28f * s, 329f * s))
        drawPlane(painter, color, x = 250f, y = 50f, width = 104f, scale = s)
    }
}

/** Altura da capa de uma viagem nova, ainda sem foto. */
const val NEW_TRIP_COVER_HEIGHT = 150

/** Rota e avião da capa de uma viagem nova, encostados ao topo. */
@Composable
fun NewTripArt(color: Color, modifier: Modifier = Modifier) {
    val painter = painterResource(Res.drawable.ic_plane)
    Canvas(modifier.aspectRatio(380f / NEW_TRIP_COVER_HEIGHT)) {
        val s = size.width / 380f
        val route = Path().apply {
            moveTo(-6f * s, 62f * s)
            cubicTo(60f * s, 84f * s, 150f * s, 84f * s, 214f * s, 58f * s)
            cubicTo(242f * s, 46f * s, 262f * s, 40f * s, 286f * s, 34f * s)
        }
        drawDashedRoute(color, s, strokeWidth = 3f, gap = 10f, route = route)
        drawPlane(painter, color, x = 292f, y = 12f, width = 52f, scale = s)
    }
}

/** Altura do desenho de um dia vazio, do topo do cartão até ao ponto mais baixo da rota. */
private const val EMPTY_DAY_HEIGHT = 130f

/** Rota e avião do cartão de um dia ainda vazio. */
@Composable
fun EmptyDayArt(color: Color, modifier: Modifier = Modifier) {
    val painter = painterResource(Res.drawable.ic_plane)
    Canvas(modifier.aspectRatio(380f / EMPTY_DAY_HEIGHT)) {
        val s = size.width / 380f
        val route = Path().apply {
            moveTo(-6f * s, 112f * s)
            cubicTo(60f * s, 124f * s, 150f * s, 112f * s, 214f * s, 76f * s)
            cubicTo(242f * s, 60f * s, 262f * s, 52f * s, 284f * s, 46f * s)
        }
        drawDashedRoute(color, s, strokeWidth = 3f, gap = 10f, route = route)
        drawPlane(painter, color, x = 290f, y = 20f, width = 58f, scale = s)
    }
}

/** Altura do desenho da próxima viagem, do topo do cartão até à parte mais baixa da rota. */
private const val UPCOMING_TRIP_HEIGHT = 138f

/** Rota e avião da capa de uma viagem que ainda não começou. A altura sai da largura que lhe dão. */
@Composable
fun UpcomingTripArt(color: Color, modifier: Modifier = Modifier) {
    val painter = painterResource(Res.drawable.ic_plane)
    Canvas(modifier.aspectRatio(380f / UPCOMING_TRIP_HEIGHT)) {
        val s = size.width / 380f
        val route = Path().apply {
            moveTo(98f * s, 86f * s)
            cubicTo(160f * s, 52f * s, 206f * s, 152f * s, 286f * s, 124f * s)
            cubicTo(338f * s, 106f * s, 348f * s, 72f * s, 392f * s, 62f * s)
        }
        drawDashedRoute(color, s, strokeWidth = 3.5f, gap = 12f, route = route)
        drawPlane(painter, color, x = 18f, y = 84f, width = 70f, scale = s)
    }
}

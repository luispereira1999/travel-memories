/**
 * As imagens que crescem de um ecrã para o outro e voltam: a capa de uma viagem e uma foto.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.navigation3.ui.LocalNavAnimatedContentScope

/** Onde os dois ecrãs se encontram. Sem ele, a capa não se mexe. */
val LocalCoverTransition = staticCompositionLocalOf<SharedTransitionScope?> { null }

private const val COVER_MILLIS = 400
private const val PHOTO_MILLIS = 350

/** Liga as duas capas da mesma viagem. Com o movimento reduzido, o sistema faz a troca logo. */
@Composable
fun Modifier.sharedCover(tripId: String, shape: Shape): Modifier = sharedPicture("capa $tripId", shape, COVER_MILLIS, zIndex = 0f)

/** Liga a foto na grelha à mesma foto em "Ver foto". Passa por cima do painel da viagem, que está acima da capa. */
@Composable
fun Modifier.sharedPhoto(fileName: String, shape: Shape): Modifier = sharedPicture("foto $fileName", shape, PHOTO_MILLIS, zIndex = 2f)

@Composable
private fun Modifier.sharedPicture(key: String, shape: Shape, millis: Int, zIndex: Float): Modifier {
    val transition = LocalCoverTransition.current ?: return this
    val screen = LocalNavAnimatedContentScope.current
    return with(transition) {
        sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = screen,
            // Uma só começa a sair depois de a outra estar toda à vista, para a foto nunca ficar transparente.
            enter = fadeIn(tween(millis / 2)),
            exit = fadeOut(tween(millis / 2, delayMillis = millis / 2)),
            boundsTransform = { _, _ -> tween(millis) },
            // As duas têm sempre o mesmo tamanho, e é a foto que se ajusta a ele.
            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            zIndexInOverlay = zIndex,
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}

/** Para o que fica por cima da capa: durante a passagem, ela desenha-se por cima de tudo o resto. */
@Composable
fun Modifier.aboveSharedCover(): Modifier = aboveShared(COVER_MILLIS, zIndex = 1f)

/** O mesmo, para os botões por cima de uma foto. */
@Composable
fun Modifier.aboveSharedPhoto(): Modifier = aboveShared(PHOTO_MILLIS, zIndex = 3f)

@Composable
private fun Modifier.aboveShared(millis: Int, zIndex: Float): Modifier {
    val transition = LocalCoverTransition.current ?: return this
    val screen = LocalNavAnimatedContentScope.current
    return with(transition) {
        with(screen) {
            renderInSharedTransitionScopeOverlay(zIndexInOverlay = zIndex)
                .animateEnterExit(enter = fadeIn(tween(millis)), exit = fadeOut(tween(millis / 2)))
        }
    }
}

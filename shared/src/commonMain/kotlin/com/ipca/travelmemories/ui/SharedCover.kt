/**
 * A capa que cresce do cartão da viagem até ao topo do ecrã dela, e volta.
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

/** Liga as duas capas da mesma viagem. Com o movimento reduzido, o sistema faz a troca logo. */
@Composable
fun Modifier.sharedCover(tripId: String, shape: Shape): Modifier {
    val transition = LocalCoverTransition.current ?: return this
    val screen = LocalNavAnimatedContentScope.current
    return with(transition) {
        sharedBounds(
            sharedContentState = rememberSharedContentState("capa $tripId"),
            animatedVisibilityScope = screen,
            // Uma só começa a sair depois de a outra estar toda à vista, para a foto nunca ficar transparente.
            enter = fadeIn(tween(COVER_MILLIS / 2)),
            exit = fadeOut(tween(COVER_MILLIS / 2, delayMillis = COVER_MILLIS / 2)),
            boundsTransform = { _, _ -> tween(COVER_MILLIS) },
            // As duas têm sempre o mesmo tamanho, e é a foto que se ajusta a ele.
            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}

/** Para o que fica por cima da capa: durante a passagem, ela desenha-se por cima de tudo o resto. */
@Composable
fun Modifier.aboveSharedCover(): Modifier {
    val transition = LocalCoverTransition.current ?: return this
    val screen = LocalNavAnimatedContentScope.current
    return with(transition) {
        with(screen) {
            renderInSharedTransitionScopeOverlay(zIndexInOverlay = 1f)
                .animateEnterExit(enter = fadeIn(tween(COVER_MILLIS)), exit = fadeOut(tween(COVER_MILLIS / 2)))
        }
    }
}

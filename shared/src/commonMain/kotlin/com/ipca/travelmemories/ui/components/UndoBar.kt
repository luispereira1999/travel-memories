/**
 * Avisos que sobem do fundo do ecrã: o que se acabou de remover, com "Anular", e o que ficou feito.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.action_undo
import com.ipca.travelmemories.trips.UNDO_MILLIS
import org.jetbrains.compose.resources.stringResource

private const val BAR_MILLIS = 250

/** Quanto tempo se dá para anular, ou mais, se a pessoa pediu ao sistema mais tempo para ler. */
@Composable
fun undoMillis(): Long =
    LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = UNDO_MILLIS,
        containsText = true,
        containsControls = true,
    ) ?: UNDO_MILLIS

/** Quanto tempo fica à vista um aviso que só se lê. */
private const val NOTICE_MILLIS = 4_000L

@Composable
fun noticeMillis(): Long =
    LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = NOTICE_MILLIS,
        containsText = true,
    ) ?: NOTICE_MILLIS

@Composable
fun UndoBar(visible: Boolean, title: String, body: String, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    BottomBar(visible, modifier) {
        val colors = MaterialTheme.colorScheme
        // Com a letra grande, o botão passa para baixo.
        FlowRow(
            modifier = Modifier.padding(start = 20.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(body, style = MaterialTheme.typography.bodySmall)
            }
            CompactButton(
                text = stringResource(Res.string.action_undo),
                onClick = onUndo,
                containerColor = colors.background,
                contentColor = colors.onBackground,
            )
        }
    }
}

/** Diz que ficou feito, sem nada para carregar. */
@Composable
fun NoticeBar(visible: Boolean, text: String, modifier: Modifier = Modifier) {
    BottomBar(visible, modifier) {
        Box(Modifier.heightIn(min = 68.dp).padding(horizontal = 20.dp, vertical = 10.dp), Alignment.CenterStart) {
            Text(text, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun BottomBar(visible: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    // Começa escondido, para subir também quando o ecrã se abre já com ele.
    val state = remember { MutableTransitionState(false) }
    state.targetState = visible
    AnimatedVisibility(
        visibleState = state,
        modifier = modifier,
        enter = slideInVertically(tween(BAR_MILLIS)) { it } + fadeIn(tween(BAR_MILLIS)) +
            // O que está por cima sobe e desce com ela, sem saltar.
            expandVertically(tween(BAR_MILLIS), clip = false),
        exit = slideOutVertically(tween(BAR_MILLIS)) { it } + fadeOut(tween(BAR_MILLIS)) +
            shrinkVertically(tween(BAR_MILLIS), clip = false),
    ) {
        val colors = MaterialTheme.colorScheme
        Surface(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
            shape = RoundedCornerShape(24.dp),
            color = colors.onBackground,
            contentColor = colors.background,
            content = content,
        )
    }
}

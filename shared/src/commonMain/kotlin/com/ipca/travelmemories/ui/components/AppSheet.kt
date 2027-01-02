/**
 * Painel que sobe de baixo, com o ecrã escurecido por trás.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private val SheetCorner = 40.dp
private val SheetScrim = Color(0x99041619)

/**
 * Fecha-se ao tocar fora, com o gesto de voltar ou com o "close" que o conteúdo recebe, que o faz
 * descer antes de desaparecer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSheet(
    title: String,
    body: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    /** Arrastar para fechar. Desliga-se quando o conteúdo se percorre para cima e para baixo. */
    draggable: Boolean = true,
    content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    val sheet = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheet,
        sheetGesturesEnabled = draggable,
        shape = RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner),
        containerColor = colors.background,
        contentColor = colors.onBackground,
        scrimColor = SheetScrim,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .topLine(if (isSystemInDarkTheme() && !isLowWindow()) colors.outline else colors.background, colors.background)
                .then(modifier)
                .padding(top = 32.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                if (body != null) Text(body, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            content { scope.launch { sheet.hide() }.invokeOnCompletion { onDismiss() } }
        }
    }
}

/** Ecrã baixo, como o de um telemóvel deitado. Um painel chega aí ao topo e quase não sobra altura. */
@Composable
fun isLowWindow(): Boolean = LocalWindowInfo.current.containerDpSize.height < 520.dp

/** Linha fina no topo, que no escuro separa o painel do ecrã por trás. Num ecrã baixo não há nada por cima. */
private fun Modifier.topLine(line: Color, background: Color) = drawBehind {
    drawRect(line)
    drawRoundRect(
        color = background,
        topLeft = Offset(0f, 2.dp.toPx()),
        size = size.copy(height = size.height + SheetCorner.toPx()),
        cornerRadius = CornerRadius(SheetCorner.toPx()),
    )
}

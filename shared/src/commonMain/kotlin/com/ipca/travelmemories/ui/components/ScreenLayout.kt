/**
 * Estrutura comum dos ecrãs: margens, cabeçalho e botão de sair.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.action_back
import com.ipca.travelmemories.resources.action_cancel
import com.ipca.travelmemories.resources.ic_back
import com.ipca.travelmemories.resources.ic_close
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Base dos ecrãs: respeita as barras do sistema e desliza quando o conteúdo não cabe. */
@Composable
fun ScreenLayout(
    modifier: Modifier = Modifier,
    spacing: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            // Antes do deslizar: assim o campo em que se escreve fica sempre acima do teclado.
            .imePadding()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

/**
 * Base dos ecrãs que enchem a altura toda. Não tem margens: quem a usa é que as dá. Desliza se o
 * conteúdo não couber.
 */
@Composable
fun FullHeightLayout(
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize().imePadding()) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

/** Botão de sair, título e, se houver, uma frase a explicar o ecrã. */
@Composable
fun ScreenHeader(exit: HeaderExit, onExit: () -> Unit, title: String, body: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ExitButton(exit, onExit)
        Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ScreenTitle(title)
            if (body != null) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Como se sai de um ecrã: voltar atrás, ou desistir do que se estava a fazer. */
enum class HeaderExit(val icon: DrawableResource, val label: StringResource) {
    Back(Res.drawable.ic_back, Res.string.action_back),
    Cancel(Res.drawable.ic_close, Res.string.action_cancel),
}

@Composable
fun ExitButton(exit: HeaderExit, onClick: () -> Unit) {
    RoundIconButton(exit.icon, exit.label, onClick)
}

@Composable
fun RoundIconButton(
    icon: DrawableResource,
    label: StringResource,
    onClick: () -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Icon(painterResource(icon), contentDescription = stringResource(label), modifier = Modifier.size(24.dp))
    }
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineLarge,
    )
}

/** Título à esquerda e uma ação à direita. */
@Composable
fun TitleRow(title: String, trailing: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScreenTitle(title, Modifier.weight(1f))
        trailing()
    }
}

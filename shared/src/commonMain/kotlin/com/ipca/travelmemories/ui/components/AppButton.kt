/**
 * Botão da app, nos três tipos do design.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_plus
import com.ipca.travelmemories.ui.animationsEnabled
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

enum class ButtonKind {
    /** Ação principal do ecrã. */
    Primary,

    /** Alternativa à ação principal. */
    Secondary,

    /** Alternativa que faz perder alguma coisa: texto a vermelho. */
    SecondaryDanger,

    /** Apagar de vez: fundo vermelho. */
    Danger,

    /** Criar uma viagem ou juntar algo a ela: coral. */
    Create,
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    /** Um pedido está a decorrer: mostra um indicador e não aceita outro toque. */
    busy: Boolean = false,
    /** Parado, mas com as cores de sempre, para o texto se continuar a ler. */
    enabled: Boolean = true,
    /** Desenho à esquerda do texto, como o "G" da Google ou o envelope do email. */
    leading: @Composable (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (kind) {
        ButtonKind.Primary -> colors.primary to colors.onPrimary
        ButtonKind.Secondary -> colors.secondaryContainer to colors.onSecondaryContainer
        ButtonKind.SecondaryDanger -> colors.secondaryContainer to colors.error
        ButtonKind.Danger -> colors.error to colors.onError
        ButtonKind.Create -> colors.tertiary to colors.onTertiary
    }
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 58.dp),
        enabled = enabled && !busy,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container,
            disabledContentColor = content,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    ) {
        // Com o movimento reduzido não há indicador: o texto do botão já diz o que se passa.
        val indicator: @Composable (() -> Unit)? = when {
            !busy -> leading
            animationsEnabled() -> {
                { CircularProgressIndicator(Modifier.size(22.dp), color = content, strokeWidth = 2.5.dp) }
            }
            else -> null
        }
        if (indicator != null) {
            indicator()
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** Botão pequeno, para uma ação ao lado de outra coisa: "Galeria", "Escolher mais". */
@Composable
fun CompactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
    ) {
        if (icon != null) Icon(painterResource(icon), contentDescription = null, Modifier.padding(end = 8.dp).size(20.dp))
        Text(text, style = MaterialTheme.typography.labelMedium)
    }
}

/** O botão coral que flutua por cima de um ecrã, para criar uma viagem ou juntar fotos. */
@Composable
fun FloatingCreateButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 62.dp),
        shape = RoundedCornerShape(22.dp),
        containerColor = colors.tertiary,
        contentColor = colors.onTertiary,
    ) {
        PlusIcon()
        Text(text, Modifier.padding(start = 10.dp), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun PlusIcon() {
    Icon(painterResource(Res.drawable.ic_plus), contentDescription = null, Modifier.size(24.dp))
}

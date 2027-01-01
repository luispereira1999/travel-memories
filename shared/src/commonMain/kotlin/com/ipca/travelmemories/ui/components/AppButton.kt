package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class ButtonKind {
    /** Ação principal do ecrã. */
    Primary,

    /** Alternativa à ação principal. */
    Secondary,

    /** Criar uma viagem ou juntar algo a ela: coral. */
    Create,
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    /** Desenho à esquerda do texto, como o "G" da Google ou o envelope do email. */
    leading: @Composable (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (kind) {
        ButtonKind.Primary -> colors.primary to colors.onPrimary
        ButtonKind.Secondary -> colors.secondaryContainer to colors.onSecondaryContainer
        ButtonKind.Create -> colors.tertiary to colors.onTertiary
    }
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 58.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

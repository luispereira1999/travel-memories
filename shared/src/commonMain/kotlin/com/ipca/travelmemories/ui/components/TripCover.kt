/**
 * Capa de uma viagem e a etiqueta de estado dela.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.ui.theme.LocalAppGradient

/**
 * Capa de uma viagem. Enquanto uma viagem não tem foto, é o gradiente que faz de capa, e o texto por
 * cima usa a cor que se lê nele. Quando houver fotos, é aqui que entram a foto e o véu por cima.
 */
@Composable
fun TripCover(
    shape: Shape,
    height: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val gradient = LocalAppGradient.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .clip(shape)
            .background(gradient.brush),
    ) {
        CompositionLocalProvider(LocalContentColor provides gradient.onGradient, content = { content() })
    }
}

/** Etiqueta de estado numa capa: "A decorrer", "Próxima viagem". */
@Composable
fun TripChip(text: String, containerColor: Color, contentColor: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        color = contentColor,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
    )
}

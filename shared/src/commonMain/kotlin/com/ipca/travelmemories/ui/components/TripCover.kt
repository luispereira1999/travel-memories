/**
 * Capa de uma viagem e a etiqueta de estado dela.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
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
import androidx.compose.runtime.remember
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.ui.theme.LocalAppGradient
import com.ipca.travelmemories.ui.theme.PhotoVeil
import com.ipca.travelmemories.ui.theme.VEIL_AT_BOTTOM
import com.ipca.travelmemories.ui.theme.VEIL_AT_TEXT

/** Um pouco acima do meio, que é onde costuma estar o que interessa numa foto ao alto. */
private val CoverAlignment = BiasAlignment(horizontalBias = 0f, verticalBias = -0.2f)

/** Quanto o véu sobe acima do texto até desaparecer. */
private val VeilFade = 88.dp

/**
 * Capa de uma viagem. Sem foto, ou enquanto ela se carrega, é o gradiente que faz de capa. O texto por
 * cima usa a cor que se lê em cada caso, mas numa foto precisa também do [photoVeil].
 */
@Composable
fun TripCover(
    shape: Shape,
    height: Dp,
    modifier: Modifier = Modifier,
    photo: Photo? = null,
    /** Só quando a foto diz alguma coisa que não está escrita ao lado. */
    photoDescription: String? = null,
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
        if (photo != null) {
            val photos = rememberPhotoStore()
            AsyncImage(
                // Ao apagar a viagem, o ficheiro sai antes de o ecrã acabar de fechar, e a capa não pode piscar.
                model = remember(photo) { photos.pathOf(photo) },
                contentDescription = photoDescription,
                modifier = Modifier.matchParentSize(),
                alignment = CoverAlignment,
                contentScale = ContentScale.Crop,
            )
        }
        CompositionLocalProvider(
            LocalContentColor provides if (photo == null) gradient.onGradient else Color.White,
            content = { content() },
        )
    }
}

/**
 * Véu escuro por trás do texto de uma foto, para ele se ler mesmo numa foto clara. Vai no texto e não na
 * capa: com a letra grande o texto sobe, e o véu sobe com ele.
 */
fun Modifier.photoVeil(): Modifier = drawBehind {
    val fade = VeilFade.toPx()
    val total = size.height + fade
    drawRect(
        brush = Brush.verticalGradient(
            0f to PhotoVeil.copy(alpha = 0f),
            // Começa devagar, para não se ver uma linha numa foto clara.
            fade * 0.45f / total to PhotoVeil.copy(alpha = VEIL_AT_TEXT * 0.28f),
            fade / total to PhotoVeil.copy(alpha = VEIL_AT_TEXT),
            1f to PhotoVeil.copy(alpha = VEIL_AT_BOTTOM),
            startY = -fade,
            endY = size.height,
        ),
        topLeft = Offset(0f, -fade),
        size = Size(size.width, total),
    )
}

/** Etiqueta numa capa: "A decorrer", "Próxima viagem", "A preparar a foto…". */
@Composable
fun TripChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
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

/**
 * Linha dos Termos e da Privacidade.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.welcome_privacy
import com.ipca.travelmemories.resources.welcome_terms
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Os Termos e a Privacidade ainda não têm página: por agora são só texto realçado. */
@Composable
fun LegalLine(sentence: StringResource, modifier: Modifier = Modifier) {
    val terms = stringResource(Res.string.welcome_terms)
    val privacy = stringResource(Res.string.welcome_privacy)
    val text = stringResource(sentence, terms, privacy)
    val strong = SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    Text(
        text = buildAnnotatedString {
            append(text)
            listOf(terms, privacy).forEach { word ->
                val start = text.indexOf(word)
                if (start >= 0) addStyle(strong, start, start + word.length)
            }
        },
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

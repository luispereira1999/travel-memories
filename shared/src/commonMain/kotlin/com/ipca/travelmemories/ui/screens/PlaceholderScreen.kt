/**
 * Ecrã provisório, para os que ainda não têm o aspeto final.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.placeholder_body
import com.ipca.travelmemories.ui.components.ExitButton
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.ScreenLayout
import com.ipca.travelmemories.ui.components.ScreenTitle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Ecrã provisório, só para a navegação. Desaparece quando o último ecrã tiver o aspeto final. */
@Composable
fun PlaceholderScreen(
    title: StringResource,
    exit: HeaderExit,
    onExit: () -> Unit,
) {
    ScreenLayout {
        ExitButton(exit, onExit)
        ScreenTitle(stringResource(title))
        Text(
            text = stringResource(Res.string.placeholder_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

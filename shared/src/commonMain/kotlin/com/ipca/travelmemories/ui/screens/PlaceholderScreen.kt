/**
 * Ecrã provisório, para os que ainda não têm o aspeto final.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.placeholder_body
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.ButtonKind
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
    action: StringResource? = null,
    actionKind: ButtonKind = ButtonKind.Primary,
    onAction: () -> Unit = {},
) {
    ScreenLayout {
        ExitButton(exit, onExit)
        ScreenTitle(stringResource(title))
        Text(
            text = stringResource(Res.string.placeholder_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (action != null) {
            AppButton(stringResource(action), onAction, Modifier.fillMaxWidth(), actionKind)
        }
    }
}

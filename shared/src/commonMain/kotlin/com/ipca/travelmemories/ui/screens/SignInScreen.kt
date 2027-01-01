/**
 * Ecrã "Entrar com email".
 * A foto de baixo ainda não existe. No lugar dela está uma cor lisa, como no ecrã de entrada.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.access.AccessField
import com.ipca.travelmemories.access.AccessInput
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.access_email
import com.ipca.travelmemories.resources.access_password
import com.ipca.travelmemories.resources.sign_in_forgot
import com.ipca.travelmemories.resources.sign_in_no_account
import com.ipca.travelmemories.resources.sign_in_sending
import com.ipca.travelmemories.resources.sign_in_submit
import com.ipca.travelmemories.resources.sign_in_title
import com.ipca.travelmemories.resources.sign_up_title
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppPasswordField
import com.ipca.travelmemories.ui.components.FullHeightLayout
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.ScreenHeader
import org.jetbrains.compose.resources.stringResource

private val PhotoHeight = 290.dp

/** Com menos altura do que isto, a foto já não se percebe, e não aparece. */
private val MinPhotoHeight = 120.dp

@Composable
fun SignInScreen(
    model: AccessViewModel,
    onBack: () -> Unit,
    onSignedIn: () -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onCreateAccount: () -> Unit,
) {
    val email = rememberTextFieldState()
    val now = AccessInput(email = email.text.toString(), password = model.password.text.toString())
    val focus = remember { mapOf(AccessField.Email to FocusRequester(), AccessField.Password to FocusRequester()) }
    val focusManager = LocalFocusManager.current
    AccessEffects(model, focus, onSignedIn)

    fun submit() {
        focusManager.clearFocus()
        model.submit(email = email.text.toString())
    }

    FullHeightLayout {
        Column(
            modifier = Modifier.safeDrawingPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ScreenHeader(HeaderExit.Back, onBack, stringResource(Res.string.sign_in_title))
            AccessOffline(model)
            EmailField(
                state = email,
                label = stringResource(Res.string.access_email),
                error = model.errorAt(AccessField.Email, now),
                modifier = Modifier.focusRequester(focus.getValue(AccessField.Email)),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AppPasswordField(
                    state = model.password,
                    label = stringResource(Res.string.access_password),
                    modifier = Modifier.focusRequester(focus.getValue(AccessField.Password)),
                    error = model.errorAt(AccessField.Password, now),
                    onKeyboardAction = { submit() },
                )
                TextButton(
                    onClick = { onForgotPassword(now.email) },
                    modifier = Modifier.heightIn(min = 48.dp),
                    // Cantos pequenos: com letra grande o texto ocupa duas linhas, e os redondos cortavam-no.
                    shape = MaterialTheme.shapes.extraSmall,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.sign_in_forgot),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
            AccessNotice(model)
            AppButton(
                text = stringResource(if (model.sending) Res.string.sign_in_sending else Res.string.sign_in_submit),
                onClick = ::submit,
                modifier = Modifier.fillMaxWidth(),
                busy = model.sending,
            )
            AccessSwitchRow(
                question = stringResource(Res.string.sign_in_no_account),
                action = stringResource(Res.string.sign_up_title),
                onClick = onCreateAccount,
            )
        }
        // A foto fica com a altura que sobra, para nunca tapar o formulário.
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
            if (maxHeight >= MinPhotoHeight) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(minOf(maxHeight, PhotoHeight))
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                        ),
                )
            }
        }
    }
}

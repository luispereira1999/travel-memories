/**
 * Ecrã "Recuperar acesso", que pede o email da conta.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.access.AccessField
import com.ipca.travelmemories.access.AccessInput
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.recover_body
import com.ipca.travelmemories.resources.recover_email
import com.ipca.travelmemories.resources.recover_sending
import com.ipca.travelmemories.resources.recover_submit
import com.ipca.travelmemories.resources.recover_title
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.ScreenHeader
import com.ipca.travelmemories.ui.components.ScreenLayout
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecoverScreen(
    model: AccessViewModel,
    initialEmail: String,
    onBack: () -> Unit,
    onSent: (email: String) -> Unit,
) {
    val email = rememberTextFieldState(initialEmail)
    val now = AccessInput(email = email.text.toString())
    val focus = remember { mapOf(AccessField.Email to FocusRequester()) }
    val focusManager = LocalFocusManager.current
    AccessEffects(model, focus, onSuccess = { onSent(now.email) })

    fun submit() {
        focusManager.clearFocus()
        model.submit(email = email.text.toString())
    }

    ScreenLayout(spacing = 22.dp) {
        ScreenHeader(
            exit = HeaderExit.Back,
            onExit = onBack,
            title = stringResource(Res.string.recover_title),
            body = stringResource(Res.string.recover_body),
        )
        AccessOffline(model)
        EmailField(
            state = email,
            label = stringResource(Res.string.recover_email),
            error = model.errorAt(AccessField.Email, now),
            modifier = Modifier.focusRequester(focus.getValue(AccessField.Email)),
            onDone = { submit() },
        )
        AccessNotice(model)
        AppButton(
            text = stringResource(if (model.sending) Res.string.recover_sending else Res.string.recover_submit),
            onClick = ::submit,
            modifier = Modifier.fillMaxWidth(),
            busy = model.sending,
        )
    }
}

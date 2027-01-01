/**
 * Ecrã "Criar conta".
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.access.AccessField
import com.ipca.travelmemories.access.AccessInput
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.access_email
import com.ipca.travelmemories.resources.access_password
import com.ipca.travelmemories.resources.sign_in_submit
import com.ipca.travelmemories.resources.sign_up_body
import com.ipca.travelmemories.resources.sign_up_has_account
import com.ipca.travelmemories.resources.sign_up_legal
import com.ipca.travelmemories.resources.sign_up_name
import com.ipca.travelmemories.resources.sign_up_password_hint
import com.ipca.travelmemories.resources.sign_up_sending
import com.ipca.travelmemories.resources.sign_up_title
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppPasswordField
import com.ipca.travelmemories.ui.components.AppTextField
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.LegalLine
import com.ipca.travelmemories.ui.components.ScreenHeader
import com.ipca.travelmemories.ui.components.ScreenLayout
import org.jetbrains.compose.resources.stringResource

/** Só se chega aqui a partir de "Entrar com email", por isso o botão "Entrar" é também voltar atrás. */
@Composable
fun SignUpScreen(model: AccessViewModel, onBack: () -> Unit, onSignedUp: () -> Unit) {
    val name = rememberTextFieldState()
    val email = rememberTextFieldState()
    val now = AccessInput(name.text.toString(), email.text.toString(), model.password.text.toString())
    val focus = remember { AccessField.entries.associateWith { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    AccessEffects(model, focus, onSignedUp)

    fun submit() {
        focusManager.clearFocus()
        model.submit(name.text.toString(), email.text.toString())
    }

    ScreenLayout(spacing = 22.dp) {
        ScreenHeader(
            exit = HeaderExit.Back,
            onExit = onBack,
            title = stringResource(Res.string.sign_up_title),
            body = stringResource(Res.string.sign_up_body),
        )
        AccessOffline(model)
        AppTextField(
            state = name,
            label = stringResource(Res.string.sign_up_name),
            modifier = Modifier.focusRequester(focus.getValue(AccessField.Name)),
            error = model.errorAt(AccessField.Name, now),
            contentType = ContentType.PersonFirstName,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
        )
        EmailField(
            state = email,
            label = stringResource(Res.string.access_email),
            error = model.errorAt(AccessField.Email, now),
            modifier = Modifier.focusRequester(focus.getValue(AccessField.Email)),
        )
        AppPasswordField(
            state = model.password,
            label = stringResource(Res.string.access_password),
            modifier = Modifier.focusRequester(focus.getValue(AccessField.Password)),
            hint = stringResource(Res.string.sign_up_password_hint),
            error = model.errorAt(AccessField.Password, now),
            contentType = ContentType.NewPassword,
            onKeyboardAction = { submit() },
        )
        AccessNotice(model)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton(
                text = stringResource(if (model.sending) Res.string.sign_up_sending else Res.string.sign_up_title),
                onClick = ::submit,
                modifier = Modifier.fillMaxWidth(),
                busy = model.sending,
            )
            LegalLine(Res.string.sign_up_legal, Modifier.padding(horizontal = 4.dp))
        }
        AccessSwitchRow(
            question = stringResource(Res.string.sign_up_has_account),
            action = stringResource(Res.string.sign_in_submit),
            onClick = onBack,
        )
    }
}

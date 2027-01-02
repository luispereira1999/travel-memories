/**
 * Ecrã "Mudar palavra-passe", que pede a atual e a nova.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.ipca.travelmemories.access.AccessField
import com.ipca.travelmemories.access.AccessInput
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.change_password_current
import com.ipca.travelmemories.resources.change_password_new
import com.ipca.travelmemories.resources.change_password_sending
import com.ipca.travelmemories.resources.profile_password
import com.ipca.travelmemories.resources.sign_in_forgot
import com.ipca.travelmemories.resources.sign_up_password_hint
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppPasswordField
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.ScreenHeader
import com.ipca.travelmemories.ui.components.ScreenLayout
import org.jetbrains.compose.resources.stringResource

/** Sair não pergunta nada: uma palavra-passe por mudar não é trabalho que se perca. */
@Composable
fun ChangePasswordScreen(
    model: AccessViewModel,
    onLeave: () -> Unit,
    onForgotPassword: () -> Unit,
    onChanged: () -> Unit,
) {
    val now = AccessInput(
        password = model.password.text.toString(),
        newPassword = model.newPassword.text.toString(),
    )
    val focus = remember { listOf(AccessField.Password, AccessField.NewPassword).associateWith { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    AccessEffects(model, focus, onSuccess = {
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        onChanged()
    })

    // Abre pronto a escrever. Ao rodar o telemóvel ou ao voltar aqui, o teclado não volta a abrir.
    var opened by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!opened) focus.getValue(AccessField.Password).requestFocus()
        opened = true
    }

    fun submit() {
        focusManager.clearFocus()
        model.submit()
    }

    fun leave() {
        // A meio do pedido não se sabia qual das duas ficou a valer.
        if (!model.sending) onLeave()
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = model.sending,
        onBackCompleted = ::leave,
    )

    ScreenLayout(spacing = 22.dp) {
        ScreenHeader(HeaderExit.Cancel, ::leave, stringResource(Res.string.profile_password))
        AccessOffline(model)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppPasswordField(
                state = model.password,
                label = stringResource(Res.string.change_password_current),
                modifier = Modifier.focusRequester(focus.getValue(AccessField.Password)),
                error = model.errorAt(AccessField.Password, now),
                imeAction = ImeAction.Next,
            )
            TextButton(
                onClick = onForgotPassword,
                modifier = Modifier.heightIn(min = 48.dp),
                enabled = !model.sending,
                // Cantos pequenos, como em "Entrar": com letra grande o texto ocupa duas linhas.
                shape = MaterialTheme.shapes.extraSmall,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.sign_in_forgot),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
        AppPasswordField(
            state = model.newPassword,
            label = stringResource(Res.string.change_password_new),
            modifier = Modifier.focusRequester(focus.getValue(AccessField.NewPassword)),
            hint = stringResource(Res.string.sign_up_password_hint),
            error = model.errorAt(AccessField.NewPassword, now),
            contentType = ContentType.NewPassword,
            onKeyboardAction = { submit() },
        )
        AccessNotice(model)
        AppButton(
            text = stringResource(if (model.sending) Res.string.change_password_sending else Res.string.profile_password),
            onClick = ::submit,
            modifier = Modifier.fillMaxWidth(),
            busy = model.sending,
        )
    }
}

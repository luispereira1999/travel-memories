/**
 * Ecrã "Editar nome e email". Com uma conta Google só se muda o nome.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.ipca.travelmemories.access.AccessField
import com.ipca.travelmemories.access.AccessForm
import com.ipca.travelmemories.access.AccessInput
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.access.Account
import com.ipca.travelmemories.access.SignInMethod
import com.ipca.travelmemories.access.editForm
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.access_email
import com.ipca.travelmemories.resources.delete_account_password
import com.ipca.travelmemories.resources.edit_account_email_hint
import com.ipca.travelmemories.resources.edit_account_google
import com.ipca.travelmemories.resources.edit_account_leave
import com.ipca.travelmemories.resources.edit_account_name
import com.ipca.travelmemories.resources.edit_account_sending
import com.ipca.travelmemories.resources.edit_trip_save
import com.ipca.travelmemories.resources.profile_edit
import com.ipca.travelmemories.resources.profile_edit_name
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppPasswordField
import com.ipca.travelmemories.ui.components.AppTextField
import com.ipca.travelmemories.ui.components.FieldLabel
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.ScreenHeader
import com.ipca.travelmemories.ui.components.ScreenLayout
import org.jetbrains.compose.resources.stringResource

private val FieldGap = 22.dp

@Composable
fun EditAccountScreen(
    model: AccessViewModel,
    account: Account,
    onLeave: () -> Unit,
    /** O nome ficou guardado e não há mais nada a fazer. */
    onSaved: (name: String) -> Unit,
    /** O nome ficou guardado e seguiu um link para o email novo. */
    onEmailSent: (name: String, email: String) -> Unit,
) {
    val name = rememberTextFieldState(account.name)
    val email = rememberTextFieldState(account.email)
    /** O que se enviou: enquanto o servidor responde, ainda se pode escrever nos campos. */
    var sentName by rememberSaveable { mutableStateOf("") }
    var sentEmail by rememberSaveable { mutableStateOf("") }
    /** O último email que já recebeu o link. Ao voltar aqui, já não está por guardar. */
    var confirmedEmail by rememberSaveable { mutableStateOf<String?>(null) }
    var leaving by rememberSaveable { mutableStateOf(false) }

    val now = AccessInput(name.text.toString(), email.text.toString(), model.password.text.toString())
    val form = editForm(account, now)
    val asksPassword = form == AccessForm.EditAccount
    val changed = now.name != account.name.trim() || (asksPassword && now.email != confirmedEmail)

    val focus = remember { AccessField.entries.associateWith { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    AccessEffects(
        model = model,
        // Sem o campo à vista não se lhe pode dar o foco.
        focus = focus.filterKeys { it != AccessField.Password || asksPassword },
        onSuccess = {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            if (sentEmail.isEmpty()) {
                onSaved(sentName)
            } else {
                confirmedEmail = sentEmail
                model.startOver()
                onEmailSent(sentName, sentEmail)
            }
        },
        // A conta ainda tem o email antigo: o telemóvel guardava a palavra-passe com o errado.
        savesPassword = false,
    )

    fun submit() {
        if (model.sending) return
        focusManager.clearFocus()
        if (!changed && !asksPassword) {
            onLeave()
            return
        }
        sentName = now.name
        sentEmail = if (asksPassword) now.email else ""
        model.submit(now.name, now.email, form)
    }

    fun leave() {
        // A meio do pedido não se sabia se tinha mudado ou não.
        if (model.sending) return
        focusManager.clearFocus()
        if (changed) leaving = true else onLeave()
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = changed || model.sending,
        onBackCompleted = ::leave,
    )

    ScreenLayout(spacing = FieldGap) {
        val isGoogle = account.method == SignInMethod.Google
        ScreenHeader(
            exit = HeaderExit.Cancel,
            onExit = ::leave,
            title = stringResource(if (isGoogle) Res.string.profile_edit_name else Res.string.profile_edit),
        )
        AccessOffline(model)
        AppTextField(
            state = name,
            label = stringResource(Res.string.edit_account_name),
            modifier = Modifier.focusRequester(focus.getValue(AccessField.Name)),
            error = model.errorAt(AccessField.Name, now),
            contentType = ContentType.PersonFirstName,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = if (isGoogle) ImeAction.Done else ImeAction.Next,
            ),
            onKeyboardAction = if (isGoogle) {
                { submit() }
            } else {
                null
            },
        )
        if (isGoogle) {
            GoogleEmail(account.email)
        } else {
            // O espaço do campo da palavra-passe vem com ele, para não ficar um vazio quando não está.
            Column {
                EmailField(
                    state = email,
                    label = stringResource(Res.string.access_email),
                    error = model.errorAt(AccessField.Email, now),
                    modifier = Modifier.focusRequester(focus.getValue(AccessField.Email)),
                    hint = if (asksPassword) stringResource(Res.string.edit_account_email_hint) else null,
                    onDone = if (asksPassword) {
                        null
                    } else {
                        { submit() }
                    },
                )
                AnimatedVisibility(asksPassword) {
                    AppPasswordField(
                        state = model.password,
                        label = stringResource(Res.string.delete_account_password),
                        modifier = Modifier
                            .padding(top = FieldGap)
                            .focusRequester(focus.getValue(AccessField.Password)),
                        error = model.errorAt(AccessField.Password, now),
                        onKeyboardAction = { submit() },
                    )
                }
            }
        }
        AccessNotice(model)
        AppButton(
            text = stringResource(if (model.sending) Res.string.edit_account_sending else Res.string.edit_trip_save),
            onClick = ::submit,
            modifier = Modifier.fillMaxWidth(),
            busy = model.sending,
        )
    }

    if (leaving) {
        LeaveSheet(
            onLeave = {
                leaving = false
                onLeave()
            },
            onStay = { leaving = false },
            body = stringResource(Res.string.edit_account_leave),
        )
    }
}

/** O email de uma conta Google, só para ler. */
@Composable
private fun GoogleEmail(email: String) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val inset = Modifier.padding(horizontal = 4.dp)
        FieldLabel(stringResource(Res.string.access_email))
        Text(
            text = email,
            modifier = inset,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Medium),
        )
        Text(
            text = stringResource(Res.string.edit_account_google),
            modifier = inset,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 15.sp),
        )
    }
}

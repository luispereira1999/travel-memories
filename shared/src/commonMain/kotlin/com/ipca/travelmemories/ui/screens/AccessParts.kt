/**
 * Peças comuns aos ecrãs de entrar, criar conta, recuperar o acesso, editar e apagar a conta.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.access.AccessFailure
import com.ipca.travelmemories.access.AccessField
import com.ipca.travelmemories.access.AccessInput
import com.ipca.travelmemories.access.AccessIssue
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.access_email_empty
import com.ipca.travelmemories.resources.access_email_in_use
import com.ipca.travelmemories.resources.access_email_invalid
import com.ipca.travelmemories.resources.access_name_empty
import com.ipca.travelmemories.resources.access_offline
import com.ipca.travelmemories.resources.access_password_empty
import com.ipca.travelmemories.resources.access_password_short
import com.ipca.travelmemories.resources.access_server_error
import com.ipca.travelmemories.resources.access_too_many_attempts
import com.ipca.travelmemories.resources.access_wrong_credentials
import com.ipca.travelmemories.resources.access_wrong_password
import com.ipca.travelmemories.ui.components.AppTextField
import com.ipca.travelmemories.ui.components.ErrorText
import com.ipca.travelmemories.ui.components.OfflineBanner
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val AccessIssue.message: StringResource
    get() = when (this) {
        AccessIssue.NameEmpty -> Res.string.access_name_empty
        AccessIssue.EmailEmpty -> Res.string.access_email_empty
        AccessIssue.EmailInvalid -> Res.string.access_email_invalid
        AccessIssue.EmailInUse -> Res.string.access_email_in_use
        AccessIssue.PasswordEmpty -> Res.string.access_password_empty
        AccessIssue.PasswordShort -> Res.string.access_password_short
        AccessIssue.WrongCredentials -> Res.string.access_wrong_credentials
        AccessIssue.WrongPassword -> Res.string.access_wrong_password
    }

/** Mensagem a mostrar por baixo de um campo, ou nada se já foi corrigido. */
@Composable
fun AccessViewModel.errorAt(field: AccessField, now: AccessInput): String? =
    attempt?.issueAt(field, now)?.let { stringResource(it.message) }

/** Ao falhar, vibra e leva a pessoa ao primeiro campo com erro. Ao correr bem, avança. */
@Composable
fun AccessEffects(
    model: AccessViewModel,
    focus: Map<AccessField, FocusRequester>,
    onSuccess: () -> Unit,
    /** Perguntar se quer guardar a palavra-passe. Não faz sentido depois de apagar a conta. */
    savesPassword: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    val autofill = LocalAutofillManager.current
    val currentOnSuccess by rememberUpdatedState(onSuccess)
    // As falhas de antes de rodar o telemóvel, ou de voltar a este ecrã, já foram avisadas.
    val alreadySeen = remember { model.rejections }

    LaunchedEffect(model.rejections) {
        if (model.rejections == alreadySeen) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        model.attempt?.firstWrongField?.let { focus[it]?.requestFocus() }
    }
    LaunchedEffect(model.succeeded) {
        if (!model.succeeded) return@LaunchedEffect
        // É isto que faz o telemóvel perguntar se quer guardar a palavra-passe.
        if (savesPassword) autofill?.commit() else autofill?.cancel()
        model.successHandled()
        currentOnSuccess()
    }
}

/** Aviso de sem internet, por baixo do título. */
@Composable
fun AccessOffline(model: AccessViewModel) {
    if (model.attempt?.failure != AccessFailure.Offline) return
    OfflineBanner(Modifier.broughtIntoView(), Res.string.access_offline)
}

/** O que falhou e não é de nenhum campo, por cima do botão. */
@Composable
fun AccessNotice(model: AccessViewModel) {
    val message = when (model.attempt?.failure) {
        AccessFailure.Server -> Res.string.access_server_error
        AccessFailure.TooManyAttempts -> Res.string.access_too_many_attempts
        else -> return
    }
    ErrorText(
        text = stringResource(message),
        modifier = Modifier.broughtIntoView().semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** Ao aparecer, desliza o ecrã até se ver. Conta com a letra grande, em que pode ficar fora dele. */
@Composable
private fun Modifier.broughtIntoView(): Modifier {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(requester) { requester.bringIntoView() }
    return bringIntoViewRequester(requester)
}

@Composable
fun EmailField(
    state: TextFieldState,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
    hint: String? = null,
    /** Último campo do formulário: a tecla do teclado envia-o em vez de passar ao seguinte. */
    onDone: KeyboardActionHandler? = null,
) {
    AppTextField(
        state = state,
        label = label,
        modifier = modifier,
        hint = hint,
        error = error,
        contentType = ContentType.Username + ContentType.EmailAddress,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Email,
            imeAction = if (onDone == null) ImeAction.Next else ImeAction.Done,
        ),
        onKeyboardAction = onDone,
    )
}

/** Pergunta e botão para quem está no formulário errado. Com letra grande, o botão passa para baixo. */
@Composable
fun AccessSwitchRow(question: String, action: String, onClick: () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = question,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onClick,
            modifier = Modifier.heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(action, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

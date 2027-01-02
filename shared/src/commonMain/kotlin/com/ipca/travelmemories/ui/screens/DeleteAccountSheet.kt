/**
 * Painel que pergunta antes de apagar a conta e pede a palavra-passe ou, a quem entrou com ele, o Google.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.ipca.travelmemories.access.SignInMethod
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.action_cancel
import com.ipca.travelmemories.resources.delete_account_drive
import com.ipca.travelmemories.resources.delete_account_gallery
import com.ipca.travelmemories.resources.delete_account_google
import com.ipca.travelmemories.resources.delete_account_loses
import com.ipca.travelmemories.resources.delete_account_password
import com.ipca.travelmemories.resources.delete_account_photos
import com.ipca.travelmemories.resources.delete_account_sending
import com.ipca.travelmemories.resources.delete_account_title
import com.ipca.travelmemories.resources.delete_account_trips
import com.ipca.travelmemories.resources.delete_trip_body
import com.ipca.travelmemories.resources.ic_check
import com.ipca.travelmemories.resources.ic_cloud
import com.ipca.travelmemories.resources.ic_phone
import com.ipca.travelmemories.resources.ic_pin
import com.ipca.travelmemories.resources.profile_delete
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppPasswordField
import com.ipca.travelmemories.ui.components.AppSheet
import com.ipca.travelmemories.ui.components.ButtonKind
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** O que desaparece com a conta, pela ordem em que se diz. */
internal enum class AccountLoss { Trips, Photos, DriveCopy }

/** Só o que existe mesmo. Uma conta ainda vazia não perde nada além dela. */
internal fun accountLosses(contents: AccountContents, hasDriveCopy: Boolean): List<AccountLoss> = buildList {
    if (contents.trips > 0) add(AccountLoss.Trips)
    if (contents.photos > 0) add(AccountLoss.Photos)
    if (hasDriveCopy) add(AccountLoss.DriveCopy)
}

@Composable
internal fun DeleteAccountSheet(
    method: SignInMethod,
    contents: AccountContents,
    hasDriveCopy: Boolean,
    model: AccessViewModel,
    onDeleted: () -> Unit,
    onDismiss: () -> Unit,
) {
    val losses = accountLosses(contents, hasDriveCopy)
    val password = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val margin = Modifier.padding(horizontal = 20.dp)
    AccessEffects(model, mapOf(AccessField.Password to password), onDeleted, savesPassword = false)

    fun submit() {
        focusManager.clearFocus()
        model.submit()
    }

    AppSheet(
        title = stringResource(Res.string.delete_account_title),
        body = stringResource(if (losses.isEmpty()) Res.string.delete_trip_body else Res.string.delete_account_loses),
        onDismiss = onDismiss,
        modifier = Modifier.imePadding().verticalScroll(rememberScrollState()),
        dismissible = !model.sending,
    ) { close ->
        if (losses.isNotEmpty()) LossLines(losses, contents)
        Column(margin, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AccessOffline(model)
            when (method) {
                SignInMethod.Email -> AppPasswordField(
                    state = model.password,
                    label = stringResource(Res.string.delete_account_password),
                    modifier = Modifier.focusRequester(password),
                    error = model.errorAt(AccessField.Password, AccessInput(password = model.password.text.toString())),
                    onKeyboardAction = { submit() },
                )

                SignInMethod.Google -> Text(
                    text = stringResource(Res.string.delete_account_google),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            AccessNotice(model)
        }
        Column(margin, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton(
                text = stringResource(if (model.sending) Res.string.delete_account_sending else Res.string.profile_delete),
                onClick = ::submit,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.Danger,
                busy = model.sending,
            )
            AppButton(
                text = stringResource(Res.string.action_cancel),
                onClick = close,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.Secondary,
                enabled = !model.sending,
            )
        }
    }
}

@Composable
private fun LossLines(losses: List<AccountLoss>, contents: AccountContents) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        losses.forEach { loss ->
            when (loss) {
                AccountLoss.Trips -> ContentLine(
                    icon = Res.drawable.ic_pin,
                    text = pluralStringResource(Res.plurals.delete_account_trips, contents.trips, contents.trips),
                    iconColor = colors.error,
                )

                AccountLoss.Photos ->
                    ContentLine(Res.drawable.ic_phone, stringResource(Res.string.delete_account_photos), colors.error)

                AccountLoss.DriveCopy ->
                    ContentLine(Res.drawable.ic_cloud, stringResource(Res.string.delete_account_drive), colors.error)
            }
        }
        if (AccountLoss.Photos in losses || AccountLoss.DriveCopy in losses) {
            ContentLine(Res.drawable.ic_check, stringResource(Res.string.delete_account_gallery), colors.primary)
        }
    }
}

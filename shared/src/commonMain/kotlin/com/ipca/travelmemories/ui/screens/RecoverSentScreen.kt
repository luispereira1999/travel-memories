/**
 * Ecrã "Vê o teu email", depois de pedir para recuperar o acesso.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_check
import com.ipca.travelmemories.resources.ic_mail
import com.ipca.travelmemories.resources.recover_sending
import com.ipca.travelmemories.resources.recover_sent_again
import com.ipca.travelmemories.resources.recover_sent_back
import com.ipca.travelmemories.resources.recover_sent_body
import com.ipca.travelmemories.resources.recover_sent_done
import com.ipca.travelmemories.resources.recover_sent_title
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.ExitButton
import com.ipca.travelmemories.ui.components.FullHeightLayout
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.ScreenTitle
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Tempo até se poder pedir outro email, para não encher a caixa de quem carrega várias vezes. */
private const val RESEND_PAUSE_MILLIS = 30_000L

@Composable
fun RecoverSentScreen(
    model: AccessViewModel,
    email: String,
    onBack: () -> Unit,
    onBackToSignIn: () -> Unit,
) {
    var sentAgain by rememberSaveable { mutableStateOf(false) }
    AccessEffects(model, focus = emptyMap(), onSuccess = { sentAgain = true })
    LaunchedEffect(sentAgain) {
        if (sentAgain) {
            delay(RESEND_PAUSE_MILLIS)
            sentAgain = false
        }
    }

    FullHeightLayout(
        // As barras do sistema ficam de fora da altura a repartir, para o texto ficar mesmo ao meio.
        modifier = Modifier.windowInsetsPadding(
            WindowInsets.safeDrawing,
        ),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
            ExitButton(HeaderExit.Back, onBack)
            AccessOffline(model)
        }
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MailBadge()
            ScreenTitle(stringResource(Res.string.recover_sent_title))
            Text(
                text = stringResource(Res.string.recover_sent_body, email),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AccessNotice(model)
            AppButton(
                text = stringResource(Res.string.recover_sent_back),
                onClick = onBackToSignIn,
                modifier = Modifier.fillMaxWidth(),
            )
            AppButton(
                text = stringResource(
                    when {
                        model.sending -> Res.string.recover_sending
                        sentAgain -> Res.string.recover_sent_done
                        else -> Res.string.recover_sent_again
                    },
                ),
                onClick = { model.submit(email = email) },
                modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                kind = ButtonKind.Secondary,
                busy = model.sending,
                enabled = !sentAgain,
                leading = if (sentAgain) {
                    { Icon(painterResource(Res.drawable.ic_check), contentDescription = null, Modifier.size(22.dp)) }
                } else {
                    null
                },
            )
        }
    }
}

/** Envelope sobre a forma de nove pontas do Material, como no design. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MailBadge() {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(104.dp)
            .background(colors.primaryContainer, MaterialShapes.Cookie9Sided.toShape()),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_mail),
            contentDescription = null,
            modifier = Modifier.size(46.dp),
            tint = colors.onPrimaryContainer,
        )
    }
}

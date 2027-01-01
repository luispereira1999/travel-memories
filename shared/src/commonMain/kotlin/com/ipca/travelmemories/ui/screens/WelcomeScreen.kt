package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.app_name_two_lines
import com.ipca.travelmemories.resources.welcome_body
import com.ipca.travelmemories.resources.welcome_email
import com.ipca.travelmemories.resources.welcome_google
import com.ipca.travelmemories.resources.welcome_title
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.ScreenLayout
import com.ipca.travelmemories.ui.components.ScreenTitle
import com.ipca.travelmemories.ui.theme.appNameStyle
import org.jetbrains.compose.resources.stringResource

/** Provisório: falta o céu ilustrado e o login. */
@Composable
fun WelcomeScreen(onContinueWithGoogle: () -> Unit, onContinueWithEmail: () -> Unit) {
    ScreenLayout {
        Spacer(Modifier.height(32.dp))
        Text(stringResource(Res.string.app_name_two_lines), style = appNameStyle())
        Spacer(Modifier.height(32.dp))
        ScreenTitle(stringResource(Res.string.welcome_title))
        Text(
            text = stringResource(Res.string.welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AppButton(stringResource(Res.string.welcome_google), onContinueWithGoogle, Modifier.fillMaxWidth())
        AppButton(
            text = stringResource(Res.string.welcome_email),
            onClick = onContinueWithEmail,
            modifier = Modifier.fillMaxWidth(),
            kind = ButtonKind.Secondary,
        )
    }
}

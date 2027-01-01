/**
 * Ecrã de entrada: continuar com Google ou com email.
 * A foto ainda não existe. No lugar dela está uma cor lisa, que se troca sem mexer no resto.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.app_name_two_lines
import com.ipca.travelmemories.resources.ic_google
import com.ipca.travelmemories.resources.ic_mail
import com.ipca.travelmemories.resources.welcome_body
import com.ipca.travelmemories.resources.welcome_email
import com.ipca.travelmemories.resources.welcome_google
import com.ipca.travelmemories.resources.welcome_legal
import com.ipca.travelmemories.resources.welcome_photos_note
import com.ipca.travelmemories.resources.welcome_title
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.LegalLine
import com.ipca.travelmemories.ui.components.WelcomeArt
import com.ipca.travelmemories.ui.theme.LocalAppStateColors
import com.ipca.travelmemories.ui.theme.appNameStyle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Proporção da foto de entrada: 412 de largura por 534 de altura, já com os cantos do painel. */
private const val HERO_RATIO = 412f / 534f
private const val SHEET_CORNER = 40

@Composable
fun WelcomeScreen(onContinueWithGoogle: () -> Unit, onContinueWithEmail: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ink = LocalAppStateColors.current.onHero
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(HERO_RATIO)
                .background(colors.primaryContainer),
        ) {
            WelcomeArt(ink, Modifier.fillMaxSize())
            Text(
                text = stringResource(Res.string.app_name_two_lines),
                modifier = Modifier.statusBarsPadding().padding(start = 28.dp, top = 36.dp),
                style = appNameStyle(),
                color = ink,
            )
            // Os cantos do painel de baixo, desenhados por cima da foto.
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(SHEET_CORNER.dp)
                    .background(
                        color = colors.background,
                        shape = RoundedCornerShape(topStart = SHEET_CORNER.dp, topEnd = SHEET_CORNER.dp),
                    ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background)
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(Res.string.welcome_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(Res.string.welcome_body),
                modifier = Modifier.padding(bottom = 10.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
            AppButton(
                text = stringResource(Res.string.welcome_google),
                onClick = onContinueWithGoogle,
                modifier = Modifier.fillMaxWidth(),
                leading = { GoogleMark() },
            )
            AppButton(
                text = stringResource(Res.string.welcome_email),
                onClick = onContinueWithEmail,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.Secondary,
                leading = {
                    Icon(painterResource(Res.drawable.ic_mail), contentDescription = null, Modifier.size(22.dp))
                },
            )
            Text(
                text = stringResource(Res.string.welcome_photos_note),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            LegalLine(Res.string.welcome_legal)
        }
    }
}

/** O "G" da Google pede fundo branco, nos dois temas, para se ver as cores da marca. */
@Composable
private fun GoogleMark() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(5.dp),
    ) {
        Image(painterResource(Res.drawable.ic_google), contentDescription = null, Modifier.size(22.dp))
    }
}

/**
 * Aviso de que não há internet.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_wifi_off
import com.ipca.travelmemories.resources.trips_offline
import com.ipca.travelmemories.ui.theme.LocalAppStateColors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Aviso discreto de que não há internet. De origem, diz que o envio fica para depois. */
@Composable
fun OfflineBanner(modifier: Modifier = Modifier, message: StringResource = Res.string.trips_offline) {
    val colors = LocalAppStateColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(colors.offlineContainer)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_wifi_off),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = colors.onOfflineContainer,
        )
        Text(
            text = stringResource(message),
            color = colors.onOfflineContainer,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

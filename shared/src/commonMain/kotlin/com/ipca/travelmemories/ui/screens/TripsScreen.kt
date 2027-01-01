package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_person
import com.ipca.travelmemories.resources.trips_empty_body
import com.ipca.travelmemories.resources.trips_empty_create
import com.ipca.travelmemories.resources.trips_empty_title
import com.ipca.travelmemories.resources.trips_open_profile
import com.ipca.travelmemories.resources.trips_open_sample
import com.ipca.travelmemories.resources.trips_title
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.RoundIconButton
import com.ipca.travelmemories.ui.components.ScreenLayout
import com.ipca.travelmemories.ui.components.TitleRow
import com.ipca.travelmemories.ui.theme.LocalAppGradient
import org.jetbrains.compose.resources.stringResource

/** Provisório: mostra sempre o estado sem viagens, com um atalho para uma viagem de exemplo. */
@Composable
fun TripsScreen(onOpenProfile: () -> Unit, onCreateTrip: () -> Unit, onOpenTrip: () -> Unit) {
    ScreenLayout {
        TitleRow(stringResource(Res.string.trips_title)) {
            RoundIconButton(Res.drawable.ic_person, Res.string.trips_open_profile, onOpenProfile)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(LocalAppGradient.current.brush)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(Res.string.trips_empty_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(stringResource(Res.string.trips_empty_body), style = MaterialTheme.typography.bodyLarge)
            AppButton(
                text = stringResource(Res.string.trips_empty_create),
                onClick = onCreateTrip,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.Create,
            )
        }
        AppButton(
            text = stringResource(Res.string.trips_open_sample),
            onClick = onOpenTrip,
            modifier = Modifier.fillMaxWidth(),
            kind = ButtonKind.Secondary,
        )
    }
}

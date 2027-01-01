package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Provisório, até haver Firestore: os dados de exemplo do design e uma fila de botões para ver cada
// estado no telemóvel, que é a única forma de lá chegar sem dados. Quando os dados reais chegarem,
// este ficheiro sai inteiro e o AppNavigation passa a chamar o TripsScreen diretamente.

/** Mostra a fila de botões dos estados. */
private const val SHOW_STATE_SWITCH = true

private const val SAMPLE_TRIP_ID = "exemplo"

private val SampleItaly = TripHighlight(
    id = SAMPLE_TRIP_ID,
    destination = "Itália",
    subtitle = "Roma, Nápoles e Amalfi",
    stage = TripStage.InProgress(day = 4, days = 9),
)

private val SampleJapan = TripHighlight(
    id = SAMPLE_TRIP_ID,
    destination = "Japão",
    subtitle = "Tóquio e Quioto · 3 a 16 abr",
    stage = TripStage.Upcoming(daysAway = 12),
)

private val SamplePast = listOf(
    PastTrip(SAMPLE_TRIP_ID, "Islândia", "fevereiro de 2026"),
    PastTrip(SAMPLE_TRIP_ID, "Marrocos", "maio de 2025"),
    PastTrip(SAMPLE_TRIP_ID, "Açores", "julho de 2024"),
)

/** Dez viagens, para ver a grelha comprida. */
private val SampleManyPast = SamplePast + listOf(
    PastTrip(SAMPLE_TRIP_ID, "Noruega", "março de 2024"),
    PastTrip(SAMPLE_TRIP_ID, "Peru", "setembro de 2023"),
    PastTrip(SAMPLE_TRIP_ID, "Grécia", "junho de 2023"),
    PastTrip(SAMPLE_TRIP_ID, "Escócia", "outubro de 2022"),
    PastTrip(SAMPLE_TRIP_ID, "Vietname", "abril de 2022"),
    PastTrip(SAMPLE_TRIP_ID, "Madeira", "agosto de 2021"),
    PastTrip(SAMPLE_TRIP_ID, "Cabo Verde", "dezembro de 2019"),
)

private enum class SampleCase(val label: String, val state: TripsState, val offline: Boolean = false) {
    InProgress("A decorrer", TripsState.Ready(SampleItaly, SamplePast)),
    Upcoming("Próxima", TripsState.Ready(SampleJapan, SamplePast)),
    Many("Muitas", TripsState.Ready(highlight = null, past = SampleManyPast)),
    NoTrips("Sem viagens", TripsState.Empty),
    Loading("A carregar", TripsState.Loading),
    Offline("Sem internet", TripsState.Ready(SampleItaly, SamplePast), offline = true),
}

@Composable
fun SampleTripsScreen(
    onOpenProfile: () -> Unit,
    onCreateTrip: () -> Unit,
    onOpenTrip: (String) -> Unit,
) {
    var case by remember { mutableStateOf(SampleCase.InProgress) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        if (SHOW_STATE_SWITCH) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SampleCase.entries.forEach { option ->
                    FilterChip(
                        selected = option == case,
                        onClick = { case = option },
                        label = { Text(option.label) },
                    )
                }
            }
        }
        TripsScreen(
            state = case.state,
            profileInitial = "L",
            onOpenProfile = onOpenProfile,
            onCreateTrip = onCreateTrip,
            onOpenTrip = onOpenTrip,
            modifier = Modifier.weight(1f),
            offline = case.offline,
        )
    }
}

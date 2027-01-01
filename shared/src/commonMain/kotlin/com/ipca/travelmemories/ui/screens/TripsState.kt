/**
 * O que o ecrã das viagens pode ter para mostrar.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripsOverview
import com.ipca.travelmemories.trips.tripsOverview
import kotlinx.datetime.LocalDate

/** O que o ecrã das viagens tem para mostrar. */
sealed interface TripsState {
    /** Só na primeira abertura num telemóvel novo, e só se demorar mais de 300 ms. */
    data object Loading : TripsState

    /** Ainda não há nenhuma viagem. */
    data object Empty : TripsState

    /** Há viagens. O design não trata do caso de só haver viagens passadas: aí mostra-se só a grelha. */
    data class Ready(val trips: TripsOverview) : TripsState
}

fun tripsState(trips: List<Trip>, today: LocalDate): TripsState =
    if (trips.isEmpty()) TripsState.Empty else TripsState.Ready(tripsOverview(trips, today))

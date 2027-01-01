/**
 * O que o ecrã das viagens pode ter para mostrar.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

/** O que o ecrã das viagens tem para mostrar. */
sealed interface TripsState {
    /** Só na primeira abertura num telemóvel novo, e só se demorar mais de 300 ms. */
    data object Loading : TripsState

    /** Ainda não há nenhuma viagem. */
    data object Empty : TripsState

    /**
     * Há viagens. No lugar grande fica a que está a decorrer; sem nenhuma a decorrer, fica a
     * próxima. O design não trata do caso de só haver viagens passadas: aí mostra-se só a grelha.
     */
    data class Ready(val highlight: TripHighlight?, val past: List<PastTrip>) : TripsState
}

/** A viagem do lugar grande. */
data class TripHighlight(
    val id: String,
    val destination: String,
    val subtitle: String,
    val stage: TripStage,
)

sealed interface TripStage {
    data class InProgress(val day: Int, val days: Int) : TripStage
    data class Upcoming(val daysAway: Int) : TripStage
}

data class PastTrip(val id: String, val name: String, val period: String)

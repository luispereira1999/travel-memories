/**
 * Onde se guardam as viagens. Por agora só em memória: perdem-se ao fechar a app.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.trips

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface TripStore {
    val trips: StateFlow<List<Trip>>

    /** Guarda logo no telemóvel, com ou sem internet. */
    fun add(trip: Trip)
}

/** Provisório: sai quando houver Firestore. */
class MemoryTripStore : TripStore {
    private val saved = MutableStateFlow(emptyList<Trip>())
    override val trips = saved.asStateFlow()

    override fun add(trip: Trip) = saved.update { it + trip }
}

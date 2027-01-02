/**
 * Remover uma foto com tempo para anular: sai logo da viagem, e a cópia só se apaga depois.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ipca.travelmemories.trips.RemovedPhoto
import com.ipca.travelmemories.trips.TripStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Quanto tempo fica o "Anular". O sistema pode pedir mais, para quem precisa de mais tempo para ler. */
const val UNDO_MILLIS = 8_000L

class PhotoRemoval(private val store: TripStore, private val photos: PhotoStore) : ViewModel() {
    /** A que ainda dá para anular. */
    var pending by mutableStateOf<RemovedPhoto?>(null)
        private set

    private var wait: Job? = null

    /** Remover outra antes do tempo acaba com o "Anular" da primeira. */
    fun remove(tripId: String, fileName: String, undoMillis: Long = UNDO_MILLIS) {
        val removed = store.removePhoto(tripId, fileName) ?: return
        finish()
        pending = removed
        wait = viewModelScope.launch {
            delay(undoMillis)
            finish()
        }
    }

    fun undo() {
        val removed = pending ?: return
        // Se a viagem foi apagada entretanto, a cópia já não serve para nada.
        if (store.putBack(removed)) {
            wait?.cancel()
            pending = null
        } else {
            finish()
        }
    }

    private fun finish() {
        wait?.cancel()
        pending?.let { photos.delete(it.photo) }
        pending = null
    }

    override fun onCleared() = finish()
}

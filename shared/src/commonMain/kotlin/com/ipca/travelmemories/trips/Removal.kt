/**
 * Remover uma foto, uma despesa ou um texto com tempo para anular: sai logo da viagem, e a cópia da foto só se apaga depois.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ipca.travelmemories.photos.PhotoStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Quanto tempo fica o "Anular". O sistema pode pedir mais, para quem precisa de mais tempo para ler. */
const val UNDO_MILLIS = 8_000L

class Removal(private val store: TripStore, private val photos: PhotoStore) : ViewModel() {
    /** O que ainda dá para anular. */
    var pending by mutableStateOf<Removed?>(null)
        private set

    private var wait: Job? = null

    fun removePhoto(tripId: String, fileName: String, undoMillis: Long = UNDO_MILLIS) =
        hold(store.removePhoto(tripId, fileName), undoMillis)

    fun removeExpense(tripId: String, expenseId: String, undoMillis: Long = UNDO_MILLIS) =
        hold(store.removeExpense(tripId, expenseId), undoMillis)

    fun removeText(tripId: String, date: LocalDate, undoMillis: Long = UNDO_MILLIS) =
        hold(store.removeText(tripId, date), undoMillis)

    /** Remover outra coisa antes do tempo acaba com o "Anular" da primeira. */
    private fun hold(removed: Removed?, undoMillis: Long) {
        if (removed == null) return
        finish()
        pending = removed
        wait = viewModelScope.launch {
            delay(undoMillis)
            finish()
        }
    }

    fun undo() {
        val removed = pending ?: return
        // Se a viagem foi apagada entretanto, a cópia de uma foto já não serve para nada.
        if (store.putBack(removed)) {
            wait?.cancel()
            pending = null
        } else {
            finish()
        }
    }

    private fun finish() {
        wait?.cancel()
        (pending as? RemovedPhoto)?.let { photos.delete(it.photo) }
        pending = null
    }

    override fun onCleared() = finish()
}

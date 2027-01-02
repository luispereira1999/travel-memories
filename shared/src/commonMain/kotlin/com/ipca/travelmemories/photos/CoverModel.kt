/**
 * A foto de capa enquanto se preenche uma viagem. A cópia continua mesmo que se rode o telemóvel.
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
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** O que se diz por baixo da capa. */
enum class CoverNotice {
    PhotoUnusable,
    CameraUnavailable,

    /** A foto ficou na app, mas não na galeria. Não impede nada. */
    NotInGallery;

    val isError: Boolean get() = this != NotInGallery
}

class CoverModel(
    private val photos: PhotoStore,
    restored: Photo?,
    /**
     * A capa que a viagem já tem, ao editar. Não se apaga aqui, porque a pessoa ainda pode sair sem guardar: ver
     * o "updateTrip". Se o ficheiro faltar neste telemóvel, continua a ser a capa.
     */
    private val saved: Photo? = null,
) : ViewModel() {
    /** A temporária pode ter desaparecido entretanto: o sistema limpa essa pasta quando precisa de espaço. */
    var photo by mutableStateOf(restored?.takeIf { it.isSaved || photos.pathOf(it) != null })
        private set

    var preparing by mutableStateOf(false)
        private set

    var notice by mutableStateOf<CoverNotice?>(null)
        private set

    private val Photo.isSaved: Boolean get() = fileName == saved?.fileName

    private var latest = 0
    private var finished = false

    /** A foto anterior fica à vista até a nova estar pronta, e volta a valer se a nova falhar. */
    fun choose(source: PhotoSource) {
        val turn = ++latest
        preparing = true
        notice = null
        viewModelScope.launch {
            // Não se interrompe ao sair do ecrã: a foto tirada ainda tem de chegar à galeria, e só no fim
            // se sabe que cópia há para apagar.
            withContext(NonCancellable) {
                val imported = photos.import(source)
                if (finished || turn != latest) {
                    imported?.let { photos.delete(it.photo) }
                    return@withContext
                }
                preparing = false
                if (imported == null) {
                    notice = CoverNotice.PhotoUnusable
                } else {
                    discard()
                    photo = imported.photo
                    notice = CoverNotice.NotInGallery.takeIf { !imported.inGallery }
                }
            }
        }
    }

    fun pickerFailed(failure: PickerFailure) {
        notice = when (failure) {
            PickerFailure.Gallery -> CoverNotice.PhotoUnusable
            PickerFailure.Camera -> CoverNotice.CameraUnavailable
        }
    }

    fun remove() {
        latest++
        preparing = false
        notice = null
        discard()
        photo = null
    }

    private fun discard() {
        photo?.takeUnless { it.isSaved }?.let(photos::delete)
    }

    /** Guarda a capa com a viagem. Devolve falso, com o aviso à vista, se a cópia tiver desaparecido. */
    fun keep(): Boolean {
        val current = photo
        if (current != null && !current.isSaved && !photos.keep(current)) {
            photo = null
            notice = CoverNotice.PhotoUnusable
            return false
        }
        finished = true
        return true
    }

    /** Ao sair do ecrã sem guardar a viagem, a cópia nova não fica esquecida. */
    override fun onCleared() {
        if (!finished) discard()
        finished = true
    }
}

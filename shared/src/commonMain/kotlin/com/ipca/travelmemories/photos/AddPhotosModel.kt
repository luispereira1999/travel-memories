/**
 * As fotos que se estão a juntar a uma viagem, cada uma já no seu dia. As cópias continuam mesmo que se
 * rode o telemóvel, e nenhuma fica na viagem antes do "save".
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

/** Uma foto escolhida, já copiada mas ainda por guardar. */
data class NewPhoto(
    /** De onde veio, para a mesma foto não entrar duas vezes. */
    val source: String,
    val photo: Photo,
    /** Nulo enquanto a pessoa não disser: a foto não tem data ou é de fora da viagem. */
    val day: LocalDate?,
    val inGallery: Boolean = true,
)

/** O que correu mal ao juntar. */
sealed interface AddPhotosNotice {
    data class Unusable(val count: Int) : AddPhotosNotice
    data object CameraUnavailable : AddPhotosNotice
}

/** Os dias de uma viagem, para arrumar as fotos neles. */
data class PhotoDays(
    val first: LocalDate,
    val last: LocalDate,
    /** O dia que estava à vista na viagem. */
    val shown: LocalDate,
) {
    operator fun contains(day: LocalDate): Boolean = day in first..last
}

/**
 * O dia em que a foto entra. Uma tirada na app é de agora, mesmo que a viagem já tenha acabado: fica no
 * dia que a pessoa estava a ver.
 */
fun dayForPhoto(photo: Photo, fromCamera: Boolean, days: PhotoDays, today: LocalDate): LocalDate? =
    if (fromCamera) {
        today.takeIf { it in days } ?: days.shown
    } else {
        photo.takenAt?.date?.takeIf { it in days }
    }

/** Pela hora a que foram tiradas. As que não a têm ficam no fim, pela ordem em que entraram. */
fun List<Photo>.byTime(): List<Photo> = sortedWith(compareBy(nullsLast()) { it.takenAt })

class AddPhotosModel(
    private val photos: PhotoStore,
    private val days: PhotoDays,
    restored: List<NewPhoto> = emptyList(),
    /** Quantas estavam a meio da cópia quando o sistema fechou a app. Essas perderam-se. */
    interrupted: Int = 0,
) : ViewModel() {
    /** As que estão prontas, pela ordem em que ficaram. */
    var ready by mutableStateOf(restored.filter { photos.pathOf(it.photo) != null })
        private set

    /** De onde vêm as que ainda se estão a copiar. */
    private var waiting by mutableStateOf(emptyList<String>())

    /** As temporárias podem ter desaparecido entretanto: o sistema limpa essa pasta quando precisa de espaço. */
    var notice by mutableStateOf<AddPhotosNotice?>(
        (restored.size - ready.size + interrupted).takeIf { it > 0 }?.let(AddPhotosNotice::Unusable),
    )
        private set

    val waitingCount: Int get() = waiting.size
    val total: Int get() = ready.size + waiting.size
    val undated: List<NewPhoto> get() = ready.filter { it.day == null }

    /** Uma de cada vez: cada original ocupa muita memória enquanto se copia. */
    private val turn = Mutex()
    private var finished = false

    fun add(sources: List<PhotoSource>, today: LocalDate) {
        val known = ready.map { it.source } + waiting
        val fresh = sources.distinctBy { it.uri }.filter { it.uri !in known }
        notice = null
        waiting = waiting + fresh.map { it.uri }
        viewModelScope.launch {
            // Não se interrompe ao sair do ecrã: uma foto tirada na app ainda tem de chegar à galeria.
            withContext(NonCancellable) {
                fresh.forEach { source -> turn.withLock { copy(source, today) } }
            }
        }
    }

    private suspend fun copy(source: PhotoSource, today: LocalDate) {
        if (finished && !source.fromCamera) return
        val imported = photos.import(source)
        if (finished) {
            imported?.let { photos.delete(it.photo) }
            return
        }
        waiting = waiting - source.uri
        if (imported == null) {
            val before = (notice as? AddPhotosNotice.Unusable)?.count ?: 0
            notice = AddPhotosNotice.Unusable(before + 1)
        } else {
            val day = dayForPhoto(imported.photo, source.fromCamera, days, today)
            ready = ready + NewPhoto(source.uri, imported.photo, day, imported.inGallery)
        }
    }

    fun pickerFailed(failure: PickerFailure) {
        notice = when (failure) {
            PickerFailure.Gallery -> AddPhotosNotice.Unusable(1)
            PickerFailure.Camera -> AddPhotosNotice.CameraUnavailable
        }
    }

    fun setDay(fileNames: Collection<String>, day: LocalDate) {
        ready = ready.map { if (it.photo.fileName in fileNames) it.copy(day = day) else it }
    }

    fun setCaption(fileName: String, caption: String) {
        ready = ready.map {
            if (it.photo.fileName == fileName) it.copy(photo = it.photo.copy(caption = caption)) else it
        }
    }

    /** A original continua na galeria, por isso sai logo. */
    fun remove(fileName: String) {
        val leaving = ready.firstOrNull { it.photo.fileName == fileName } ?: return
        ready = ready - leaving
        photos.delete(leaving.photo)
    }

    /**
     * Guarda as cópias e diz que fotos vão para cada dia. Devolve nulo, sem sair do ecrã, se faltar o dia
     * de alguma, se houver alguma por copiar ou se alguma cópia tiver desaparecido, e nesse caso avisa.
     */
    fun save(): Map<LocalDate, List<Photo>>? {
        if (finished || ready.isEmpty() || waiting.isNotEmpty() || undated.isNotEmpty()) return null
        val lost = ready.filterNot { photos.keep(it.photo) }
        if (lost.isNotEmpty()) {
            ready = ready - lost.toSet()
            notice = AddPhotosNotice.Unusable(lost.size)
            return null
        }
        finished = true
        return ready.groupBy({ checkNotNull(it.day) }) { it.photo.copy(caption = it.photo.caption.trim()) }
    }

    /** Ao sair do ecrã sem guardar, as cópias não ficam esquecidas. */
    override fun onCleared() {
        if (!finished) ready.forEach { photos.delete(it.photo) }
        finished = true
    }
}

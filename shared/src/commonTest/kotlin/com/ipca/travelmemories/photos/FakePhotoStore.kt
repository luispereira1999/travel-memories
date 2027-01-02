/**
 * Faz de conta que guarda fotos, para os testes.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import kotlinx.coroutines.CompletableDeferred
import kotlinx.datetime.LocalDateTime

/** Guarda só os nomes. Cada foto fica pronta quando o teste disser. */
internal class FakePhotoStore : PhotoStore {
    val drafts = mutableSetOf<String>()
    val kept = mutableSetOf<String>()
    val pending = mutableMapOf<String, CompletableDeferred<Boolean>>()
    val dates = mutableMapOf<String, LocalDateTime>()
    var inGallery = true

    override suspend fun import(source: PhotoSource): ImportedPhoto? {
        val works = pending.getOrPut(source.uri) { CompletableDeferred() }.await()
        if (!works) return null
        drafts += source.uri
        return ImportedPhoto(Photo(source.uri, dates[source.uri]), inGallery)
    }

    override fun keep(photo: Photo) =
        photo.fileName in kept || drafts.remove(photo.fileName).also { if (it) kept += photo.fileName }
    override fun delete(photo: Photo) {
        drafts -= photo.fileName
        kept -= photo.fileName
    }
    override fun deleteAllKept() = kept.clear()
    override fun deleteAll() {
        drafts.clear()
        kept.clear()
    }
    override fun pathOf(photo: Photo) = photo.fileName.takeIf { it in drafts || it in kept }

    fun finish(name: String, works: Boolean = true) =
        pending.getOrPut(name) { CompletableDeferred() }.complete(works)
}

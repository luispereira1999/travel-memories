/**
 * No iOS ainda não se escolhem nem guardam fotos: os botões não aparecem.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import androidx.compose.runtime.Composable

@Composable
actual fun rememberPhotoPicker(
    onPicked: (List<PhotoSource>) -> Unit,
    onFailed: (PickerFailure) -> Unit,
    maxPhotos: Int,
): PhotoPicker? = null

@Composable
actual fun rememberPhotoStore(): PhotoStore = NoPhotoStore

private object NoPhotoStore : PhotoStore {
    override suspend fun import(source: PhotoSource): ImportedPhoto? = null
    override fun keep(photo: Photo) = false
    override fun delete(photo: Photo) = Unit
    override fun deleteAllKept() = Unit
    override fun deleteAll() = Unit
    override fun pathOf(photo: Photo): String? = null
}

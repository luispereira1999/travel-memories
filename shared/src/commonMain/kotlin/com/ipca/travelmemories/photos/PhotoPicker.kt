/**
 * Abre a galeria e a câmara do telemóvel.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.photos

import androidx.compose.runtime.Composable

interface PhotoPicker {
    /** Falso num aparelho sem câmara. */
    val hasCamera: Boolean

    fun openGallery()

    fun openCamera()
}

enum class PickerFailure { Gallery, Camera }

/**
 * Quem desiste na galeria ou na câmara volta ao ecrã como estava, sem aviso nenhum.
 * É nulo onde ainda não há forma de escolher fotos.
 */
@Composable
expect fun rememberPhotoPicker(
    onPicked: (List<PhotoSource>) -> Unit,
    onFailed: (PickerFailure) -> Unit,
    /** Quantas fotos se podem escolher de uma vez na galeria. */
    maxPhotos: Int = 1,
): PhotoPicker?

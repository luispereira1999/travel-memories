/**
 * Abre no Android o seletor de fotos do sistema e a app de câmara.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

@Composable
actual fun rememberPhotoPicker(
    onPicked: (List<PhotoSource>) -> Unit,
    onFailed: (PickerFailure) -> Unit,
    maxPhotos: Int,
): PhotoPicker? {
    val context = LocalContext.current
    val picked by rememberUpdatedState(onPicked)
    val failed by rememberUpdatedState(onFailed)
    // Guarda-se para lá do ecrã: com a câmara aberta, o Android pode fechar esta app para ter memória.
    var awaited by rememberSaveable { mutableStateOf<String?>(null) }

    val gallery = rememberGallery(maxPhotos) { uris ->
        if (uris.isNotEmpty()) picked(uris.map { PhotoSource(it.toString(), fromCamera = false) })
    }
    val camera = rememberLauncherForActivityResult(TakePicture()) { taken ->
        val name = awaited ?: return@rememberLauncherForActivityResult
        awaited = null
        val file = cameraFile(context, name)
        if (taken) {
            picked(listOf(PhotoSource(Uri.fromFile(file).toString(), fromCamera = true)))
        } else {
            file.delete()
        }
    }

    fun takePhoto() {
        // Um segundo toque, enquanto a câmara abre, não a abre outra vez.
        if (awaited != null) return
        val name = "${UUID.randomUUID()}.jpg"
        val file = cameraFile(context, name)
        file.parentFile?.mkdirs()
        awaited = name
        try {
            camera.launch(FileProvider.getUriForFile(context, "${context.packageName}.photos", file))
        } catch (_: ActivityNotFoundException) {
            awaited = null
            failed(PickerFailure.Camera)
        }
    }

    // Recusar só impede a foto de ficar na galeria. Tirá-la para a viagem continua a dar.
    val permission = rememberLauncherForActivityResult(RequestPermission()) { takePhoto() }

    return remember(context, gallery, camera, permission) {
        object : PhotoPicker {
            override val hasCamera = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)

            override fun openGallery() = try {
                gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            } catch (_: ActivityNotFoundException) {
                failed(PickerFailure.Gallery)
            }

            override fun openCamera() =
                if (canWriteToGallery(context)) takePhoto() else permission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }
}

/** O seletor de várias fotos não aceita um máximo de uma, por isso são dois. */
@Composable
private fun rememberGallery(
    maxPhotos: Int,
    onResult: (List<Uri>) -> Unit,
): ManagedActivityResultLauncher<PickVisualMediaRequest, *> =
    if (maxPhotos == 1) {
        rememberLauncherForActivityResult(PickVisualMedia()) { onResult(listOfNotNull(it)) }
    } else {
        rememberLauncherForActivityResult(PickMultipleVisualMedia(maxPhotos), onResult)
    }

/** A pasta tem de ser a do res/xml/camera_paths.xml. */
internal fun cameraFolder(context: Context) = File(context.cacheDir, "camera")

private fun cameraFile(context: Context, name: String) = File(cameraFolder(context), name)

internal fun canWriteToGallery(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
        PackageManager.PERMISSION_GRANTED

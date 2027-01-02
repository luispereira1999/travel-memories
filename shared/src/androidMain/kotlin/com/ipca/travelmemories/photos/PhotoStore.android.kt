/**
 * Copia, endireita e guarda as fotos no Android.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.createBitmap
import androidx.core.net.toFile
import androidx.core.net.toUri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/** Álbum da galeria onde ficam as fotos tiradas na app. */
private const val ALBUM = "Travel Memories"

@Composable
actual fun rememberPhotoStore(): PhotoStore {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidPhotoStore(context) }
}

internal class AndroidPhotoStore(private val context: Context) : PhotoStore {
    // A pasta das definitivas está fora da cópia de segurança do sistema, nos dois ficheiros de res/xml.
    private val kept get() = File(context.filesDir, "photos")
    private val drafts get() = File(context.cacheDir, "photo-drafts")

    override suspend fun import(source: PhotoSource): ImportedPhoto? = withContext(Dispatchers.IO) {
        val uri = source.uri.toUri()
        // Primeiro a galeria: se a cópia falhar, a foto que a pessoa tirou não se perde.
        val inGallery = !source.fromCamera || addToGallery(uri.toFile())
        val photo = attempt { copy(uri) }
        // A de origem só se apaga quando há outra, na galeria ou na app.
        if (source.fromCamera && (inGallery || photo != null)) uri.toFile().delete()
        photo?.let { ImportedPhoto(it, inGallery) }
    }

    override fun keep(photo: Photo): Boolean {
        kept.mkdirs()
        val final = File(kept, photo.fileName)
        return final.exists() || File(drafts, photo.fileName).renameTo(final)
    }

    override fun addSample(photo: Photo, bytes: ByteArray) {
        kept.mkdirs()
        attempt { File(kept, photo.fileName).writeBytes(bytes) }
    }

    override fun delete(photo: Photo) {
        File(drafts, photo.fileName).delete()
        File(kept, photo.fileName).delete()
    }

    override fun deleteAllKept() {
        kept.deleteRecursively()
    }

    override fun deleteAll() {
        deleteAllKept()
        drafts.deleteRecursively()
        cameraFolder(context).deleteRecursively()
    }

    override fun pathOf(photo: Photo): String? =
        listOf(kept, drafts).map { File(it, photo.fileName) }.firstOrNull(File::exists)?.path

    private fun copy(uri: Uri): Photo? {
        val exif = attempt { open(uri).use(::ExifInterface) }
        val bitmap = straightened(uri, exif) ?: return null
        drafts.mkdirs()
        val file = File(drafts, "${UUID.randomUUID()}.jpg")
        val written = attempt {
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, PHOTO_QUALITY, it) }
        }
        bitmap.recycle()
        if (written != true) {
            file.delete()
            return null
        }
        val date = exif?.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
            ?: exif?.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED)
        return Photo(file.name, parseExifDate(date))
    }

    /** As câmaras gravam a foto deitada e dizem à parte para que lado é o topo. Aqui fica mesmo direita. */
    private fun straightened(uri: Uri, exif: ExifInterface?): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val options = BitmapFactory.Options().apply {
            inSampleSize = photoSampleSize(bounds.outWidth, bounds.outHeight)
        }
        val original = open(uri).use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val scale = photoScale(original.width, original.height)
        val turn = Matrix().apply {
            // O espelho tem de vir antes da rotação. Aparece nas fotos da câmara da frente.
            postScale(if (exif?.isFlipped == true) -scale else scale, scale)
            postRotate((exif?.rotationDegrees ?: 0).toFloat())
        }
        val area = RectF(0f, 0f, original.width.toFloat(), original.height.toFloat())
        turn.mapRect(area)
        turn.postTranslate(-area.left, -area.top)

        val straight = createBitmap(photoSide(area.width().toInt(), 1f), photoSide(area.height().toInt(), 1f))
        Canvas(straight).apply {
            // O JPEG não tem transparência: sem isto, o fundo de um PNG ficava preto.
            drawColor(Color.WHITE)
            drawBitmap(original, turn, Paint(Paint.FILTER_BITMAP_FLAG))
        }
        original.recycle()
        return straight
    }

    private fun open(uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri) ?: throw IOException("Foto sem conteúdo")

    private fun addToGallery(photo: File): Boolean {
        val name = "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT).format(Date())}.jpg"
        return attempt {
            when {
                photo.length() == 0L -> false
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> addToMediaStore(photo, name)
                canWriteToGallery(context) -> addToPicturesFolder(photo, name)
                else -> false
            }
        } == true
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun addToMediaStore(photo: File, name: String): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$ALBUM")
            // Enquanto se escreve, a galeria não a mostra.
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        val written = attempt {
            resolver.openOutputStream(uri)?.use { output -> photo.inputStream().use { it.copyTo(output) } }
        } != null
        if (written) {
            resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        } else {
            resolver.delete(uri, null, null)
        }
        return written
    }

    /** Até ao Android 9. */
    @Suppress("DEPRECATION")
    private fun addToPicturesFolder(photo: File, name: String): Boolean {
        val album = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), ALBUM)
        val copy = photo.copyTo(File(album, name))
        MediaScannerConnection.scanFile(context, arrayOf(copy.path), arrayOf("image/jpeg"), null)
        return true
    }
}

/**
 * Nulo se falhar. Uma foto pode estar estragada, vir de uma nuvem sem internet, não caber no telemóvel
 * ou ser grande de mais para a memória, e em nenhum destes casos a app pode fechar.
 */
private fun <T> attempt(block: () -> T): T? = try {
    block()
} catch (_: Exception) {
    null
} catch (_: OutOfMemoryError) {
    null
}

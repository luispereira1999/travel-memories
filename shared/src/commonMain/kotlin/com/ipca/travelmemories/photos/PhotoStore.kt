/**
 * Onde a app guarda as cópias das fotos.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import androidx.compose.runtime.Composable

/** Uma foto escolhida na galeria ou tirada agora, ainda por copiar. */
data class PhotoSource(val uri: String, val fromCamera: Boolean)

class ImportedPhoto(
    val photo: Photo,
    /** Falso só numa foto tirada na app que não ficou na galeria: a cópia é então a única que há. */
    val inGallery: Boolean,
)

/**
 * Uma cópia começa por ser temporária. Só fica na app com o "keep", quando a pessoa guarda a viagem ou
 * as fotos, para quem desiste a meio não deixar ficheiros esquecidos.
 */
interface PhotoStore {
    /**
     * Faz a cópia temporária, mais pequena, direita e sem a localização. Uma foto tirada na app vai
     * também para a galeria. Devolve nulo se não for possível ler a foto ou se não houver espaço.
     */
    suspend fun import(source: PhotoSource): ImportedPhoto?

    /** Passa uma cópia temporária a definitiva. Se já o era, não faz nada. Devolve falso se ela não existir. */
    fun keep(photo: Photo): Boolean

    /** Provisório, só para as imagens de teste: sai com o SampleTrips. No iOS não faz nada. */
    fun addSample(photo: Photo, bytes: ByteArray) {}

    /** Apaga a cópia da app, temporária ou definitiva. Nunca mexe na galeria. */
    fun delete(photo: Photo)

    /** Apaga todas as cópias definitivas. */
    fun deleteAllKept()

    /** Ao apagar a conta: todas as cópias, também as temporárias que tenham ficado esquecidas. */
    fun deleteAll()

    /** Caminho do ficheiro, ou nulo se não existir neste telemóvel. */
    fun pathOf(photo: Photo): String?
}

@Composable
expect fun rememberPhotoStore(): PhotoStore

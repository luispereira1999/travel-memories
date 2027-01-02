/**
 * Uma foto da app e as regras para a cópia que se guarda dela.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import kotlinx.datetime.LocalDateTime
import kotlin.math.roundToInt

/** Uma cópia guardada na app. A original fica na galeria. */
data class Photo(
    /** Só o nome: a pasta da app pode mudar de sítio, por exemplo ao restaurar o telemóvel. */
    val fileName: String,
    /** Quando foi tirada, pelo relógio da câmara. Uma imagem recebida ou capturada do ecrã pode não ter. */
    val takenAt: LocalDateTime? = null,
    /** O que a pessoa escreveu sobre ela. Vazia quando não escreveu nada. */
    val caption: String = "",
)

/** Lado maior da cópia. Chega para o ecrã inteiro e para ampliar um pouco. */
const val PHOTO_MAX_SIDE = 2048

/** Qualidade do JPEG, de 0 a 100. Com isto, uma cópia fica entre meio e um megabyte. */
const val PHOTO_QUALITY = 85

/** Quanto se encolhe a original. Uma foto mais pequena do que o limite fica como está. */
fun photoScale(width: Int, height: Int): Float = minOf(1f, PHOTO_MAX_SIDE.toFloat() / maxOf(width, height))

/** O tamanho da cópia, sem nunca chegar a zero numa imagem muito comprida. */
fun photoSide(side: Int, scale: Float): Int = (side * scale).roundToInt().coerceAtLeast(1)

/**
 * De quantos em quantos pontos se lê a original, sempre uma potência de dois. Assim uma foto de 200 MP
 * não entra inteira em memória, e a leitura fica ainda acima do tamanho final, para não perder nitidez.
 */
fun photoSampleSize(width: Int, height: Int): Int {
    var sample = 1
    while (maxOf(width, height) / (sample * 2) >= PHOTO_MAX_SIDE) sample *= 2
    return sample
}

private val ExifDate = Regex("""(\d{4}):(\d{2}):(\d{2}) (\d{2}):(\d{2}):(\d{2})""")

/**
 * Lê a data como as câmaras a escrevem, "2026:10:13 09:41:00". Há câmaras que a deixam a zeros, e outras que
 * escrevem 24 na hora a seguir à meia-noite.
 */
fun parseExifDate(text: String?): LocalDateTime? {
    val parts = ExifDate.matchEntire(text?.trim().orEmpty())?.groupValues?.drop(1)?.map(String::toInt) ?: return null
    return runCatching { LocalDateTime(parts[0], parts[1], parts[2], if (parts[3] == 24) 0 else parts[3], parts[4], parts[5]) }.getOrNull()
}

/**
 * Estado da cópia das fotos no Google Drive da própria pessoa.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import kotlinx.datetime.LocalDateTime

data class DriveCopy(
    val isOn: Boolean,
    /** Quando se fez a última. Continua a existir no Drive depois de desligar. */
    val last: LocalDateTime?,
)

/**
 * Regras do texto do diário: um por dia, com um rascunho do que ainda não se guardou.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import kotlinx.datetime.LocalDate

/** O que se escreveu e ainda não se guardou. Pertence ao dia em que se abriu o ecrã. */
data class TextDraft(
    val text: String,
    /** O dia para onde vai ao guardar, que pode já não ser o mesmo. */
    val date: LocalDate,
)

/** Se há alguma coisa por guardar. Num texto novo, mudar só o dia não conta. */
fun TextDraft.differsFrom(saved: String, day: LocalDate): Boolean =
    if (saved.isBlank()) text.isNotBlank() else text.trim() != saved.trim() || date != day

/** Dois textos do mesmo dia ficam um por baixo do outro, para nenhum se perder. */
internal fun joinTexts(first: String, second: String): String =
    listOf(first.trim(), second.trim()).filter { it.isNotEmpty() }.joinToString("\n\n")

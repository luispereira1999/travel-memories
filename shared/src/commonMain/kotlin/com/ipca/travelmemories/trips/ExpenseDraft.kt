/**
 * Regras do formulário de uma despesa, nova ou a editar. As mensagens estão no docs/design.md.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import kotlinx.datetime.LocalDate

enum class ExpenseIssue {
    AmountEmpty,

    /** O valor tem mais casas decimais do que a moeda, por exemplo depois de se mudar de euros para ienes. */
    AmountTooPrecise,
    CategoryEmpty,
}

/** Até 999 milhões, que chegam mesmo nas moedas que valem pouco. */
private const val MAX_DIGITS = 9

/** O que está preenchido no formulário. */
data class ExpenseDraft(
    /** Como se escreveu, com vírgula ou com ponto. */
    val amount: String,
    val currency: String,
    /** Nula enquanto não se escolhe nenhuma. */
    val category: ExpenseCategory?,
    val description: String,
    val date: LocalDate,
) {
    /** De cima para baixo, como no ecrã. */
    fun issues(decimals: Int = currencyDecimals(currency)): List<ExpenseIssue> = buildList {
        when {
            !amount.any { it in '1'..'9' } -> add(ExpenseIssue.AmountEmpty)
            unitsOf(amount, decimals) == null -> add(ExpenseIssue.AmountTooPrecise)
        }
        if (category == null) add(ExpenseIssue.CategoryEmpty)
    }

    /** A despesa pronta a guardar, ou nada se faltar alguma coisa. */
    fun toExpense(id: String, decimals: Int = currencyDecimals(currency)): Expense? {
        if (category == null || issues(decimals).isNotEmpty()) return null
        return Expense(id, Money(unitsOf(amount, decimals) ?: return null, currency), category, description.trim())
    }

    /** Se há alguma coisa a perder ao sair. */
    fun differsFrom(initial: ExpenseDraft): Boolean =
        copy(description = description.trim()) != initial.copy(description = initial.description.trim())
}

/** O valor escrito, na unidade mais pequena da moeda. Nulo se tiver casas decimais a mais. */
internal fun unitsOf(amount: String, decimals: Int): Long? {
    val parts = amount.replace(',', '.').split('.')
    // "14,00" em ienes é o mesmo que 14.
    val fraction = parts.getOrElse(1) { "" }.trimEnd('0')
    if (parts.size > 2 || fraction.length > decimals) return null
    return (parts[0] + fraction.padEnd(decimals, '0')).ifEmpty { "0" }.toLongOrNull()
}

/** O contrário: 1450 em euros dá "14,50". */
internal fun amountOf(units: Long, decimals: Int, separator: Char): String {
    val digits = units.toString().padStart(decimals + 1, '0')
    return if (decimals == 0) digits else digits.dropLast(decimals) + separator + digits.takeLast(decimals)
}

/** O que fica no campo depois de se escrever ou colar. Nulo quando não pode ficar, e então nada muda. */
internal fun typedAmount(text: String, decimals: Int, separator: Char): String? {
    val clean = text.filter { it in '0'..'9' || it == '.' || it == ',' }.replace('.', separator).replace(',', separator)
    val parts = clean.split(separator)
    val fits = parts.size <= 2 && parts[0].length <= MAX_DIGITS && parts.getOrElse(1) { "" }.length <= decimals
    return clean.takeIf { fits && (decimals > 0 || parts.size == 1) }
}

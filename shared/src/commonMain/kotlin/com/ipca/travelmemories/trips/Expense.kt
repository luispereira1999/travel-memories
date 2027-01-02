/**
 * Uma despesa, as categorias e as contas do separador "Despesas": totais por grupo, por dia e a média.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import kotlinx.datetime.LocalDate

/** Os grupos que têm cor, na ordem da barra dos totais. */
enum class ExpenseGroup { Accommodation, Food, Transport, Activities, Other }

/** Na ordem em que se escolhem em "Nova despesa". */
enum class ExpenseCategory(val group: ExpenseGroup) {
    Food(ExpenseGroup.Food),
    Accommodation(ExpenseGroup.Accommodation),
    Transport(ExpenseGroup.Transport),
    Art(ExpenseGroup.Activities),
    Leisure(ExpenseGroup.Activities),
    Sport(ExpenseGroup.Activities),
    Education(ExpenseGroup.Activities),
    Health(ExpenseGroup.Other),
    Gifts(ExpenseGroup.Other),
    Other(ExpenseGroup.Other),
}

data class Expense(
    val id: String,
    val amount: Money,
    val category: ExpenseCategory,
    /** Vazia quando não se escreveu nada. */
    val description: String = "",
)

/** Um total por moeda, sem converter. A da viagem vem primeiro e as outras pela ordem em que aparecem. */
fun totals(expenses: List<Expense>, tripCurrency: String): List<Money> =
    expenses
        .map { it.amount }
        .groupBy { it.currency }
        .map { (currency, amounts) -> Money(amounts.sumOf { it.units }, currency) }
        .sortedByDescending { it.currency == tripCurrency }

/** O que se gastou num grupo, com um valor por moeda. */
data class GroupTotal(val group: ExpenseGroup, val amounts: List<Money>)

data class ExpensesSummary(
    /** Na moeda da viagem. Se ainda não se gastou nada nela, na primeira que houver. */
    val total: Money,
    /** O que se gastou noutras moedas. */
    val others: List<Money>,
    /** Por dia, na moeda do [total]. Nula quando não diz nada de novo, como no primeiro dia. */
    val average: Money?,
    /** Só os que têm despesas, na ordem da barra. */
    val groups: List<GroupTotal>,
)

/** Nulo quando a viagem ainda não tem despesas. */
fun expensesSummary(trip: Trip, days: List<TripDay>, today: LocalDate): ExpensesSummary? {
    val all = days.flatMap { it.expenses }
    val totals = totals(all, trip.currency)
    val total = totals.firstOrNull() ?: return null
    val order = totals.map { it.currency }
    return ExpensesSummary(
        total = total,
        others = totals.drop(1),
        average = averagePerDay(trip, days, today, total.currency),
        groups = ExpenseGroup.entries.mapNotNull { group ->
            val amounts = totals(all.filter { it.category.group == group }, trip.currency)
            if (amounts.isEmpty()) null else GroupTotal(group, amounts.sortedBy { order.indexOf(it.currency) })
        },
    )
}

/** Só com os dias que já chegaram: um hotel pago para amanhã fazia subir a média de hoje. */
private fun averagePerDay(trip: Trip, days: List<TripDay>, today: LocalDate, currency: String): Money? {
    val last = minOf(today, trip.end)
    val count = tripDays(trip.start, last)
    if (count < 2) return null
    val spent = days.filter { it.date <= last }.flatMap { it.expenses }.map { it.amount }
        .filter { it.currency == currency }
        .sumOf { it.units }
    // Arredonda ao cêntimo mais próximo.
    return if (spent == 0L) null else Money((spent + count / 2) / count, currency)
}

/** Os dias com despesas, do mais recente para o mais antigo e, em cada dia, com a última que se juntou primeiro. */
fun expensesByDay(days: List<TripDay>): List<TripDay> =
    days.filter { it.expenses.isNotEmpty() }
        .sortedByDescending { it.date }
        .map { it.copy(expenses = it.expenses.asReversed()) }

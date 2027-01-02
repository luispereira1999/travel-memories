/**
 * Datas por extenso, na língua da app, e o dia de hoje.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.date_full
import com.ipca.travelmemories.resources.date_month_year
import com.ipca.travelmemories.resources.date_range
import com.ipca.travelmemories.resources.date_range_same_month
import com.ipca.travelmemories.resources.date_weekday
import com.ipca.travelmemories.resources.date_yesterday
import com.ipca.travelmemories.resources.list_and
import com.ipca.travelmemories.resources.months_long
import com.ipca.travelmemories.resources.months_short
import com.ipca.travelmemories.resources.photo_at
import com.ipca.travelmemories.resources.photo_at_one
import com.ipca.travelmemories.resources.trip_today
import com.ipca.travelmemories.resources.weekdays_long
import com.ipca.travelmemories.resources.weekdays_narrow
import com.ipca.travelmemories.resources.weekdays_short
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

/** O dia de hoje. Volta a ler-se ao regressar à app, que pode ter ficado aberta de um dia para o outro. */
@Composable
fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(readToday()) }
    LifecycleResumeEffect(Unit) {
        today = readToday()
        onPauseOrDispose {}
    }
    return today
}

/** Fora de um ecrã, usa-se esta. Num ecrã, o [rememberToday]. */
internal fun readToday(): LocalDate = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())

/** "3 abr", ou "3 abr 2019" se não for deste ano. */
@Composable
internal fun shortDate(date: LocalDate, today: LocalDate): String {
    // As listas vêm vazias no primeiro instante, enquanto os textos se carregam.
    val month = stringArrayResource(Res.array.months_short).getOrElse(date.month.number - 1) { "" }
    val dayAndMonth = "${date.day} $month"
    return if (date.year == today.year) dayAndMonth else "$dayAndMonth ${date.year}"
}

/** "sáb, 3 abr". */
@Composable
fun weekdayDate(date: LocalDate, today: LocalDate): String {
    val weekday = stringArrayResource(Res.array.weekdays_short).getOrElse(date.dayOfWeek.isoDayNumber - 1) { "" }
    return stringResource(Res.string.date_weekday, weekday, shortDate(date, today))
}

/** "Terça, 13 de outubro". */
@Composable
fun fullDate(date: LocalDate): String {
    val weekday = stringArrayResource(Res.array.weekdays_long).getOrElse(date.dayOfWeek.isoDayNumber - 1) { "" }
    val month = stringArrayResource(Res.array.months_long).getOrElse(date.month.number - 1) { "" }
    return stringResource(Res.string.date_full, weekday, date.day, month)
}

/** "Hoje, 13 de outubro", "Ontem, 12 de outubro" ou, nos outros dias, como o [fullDate]. */
@Composable
fun relativeDate(date: LocalDate, today: LocalDate): String {
    val word = when (date) {
        today -> Res.string.trip_today
        today.minus(1, DateTimeUnit.DAY) -> Res.string.date_yesterday
        else -> return fullDate(date)
    }
    val month = stringArrayResource(Res.array.months_long).getOrElse(date.month.number - 1) { "" }
    return stringResource(Res.string.date_full, stringResource(word), date.day, month)
}

/** "às 08:42", e "à 01:10" quando é uma hora. */
@Composable
fun timeText(time: LocalTime): String {
    val clock = "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
    return stringResource(if (time.hour == 1) Res.string.photo_at_one else Res.string.photo_at, clock)
}

/** "T", de terça. */
@Composable
fun weekdayLetter(date: LocalDate): String =
    stringArrayResource(Res.array.weekdays_narrow).getOrElse(date.dayOfWeek.isoDayNumber - 1) { "" }

/** "3 a 16 abr", "29 dez 2026 a 6 jan" ou, numa viagem de um dia, só "3 abr". */
@Composable
fun dateRange(start: LocalDate, end: LocalDate, today: LocalDate): String {
    val last = shortDate(end, today)
    return when {
        start == end -> last
        start.year == end.year && start.month == end.month ->
            stringResource(Res.string.date_range_same_month, start.day, last)
        else -> stringResource(Res.string.date_range, shortDate(start, today), last)
    }
}

/** "sáb, 3 abr a sex, 16 abr". */
@Composable
fun weekdayRange(start: LocalDate, end: LocalDate, today: LocalDate): String =
    if (start == end) {
        weekdayDate(start, today)
    } else {
        stringResource(Res.string.date_range, weekdayDate(start, today), weekdayDate(end, today))
    }

/** "fevereiro de 2026". */
@Composable
fun monthAndYear(date: LocalDate): String {
    val month = stringArrayResource(Res.array.months_long).getOrElse(date.month.number - 1) { "" }
    return stringResource(Res.string.date_month_year, month, date.year)
}

/** "Roma, Nápoles e Amalfi". */
@Composable
fun joinedNames(names: List<String>): String =
    if (names.size < 2) {
        names.firstOrNull().orEmpty()
    } else {
        stringResource(Res.string.list_and, names.dropLast(1).joinToString(), names.last())
    }

/**
 * Região do calendário, que decide a língua dos meses e o primeiro dia da semana.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui

import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable

/**
 * Em Portugal, o calendário começa à segunda-feira, como no design. Os dados do Android dizem domingo.
 * Nos outros países fica o que o sistema disser.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal expect fun appCalendarLocale(): CalendarLocale

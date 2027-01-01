/**
 * Região do calendário no Android.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui

import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal actual fun appCalendarLocale(): CalendarLocale {
    val locale = LocalConfiguration.current.locales[0]
    if (locale.language != "pt" || locale.country != "PT") return locale
    // O calendário do Material não deixa escolher o primeiro dia, só a região. O português do Luxemburgo
    // escreve-se como o de Portugal e a semana começa à segunda.
    return Locale.Builder().setLanguage("pt").setRegion("LU").build()
}

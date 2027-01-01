/**
 * Região do calendário no iOS, que segue as definições do telemóvel.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui

import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal actual fun appCalendarLocale(): CalendarLocale = NSLocale.currentLocale

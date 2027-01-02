/**
 * O aspeto da app: claro, escuro ou igual ao do telemóvel. A escolha fica guardada.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.settings

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

enum class Appearance { Automatic, Light, Dark }

/** Onde cada sistema guarda a escolha. */
interface SavedAppearance {
    /** O nome do [Appearance], ou nulo se ainda não se escolheu nenhum. */
    fun read(): String?

    fun write(appearance: Appearance)
}

class AppearanceSetting(private val saved: SavedAppearance) {
    var current by mutableStateOf(Appearance.entries.firstOrNull { it.name == saved.read() } ?: Appearance.Automatic)
        private set

    fun choose(appearance: Appearance) {
        if (appearance == current) return
        current = appearance
        saved.write(appearance)
    }
}

@Composable
fun AppearanceSetting.isDark(): Boolean = when (current) {
    Appearance.Automatic -> isSystemInDarkTheme()
    Appearance.Light -> false
    Appearance.Dark -> true
}

val LocalAppearance = staticCompositionLocalOf<AppearanceSetting> { error("Falta o LocalAppearance, que vem do App") }

@Composable
internal expect fun rememberAppearanceSetting(): AppearanceSetting

/** Põe as horas e a bateria em claro ou escuro, conforme a app e não conforme o telemóvel. */
@Composable
internal expect fun SystemBarsEffect(darkTheme: Boolean)

/**
 * Guarda no Android o aspeto escolhido e acerta com ele o que é do sistema: o arranque e as barras.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.settings

import android.app.UiModeManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val FILE = "settings"
private const val KEY = "appearance"

// Os mesmos que o "enableEdgeToEdge" usa de origem por trás dos três botões de navegação.
private val LightNavigationVeil = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DarkNavigationVeil = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

private class AndroidSavedAppearance(private val context: Context) : SavedAppearance {
    private val preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun read(): String? = preferences.getString(KEY, null)

    override fun write(appearance: Appearance) {
        preferences.edit().putString(KEY, appearance.name).apply()
        // Só para o arranque abrir já na cor certa. Até ao Android 11 segue o telemóvel.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(
                when (appearance) {
                    Appearance.Automatic -> UiModeManager.MODE_NIGHT_AUTO
                    Appearance.Light -> UiModeManager.MODE_NIGHT_NO
                    Appearance.Dark -> UiModeManager.MODE_NIGHT_YES
                },
            )
        }
    }
}

@Composable
internal actual fun rememberAppearanceSetting(): AppearanceSetting {
    val context = LocalContext.current.applicationContext
    return remember { AppearanceSetting(AndroidSavedAppearance(context)) }
}

@Composable
internal actual fun SystemBarsEffect(darkTheme: Boolean) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    LaunchedEffect(activity, darkTheme) {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(LightNavigationVeil, DarkNavigationVeil) { darkTheme },
        )
    }
}

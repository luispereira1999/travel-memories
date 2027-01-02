/**
 * Raiz da app, igual no Android e no iOS: tema e navegação.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.ipca.travelmemories.navigation.AppNavigation
import com.ipca.travelmemories.settings.LocalAppearance
import com.ipca.travelmemories.settings.SystemBarsEffect
import com.ipca.travelmemories.settings.isDark
import com.ipca.travelmemories.settings.rememberAppearanceSetting
import com.ipca.travelmemories.ui.theme.AppTheme

@Composable
fun App() {
    val appearance = rememberAppearanceSetting()
    val darkTheme = appearance.isDark()
    SystemBarsEffect(darkTheme)
    CompositionLocalProvider(LocalAppearance provides appearance) {
        AppTheme(darkTheme) {
            Surface(modifier = Modifier.fillMaxSize()) {
                AppNavigation()
            }
        }
    }
}

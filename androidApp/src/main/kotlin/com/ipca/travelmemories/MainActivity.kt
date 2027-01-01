/**
 * Arranque da app no Android.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories

import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Os textos do Compose seguem o idioma do processo. Se o idioma mudar com a app fechada mas ainda em
        // memória, esse fica com o antigo.
        LocaleList.setDefault(resources.configuration.locales)
        setContent { App() }
    }
}

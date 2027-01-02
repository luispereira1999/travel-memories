/**
 * Guarda no iOS o aspeto escolhido e abre as definições da app, onde se muda o idioma.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

private const val KEY = "appearance"

private object IosSavedAppearance : SavedAppearance {
    override fun read(): String? = NSUserDefaults.standardUserDefaults.stringForKey(KEY)

    override fun write(appearance: Appearance) =
        NSUserDefaults.standardUserDefaults.setObject(appearance.name, forKey = KEY)
}

@Composable
internal actual fun rememberAppearanceSetting(): AppearanceSetting = remember { AppearanceSetting(IosSavedAppearance) }

/** Por fazer, com a pasta "iosApp": até lá não há janela onde ver as barras. */
@Composable
internal actual fun SystemBarsEffect(darkTheme: Boolean) = Unit

@Composable
internal actual fun rememberOpenLanguageSettings(): (() -> Unit)? = remember {
    {
        NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let {
            UIApplication.sharedApplication.openURL(it, options = emptyMap<Any?, Any>(), completionHandler = null)
        }
    }
}

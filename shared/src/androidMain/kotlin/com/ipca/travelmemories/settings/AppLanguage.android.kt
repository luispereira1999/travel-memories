/**
 * Abre no Android a página do idioma da app, que só existe a partir do Android 13.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberOpenLanguageSettings(): (() -> Unit)? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    val context = LocalContext.current
    return remember(context) {
        {
            val app = Uri.fromParts("package", context.packageName, null)
            try {
                context.startActivity(Intent(Settings.ACTION_APP_LOCALE_SETTINGS, app))
            } catch (_: ActivityNotFoundException) {
                // Há marcas que tiram esta página. Nos detalhes da app também se chega ao idioma.
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))
            }
        }
    }
}

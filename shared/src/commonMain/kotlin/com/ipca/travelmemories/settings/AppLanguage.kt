/**
 * Mudar o idioma da app, que se faz nas definições do sistema.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.settings

import androidx.compose.runtime.Composable

/** Abre a página do idioma desta app. É nulo onde ela não existe: aí a app segue o idioma do telemóvel. */
@Composable
internal expect fun rememberOpenLanguageSettings(): (() -> Unit)?

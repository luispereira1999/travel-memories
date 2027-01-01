package com.ipca.travelmemories.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// As cores vêm da tabela "Design" do CLAUDE.md. O coral, que marca as ações de criar, é o "tertiary".
// Os campos de texto usam "surfaceContainerLowest"; os cartões e botões secundários, os outros "surfaceContainer".

internal val LightColors = lightColorScheme(
    primary = Color(0xFF0B6B66),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA9E3DA),
    onPrimaryContainer = Color(0xFF06403C),
    inversePrimary = Color(0xFF70DAD3),
    secondary = Color(0xFF3F5551),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4FBF9),
    onSecondaryContainer = Color(0xFF1B2A28),
    tertiary = Color(0xFFEC8C6F),
    onTertiary = Color(0xFF3B1206),
    tertiaryContainer = Color(0xFFFFD9CC),
    onTertiaryContainer = Color(0xFF6B2410),
    background = Color(0xFFD9F0EA),
    onBackground = Color(0xFF1B2A28),
    surface = Color(0xFFD9F0EA),
    onSurface = Color(0xFF1B2A28),
    surfaceVariant = Color(0xFFF4FBF9),
    onSurfaceVariant = Color(0xFF3F5551),
    surfaceTint = Color(0xFF0B6B66),
    inverseSurface = Color(0xFF1B2A28),
    inverseOnSurface = Color(0xFFE4F3F2),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF8C1D18),
    outline = Color(0xFF5F8A82),
    outlineVariant = Color(0xFFA9E3DA),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF4FBF9),
    surfaceDim = Color(0xFFD9F0EA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4FBF9),
    surfaceContainer = Color(0xFFF4FBF9),
    surfaceContainerHigh = Color(0xFFF4FBF9),
    surfaceContainerHighest = Color(0xFFF4FBF9),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF70DAD3),
    onPrimary = Color(0xFF04302D),
    primaryContainer = Color(0xFF17595A),
    onPrimaryContainer = Color(0xFFC4F3EC),
    inversePrimary = Color(0xFF0B6B66),
    secondary = Color(0xFFA3C0BF),
    onSecondary = Color(0xFF08262A),
    secondaryContainer = Color(0xFF15393D),
    onSecondaryContainer = Color(0xFFE4F3F2),
    tertiary = Color(0xFFEC8C6F),
    onTertiary = Color(0xFF3B1206),
    tertiaryContainer = Color(0xFF5C2A1A),
    onTertiaryContainer = Color(0xFFFFD9CC),
    background = Color(0xFF08262A),
    onBackground = Color(0xFFE4F3F2),
    surface = Color(0xFF08262A),
    onSurface = Color(0xFFE4F3F2),
    surfaceVariant = Color(0xFF15393D),
    onSurfaceVariant = Color(0xFFA3C0BF),
    surfaceTint = Color(0xFF70DAD3),
    inverseSurface = Color(0xFFE4F3F2),
    inverseOnSurface = Color(0xFF1B2A28),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF67949A),
    outlineVariant = Color(0xFF17595A),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF15393D),
    surfaceDim = Color(0xFF08262A),
    surfaceContainerLowest = Color(0xFF123539),
    surfaceContainerLow = Color(0xFF15393D),
    surfaceContainer = Color(0xFF15393D),
    surfaceContainerHigh = Color(0xFF15393D),
    surfaceContainerHighest = Color(0xFF15393D),
)

/** Gradiente da app sem viagens e da capa de uma viagem sem foto. Não se usa noutros sítios. */
@Immutable
data class AppGradient(val start: Color, val end: Color) {
    val brush: Brush get() = Brush.linearGradient(listOf(start, end))
}

internal val LightGradient = AppGradient(start = Color(0xFF9FE3D3), end = Color(0xFF9ED6F2))
internal val DarkGradient = AppGradient(start = Color(0xFF166A62), end = Color(0xFF1B5A80))

val LocalAppGradient = staticCompositionLocalOf { LightGradient }

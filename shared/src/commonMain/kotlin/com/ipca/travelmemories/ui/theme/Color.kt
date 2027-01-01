/**
 * Cores da app, das tabelas do CLAUDE.md e do docs/design.md.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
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
data class AppGradient(val start: Color, val end: Color, val onGradient: Color) {
    val brush: Brush get() = Brush.linearGradient(listOf(start, end))
}

internal val LightGradient = AppGradient(
    start = Color(0xFF9FE3D3),
    end = Color(0xFF9ED6F2),
    onGradient = Color(0xFF08343F),
)
internal val DarkGradient = AppGradient(
    start = Color(0xFF166A62),
    end = Color(0xFF1B5A80),
    onGradient = Color(0xFFEAF8F8),
)

val LocalAppGradient = staticCompositionLocalOf { LightGradient }

/** Véu entre uma foto de capa e o texto por cima dela, igual no claro e no escuro. O texto é branco. */
internal val PhotoVeil = Color(0xFF082228)

/** Opacidade do véu no topo do texto, que é onde ele é mais fraco, e no fundo da capa. */
internal const val VEIL_AT_TEXT = 0.66f
internal const val VEIL_AT_BOTTOM = 0.94f

/**
 * Cores dos grupos de despesas, na ordem da tabela do docs/design.md. A barra de totais mantém esta
 * ordem e o coral fica de fora: esse é só para criar e para o que é de agora.
 */
@Immutable
data class ExpenseColors(
    val accommodation: Color,
    val food: Color,
    val transport: Color,
    val activities: Color,
    val other: Color,
    /** Ícone por cima da cor do grupo. */
    val onGroup: Color,
)

internal val LightExpenseColors = ExpenseColors(
    accommodation = Color(0xFF007E62),
    food = Color(0xFFB8730A),
    transport = Color(0xFF2C84D4),
    activities = Color(0xFFB5489F),
    other = Color(0xFF5E7370),
    onGroup = Color(0xFFFFFFFF),
)

internal val DarkExpenseColors = ExpenseColors(
    accommodation = Color(0xFF12B3A2),
    food = Color(0xFFC98F24),
    transport = Color(0xFF4E8FDD),
    activities = Color(0xFFB0529E),
    other = Color(0xFF8FA5A1),
    onGroup = Color(0xFF06201E),
)

val LocalExpenseColors = staticCompositionLocalOf { LightExpenseColors }

/** Cores que o Material não tem: blocos a carregar, aviso de sem internet e a foto da entrada. */
@Immutable
data class AppStateColors(
    val skeleton: Color,
    /** Barras desenhadas dentro de um bloco a carregar. */
    val skeletonBar: Color,
    val offlineContainer: Color,
    val onOfflineContainer: Color,
    /** Texto e desenhos por cima da foto da entrada, que é sempre escura ou clara o suficiente. */
    val onHero: Color,
)

internal val LightStateColors = AppStateColors(
    skeleton = Color(0xFFBFE2DA),
    skeletonBar = Color(0xFFF4FBF9),
    offlineContainer = Color(0xFFC3E6F7),
    onOfflineContainer = Color(0xFF0B4258),
    onHero = Color(0xFF0E3B42),
)

internal val DarkStateColors = AppStateColors(
    skeleton = Color(0xFF235055),
    skeletonBar = Color(0xFF15393D),
    offlineContainer = Color(0xFF184B5E),
    onOfflineContainer = Color(0xFFCDEBF7),
    onHero = Color(0xFFFFFFFF),
)

val LocalAppStateColors = staticCompositionLocalOf { LightStateColors }

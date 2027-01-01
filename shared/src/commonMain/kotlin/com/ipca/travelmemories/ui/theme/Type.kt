/**
 * Tipos e tamanhos de letra.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.bricolage_grotesque
import com.ipca.travelmemories.resources.figtree
import com.ipca.travelmemories.resources.satisfy
import org.jetbrains.compose.resources.Font

// Bricolage Grotesque e Figtree são ficheiros de peso variável. No Android 7 (API 24 e 25) o sistema
// não aplica o peso e os títulos aparecem menos carregados.

/** Bricolage Grotesque nos títulos, Figtree no resto. */
@Composable
internal fun appTypography(): Typography {
    val titles = FontFamily(
        Font(
            resource = Res.font.bricolage_grotesque,
            weight = FontWeight.Bold,
            // O ficheiro abre no tamanho ótico 96, que é mais estreito. O design usa o 14.
            variationSettings = FontVariation.Settings(
                FontWeight.Bold,
                FontStyle.Normal,
                FontVariation.Setting("opsz", 14f),
            ),
        ),
    )
    val text = FontFamily(
        Font(Res.font.figtree, FontWeight.Normal),
        Font(Res.font.figtree, FontWeight.Medium),
        Font(Res.font.figtree, FontWeight.SemiBold),
        Font(Res.font.figtree, FontWeight.Bold),
    )

    fun title(size: Int, lineHeight: Double, spacing: Double) = TextStyle(
        fontFamily = titles,
        fontWeight = FontWeight.Bold,
        fontSize = size.sp,
        lineHeight = lineHeight.em,
        letterSpacing = spacing.em,
    )

    fun text(size: Int, lineHeight: Double, weight: FontWeight = FontWeight.Normal) = TextStyle(
        fontFamily = text,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.em,
    )

    return Typography(
        displayLarge = title(54, 1.05, -0.02),
        displayMedium = title(48, 1.05, -0.02),
        displaySmall = title(42, 1.05, -0.02),
        headlineLarge = title(34, 1.1, -0.02),
        headlineMedium = title(31, 1.1, -0.02),
        headlineSmall = title(25, 1.2, -0.01),
        titleLarge = title(22, 1.2, -0.01),
        titleMedium = text(17, 1.25, FontWeight.Bold),
        titleSmall = text(15, 1.25, FontWeight.Bold),
        bodyLarge = text(17, 1.45),
        bodyMedium = text(16, 1.45),
        bodySmall = text(14, 1.45),
        labelLarge = text(17, 1.25, FontWeight.Bold),
        labelMedium = text(15, 1.25, FontWeight.Bold),
        labelSmall = text(13, 1.35, FontWeight.SemiBold),
    )
}

/** Satisfy, só para o nome da app. */
@Composable
internal fun appNameStyle(): TextStyle = TextStyle(
    fontFamily = FontFamily(Font(Res.font.satisfy)),
    fontSize = 54.sp,
    lineHeight = 1.em,
)

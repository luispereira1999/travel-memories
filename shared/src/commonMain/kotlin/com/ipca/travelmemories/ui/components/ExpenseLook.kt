/**
 * O aspeto das despesas: nome, ícone, cor e forma de cada categoria e de cada grupo.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.category_accommodation
import com.ipca.travelmemories.resources.category_art
import com.ipca.travelmemories.resources.category_education
import com.ipca.travelmemories.resources.category_food
import com.ipca.travelmemories.resources.category_gifts
import com.ipca.travelmemories.resources.category_health
import com.ipca.travelmemories.resources.category_leisure
import com.ipca.travelmemories.resources.category_other
import com.ipca.travelmemories.resources.category_sport
import com.ipca.travelmemories.resources.category_transport
import com.ipca.travelmemories.resources.group_activities
import com.ipca.travelmemories.resources.group_other
import com.ipca.travelmemories.resources.ic_accommodation
import com.ipca.travelmemories.resources.ic_art
import com.ipca.travelmemories.resources.ic_education
import com.ipca.travelmemories.resources.ic_food
import com.ipca.travelmemories.resources.ic_gifts
import com.ipca.travelmemories.resources.ic_health
import com.ipca.travelmemories.resources.ic_leisure
import com.ipca.travelmemories.resources.ic_other
import com.ipca.travelmemories.resources.ic_sport
import com.ipca.travelmemories.resources.ic_transport
import com.ipca.travelmemories.trips.ExpenseCategory
import com.ipca.travelmemories.trips.ExpenseGroup
import com.ipca.travelmemories.ui.theme.ExpenseColors
import com.ipca.travelmemories.ui.theme.LocalExpenseColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val ExpenseCategory.label: StringResource
    get() = when (this) {
        ExpenseCategory.Food -> Res.string.category_food
        ExpenseCategory.Accommodation -> Res.string.category_accommodation
        ExpenseCategory.Transport -> Res.string.category_transport
        ExpenseCategory.Art -> Res.string.category_art
        ExpenseCategory.Leisure -> Res.string.category_leisure
        ExpenseCategory.Sport -> Res.string.category_sport
        ExpenseCategory.Education -> Res.string.category_education
        ExpenseCategory.Health -> Res.string.category_health
        ExpenseCategory.Gifts -> Res.string.category_gifts
        ExpenseCategory.Other -> Res.string.category_other
    }

private val ExpenseCategory.icon: DrawableResource
    get() = when (this) {
        ExpenseCategory.Food -> Res.drawable.ic_food
        ExpenseCategory.Accommodation -> Res.drawable.ic_accommodation
        ExpenseCategory.Transport -> Res.drawable.ic_transport
        ExpenseCategory.Art -> Res.drawable.ic_art
        ExpenseCategory.Leisure -> Res.drawable.ic_leisure
        ExpenseCategory.Sport -> Res.drawable.ic_sport
        ExpenseCategory.Education -> Res.drawable.ic_education
        ExpenseCategory.Health -> Res.drawable.ic_health
        ExpenseCategory.Gifts -> Res.drawable.ic_gifts
        ExpenseCategory.Other -> Res.drawable.ic_other
    }

val ExpenseGroup.label: StringResource
    get() = when (this) {
        ExpenseGroup.Accommodation -> Res.string.category_accommodation
        ExpenseGroup.Food -> Res.string.category_food
        ExpenseGroup.Transport -> Res.string.category_transport
        ExpenseGroup.Activities -> Res.string.group_activities
        ExpenseGroup.Other -> Res.string.group_other
    }

fun ExpenseColors.of(group: ExpenseGroup): Color = when (group) {
    ExpenseGroup.Accommodation -> accommodation
    ExpenseGroup.Food -> food
    ExpenseGroup.Transport -> transport
    ExpenseGroup.Activities -> activities
    ExpenseGroup.Other -> other
}

private val FoodShape = waveShape(waves = 9, depth = 0.084f)
private val TransportShape = waveShape(waves = 4, depth = 0.14f)
private val ActivitiesShape = RoundedCornerShape(percent = 37)

/** Cada grupo tem também a sua forma, para não depender só da cor. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpenseGroup.shape(): Shape = when (this) {
    ExpenseGroup.Accommodation -> MaterialShapes.Pentagon.toShape()
    ExpenseGroup.Food -> FoodShape
    ExpenseGroup.Transport -> TransportShape
    ExpenseGroup.Activities -> ActivitiesShape
    ExpenseGroup.Other -> CircleShape
}

/** Um círculo às ondas, com a primeira em cima. O [depth] é quanto cada onda entra, em metade do raio. */
private fun waveShape(waves: Int, depth: Float): Shape = GenericShape { size, _ ->
    val steps = 144
    repeat(steps) { step ->
        val angle = 2 * PI * step / steps
        val radius = 1 - depth + depth * cos(waves * angle)
        val x = (size.width / 2 * (1 + radius * sin(angle))).toFloat()
        val y = (size.height / 2 * (1 - radius * cos(angle))).toFloat()
        if (step == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
fun ExpenseIcon(category: ExpenseCategory, size: Dp = 46.dp) {
    val colors = LocalExpenseColors.current
    Box(Modifier.size(size).background(colors.of(category.group), category.group.shape()), Alignment.Center) {
        Icon(painterResource(category.icon), contentDescription = null, Modifier.size(size * 0.48f), colors.onGroup)
    }
}

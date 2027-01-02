/**
 * Painéis de uma viagem: o menu, a pergunta antes de a apagar e a dos dias que ficam fora das datas novas.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.action_cancel
import com.ipca.travelmemories.resources.action_close
import com.ipca.travelmemories.resources.days_out_change
import com.ipca.travelmemories.resources.days_out_move
import com.ipca.travelmemories.resources.days_out_nearest
import com.ipca.travelmemories.resources.days_out_postponed
import com.ipca.travelmemories.resources.days_out_title
import com.ipca.travelmemories.resources.delete_trip_body
import com.ipca.travelmemories.resources.delete_trip_gallery
import com.ipca.travelmemories.resources.delete_trip_loses
import com.ipca.travelmemories.resources.delete_trip_spent
import com.ipca.travelmemories.resources.delete_trip_title
import com.ipca.travelmemories.resources.ic_check
import com.ipca.travelmemories.resources.ic_gallery
import com.ipca.travelmemories.resources.ic_pencil
import com.ipca.travelmemories.resources.ic_receipt
import com.ipca.travelmemories.resources.ic_trash
import com.ipca.travelmemories.resources.trip_delete
import com.ipca.travelmemories.resources.trip_delete_body
import com.ipca.travelmemories.resources.trip_diary_days
import com.ipca.travelmemories.resources.trip_edit
import com.ipca.travelmemories.resources.trip_edit_body
import com.ipca.travelmemories.resources.trip_photos
import com.ipca.travelmemories.trips.TripContents
import com.ipca.travelmemories.trips.moneyText
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.AppSheet
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.joinedNames
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val FirstOptionShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomEnd = 8.dp, bottomStart = 8.dp)
private val LastOptionShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomEnd = 26.dp, bottomStart = 26.dp)

@Composable
internal fun TripMenuSheet(destination: String, onEdit: () -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    AppSheet(
        title = destination,
        body = null,
        onDismiss = onDismiss,
        modifier = Modifier.verticalScroll(rememberScrollState()),
    ) { close ->
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MenuOption(
                icon = Res.drawable.ic_pencil,
                title = Res.string.trip_edit,
                detail = Res.string.trip_edit_body,
                shape = FirstOptionShape,
                iconColor = colors.primary,
                titleColor = colors.onSecondaryContainer,
                onClick = onEdit,
            )
            MenuOption(
                icon = Res.drawable.ic_trash,
                title = Res.string.trip_delete,
                detail = Res.string.trip_delete_body,
                shape = LastOptionShape,
                iconColor = colors.error,
                titleColor = colors.error,
                onClick = onDelete,
            )
        }
        AppButton(
            text = stringResource(Res.string.action_close),
            onClick = close,
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
            kind = ButtonKind.Secondary,
        )
    }
}

@Composable
private fun MenuOption(
    icon: DrawableResource,
    title: StringResource,
    detail: StringResource,
    shape: Shape,
    iconColor: Color,
    titleColor: Color,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
        shape = shape,
        color = colors.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 68.dp).padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(24.dp), tint = iconColor)
            Column {
                Text(
                    text = stringResource(title),
                    color = titleColor,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = stringResource(detail),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/** Diz só o que a viagem tem mesmo. Uma viagem ainda vazia não perde nada além dela. */
@Composable
internal fun DeleteTripSheet(
    destination: String,
    contents: TripContents,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    AppSheet(
        title = stringResource(Res.string.delete_trip_title, destination),
        body = stringResource(if (contents.isEmpty) Res.string.delete_trip_body else Res.string.delete_trip_loses),
        onDismiss = onDismiss,
        modifier = Modifier.verticalScroll(rememberScrollState()),
    ) { close ->
        if (!contents.isEmpty) {
            Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ContentsLines(contents, colors.error)
                if (contents.photos > 0) {
                    ContentLine(Res.drawable.ic_check, stringResource(Res.string.delete_trip_gallery), colors.primary)
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton(
                text = stringResource(Res.string.trip_delete),
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.Danger,
            )
            AppButton(
                text = stringResource(Res.string.action_cancel),
                onClick = close,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.Secondary,
            )
        }
    }
}

/** Antes de guardar datas que deixam de fora dias com alguma coisa. */
@Composable
internal fun DaysLeftOutSheet(
    contents: TripContents,
    /** As datas novas não têm nenhum dia em comum com as antigas. */
    postponed: Boolean,
    onMove: () -> Unit,
    onChangeDates: () -> Unit,
    onDismiss: () -> Unit,
) = AppSheet(
    title = stringResource(Res.string.days_out_title),
    body = stringResource(if (postponed) Res.string.days_out_postponed else Res.string.days_out_nearest),
    onDismiss = onDismiss,
    modifier = Modifier.verticalScroll(rememberScrollState()),
) {
    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ContentsLines(contents, MaterialTheme.colorScheme.primary)
    }
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppButton(stringResource(Res.string.days_out_move), onClick = onMove, modifier = Modifier.fillMaxWidth())
        AppButton(
            text = stringResource(Res.string.days_out_change),
            onClick = onChangeDates,
            modifier = Modifier.fillMaxWidth(),
            kind = ButtonKind.Secondary,
        )
    }
}

/** Uma linha por cada coisa que há. */
@Composable
private fun ContentsLines(contents: TripContents, iconColor: Color) {
    if (contents.photos > 0) {
        ContentLine(
            icon = Res.drawable.ic_gallery,
            text = pluralStringResource(Res.plurals.trip_photos, contents.photos, contents.photos),
            iconColor = iconColor,
        )
    }
    if (contents.diaryDays > 0) {
        ContentLine(
            icon = Res.drawable.ic_pencil,
            text = pluralStringResource(Res.plurals.trip_diary_days, contents.diaryDays, contents.diaryDays),
            iconColor = iconColor,
        )
    }
    if (contents.spent.isNotEmpty()) {
        ContentLine(
            icon = Res.drawable.ic_receipt,
            text = stringResource(Res.string.delete_trip_spent, joinedNames(contents.spent.map(::moneyText))),
            iconColor = iconColor,
        )
    }
}

@Composable
internal fun ContentLine(icon: DrawableResource, text: String, iconColor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(22.dp), tint = iconColor)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

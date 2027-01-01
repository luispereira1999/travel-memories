/**
 * Ecrã de uma viagem, com os dias, as fotos e as despesas.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.trip_add_expense
import com.ipca.travelmemories.resources.trip_add_photos
import com.ipca.travelmemories.resources.trip_open_photo
import com.ipca.travelmemories.resources.trip_section_days
import com.ipca.travelmemories.resources.trip_section_expenses
import com.ipca.travelmemories.resources.trip_section_photos
import com.ipca.travelmemories.resources.trip_title_sample
import com.ipca.travelmemories.resources.trip_write_diary
import com.ipca.travelmemories.ui.components.AppButton
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.ExitButton
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.ScreenLayout
import com.ipca.travelmemories.ui.components.ScreenTitle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private enum class TripSection(val label: StringResource) {
    Days(Res.string.trip_section_days),
    Photos(Res.string.trip_section_photos),
    Expenses(Res.string.trip_section_expenses),
}

/** Provisório: tem os separadores e os caminhos para os outros ecrãs, ainda sem dados. */
@Composable
fun TripScreen(
    onBack: () -> Unit,
    onAddPhotos: () -> Unit,
    onOpenPhoto: () -> Unit,
    onWriteDiary: () -> Unit,
    onAddExpense: () -> Unit,
) {
    var section by rememberSaveable { mutableStateOf(TripSection.Days) }

    ScreenLayout {
        ExitButton(HeaderExit.Back, onBack)
        ScreenTitle(stringResource(Res.string.trip_title_sample))
        SectionTabs(selected = section, onSelect = { section = it })
        when (section) {
            TripSection.Days -> {
                Action(Res.string.trip_add_photos, ButtonKind.Create, onAddPhotos)
                Action(Res.string.trip_write_diary, ButtonKind.Secondary, onWriteDiary)
                Action(Res.string.trip_add_expense, ButtonKind.Secondary, onAddExpense)
            }

            TripSection.Photos -> {
                Action(Res.string.trip_add_photos, ButtonKind.Create, onAddPhotos)
                Action(Res.string.trip_open_photo, ButtonKind.Secondary, onOpenPhoto)
            }

            TripSection.Expenses -> Action(Res.string.trip_add_expense, ButtonKind.Create, onAddExpense)
        }
    }
}

@Composable
private fun Action(label: StringResource, kind: ButtonKind, onClick: () -> Unit) {
    AppButton(stringResource(label), onClick, Modifier.fillMaxWidth(), kind)
}

@Composable
private fun SectionTabs(selected: TripSection, onSelect: (TripSection) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelMedium
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TripSection.entries.forEach { section ->
            val isSelected = section == selected
            Surface(
                selected = isSelected,
                onClick = { onSelect(section) },
                modifier = Modifier.weight(1f).semantics { role = Role.Tab },
                shape = if (isSelected) RoundedCornerShape(24.dp) else MaterialTheme.shapes.extraSmall,
                color = if (isSelected) colors.primary else colors.secondaryContainer,
                contentColor = if (isSelected) colors.onPrimary else colors.onSecondaryContainer,
            ) {
                Box(
                    modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // Com a letra do sistema muito grande, encolhe para a palavra não se partir.
                    Text(
                        text = stringResource(section.label),
                        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = labelStyle.fontSize),
                        maxLines = 1,
                        style = labelStyle,
                    )
                }
            }
        }
    }
}

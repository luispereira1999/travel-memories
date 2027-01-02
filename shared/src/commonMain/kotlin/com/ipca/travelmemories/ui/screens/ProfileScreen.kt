/**
 * Ecrã "Perfil": quem és, a cópia das fotos, o aspeto, o idioma e a conta.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.access.Account
import com.ipca.travelmemories.access.SignInMethod
import com.ipca.travelmemories.photos.DriveCopy
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.ic_check
import com.ipca.travelmemories.resources.ic_chevron
import com.ipca.travelmemories.resources.ic_cloud
import com.ipca.travelmemories.resources.ic_globe
import com.ipca.travelmemories.resources.ic_lock
import com.ipca.travelmemories.resources.ic_pencil
import com.ipca.travelmemories.resources.ic_sign_out
import com.ipca.travelmemories.resources.ic_trash
import com.ipca.travelmemories.resources.profile_appearance
import com.ipca.travelmemories.resources.profile_appearance_automatic
import com.ipca.travelmemories.resources.profile_appearance_dark
import com.ipca.travelmemories.resources.profile_appearance_light
import com.ipca.travelmemories.resources.profile_countries
import com.ipca.travelmemories.resources.profile_delete
import com.ipca.travelmemories.resources.profile_delete_body
import com.ipca.travelmemories.resources.profile_drive
import com.ipca.travelmemories.resources.profile_drive_none_yet
import com.ipca.travelmemories.resources.profile_drive_off
import com.ipca.travelmemories.resources.profile_drive_on
import com.ipca.travelmemories.resources.profile_drive_today
import com.ipca.travelmemories.resources.profile_drive_yesterday
import com.ipca.travelmemories.resources.profile_edit
import com.ipca.travelmemories.resources.profile_edit_name
import com.ipca.travelmemories.resources.profile_language
import com.ipca.travelmemories.resources.profile_language_name
import com.ipca.travelmemories.resources.profile_no_trips
import com.ipca.travelmemories.resources.profile_password
import com.ipca.travelmemories.resources.profile_password_changed
import com.ipca.travelmemories.resources.profile_sign_out
import com.ipca.travelmemories.resources.profile_trips
import com.ipca.travelmemories.resources.profile_trips_and_countries
import com.ipca.travelmemories.settings.Appearance
import com.ipca.travelmemories.settings.LocalAppearance
import com.ipca.travelmemories.settings.rememberOpenLanguageSettings
import com.ipca.travelmemories.ui.components.ExitButton
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.components.NoticeBar
import com.ipca.travelmemories.ui.components.RoundIconButton
import com.ipca.travelmemories.ui.components.ScreenLayout
import com.ipca.travelmemories.ui.components.noticeMillis
import com.ipca.travelmemories.ui.rememberToday
import com.ipca.travelmemories.ui.shortDate
import com.ipca.travelmemories.ui.timeText
import kotlinx.coroutines.delay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val BadgeSize = 96.dp
private val EditSize = 48.dp
private val HeaderGap = 18.dp

/** Com letra maior do que isto, o nome e o email passam para baixo da inicial. */
private const val STACK_FONT_SCALE = 1.2f

/** O que a conta tem neste telemóvel. */
data class AccountContents(
    val trips: Int,
    val countries: Int,
    /** Cópias na app, com as das capas. */
    val photos: Int,
)

class ProfileActions(
    val onBack: () -> Unit,
    val onEdit: () -> Unit,
    val onPassword: () -> Unit,
    val onDriveCopy: (Boolean) -> Unit,
    val onSignOut: () -> Unit,
    /** O servidor já apagou a conta: falta apagar o que está no telemóvel. */
    val onDeleted: () -> Unit,
)

@Composable
fun ProfileScreen(
    account: Account,
    contents: AccountContents,
    /** Nulo enquanto a app não tiver a cópia no Drive: a parte dela não aparece. */
    driveCopy: DriveCopy?,
    deletion: AccessViewModel,
    actions: ProfileActions,
    /** A palavra-passe acabou de mudar, e falta dizê-lo. */
    passwordChanged: Boolean = false,
    onPasswordChangedShown: () -> Unit = {},
) {
    val haptics = LocalHapticFeedback.current
    var deleting by rememberSaveable { mutableStateOf(false) }

    ScreenLayout {
        ExitButton(HeaderExit.Back, actions.onBack)
        ProfileHeader(account, contents, actions.onEdit)
        if (driveCopy != null) {
            Group { DriveCopyRow(driveCopy, actions.onDriveCopy) }
        }
        Group {
            AppearanceRow()
            rememberOpenLanguageSettings()?.let { open ->
                OptionRow(
                    icon = Res.drawable.ic_globe,
                    title = Res.string.profile_language,
                    detail = Res.string.profile_language_name,
                    opensScreen = true,
                    onClick = open,
                )
            }
            // Quem entra com Google não tem palavra-passe nesta app.
            if (account.method == SignInMethod.Email) {
                OptionRow(
                    icon = Res.drawable.ic_lock,
                    title = Res.string.profile_password,
                    opensScreen = true,
                    onClick = actions.onPassword,
                )
            }
        }
        Group {
            OptionRow(Res.drawable.ic_sign_out, Res.string.profile_sign_out, onClick = actions.onSignOut)
            OptionRow(
                icon = Res.drawable.ic_trash,
                title = Res.string.profile_delete,
                detail = Res.string.profile_delete_body,
                isDanger = true,
                onClick = { deleting = true },
            )
        }
    }

    val noticeTime = noticeMillis()
    val currentOnShown by rememberUpdatedState(onPasswordChangedShown)
    LaunchedEffect(passwordChanged) {
        if (!passwordChanged) return@LaunchedEffect
        delay(noticeTime)
        currentOnShown()
    }
    Box(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), Alignment.BottomCenter) {
        NoticeBar(passwordChanged, stringResource(Res.string.profile_password_changed))
    }

    if (deleting) {
        DeleteAccountSheet(
            method = account.method,
            contents = contents,
            hasDriveCopy = driveCopy?.last != null,
            model = deletion,
            onDeleted = {
                deleting = false
                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                actions.onDeleted()
            },
            onDismiss = {
                deleting = false
                deletion.startOver()
            },
        )
    }
}

/** Se uma palavra do nome não couber ao lado da inicial, os textos passam para baixo, para ela não se partir. */
@Composable
private fun ProfileHeader(account: Account, contents: AccountContents, onEdit: () -> Unit) {
    val measurer = rememberTextMeasurer()
    val nameStyle = MaterialTheme.typography.headlineLarge
    BoxWithConstraints(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp)) {
        val density = LocalDensity.current
        val widestWord = account.name.split(' ').maxOf { measurer.measure(it, nameStyle).size.width }
        val beside = maxWidth - BadgeSize - EditSize - HeaderGap * 2
        val stacked = density.fontScale > STACK_FONT_SCALE || with(density) { widestWord.toDp() } > beside
        HeaderContent(account, contents, stacked, onEdit)
    }
}

@Composable
private fun HeaderContent(account: Account, contents: AccountContents, stacked: Boolean, onEdit: () -> Unit) {
    val texts: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val muted = MaterialTheme.colorScheme.onSurfaceVariant
            val style = MaterialTheme.typography.bodyMedium
            // Com o Google, o nome pode vir vazio.
            if (account.name.isNotBlank()) {
                Text(
                    text = account.name,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            Text(account.email, color = muted, style = style)
            Text(contentsText(contents), color = muted, style = style)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(HeaderGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InitialBadge(account.initial)
            if (stacked) Spacer(Modifier.weight(1f)) else texts(Modifier.weight(1f))
            RoundIconButton(
                icon = Res.drawable.ic_pencil,
                label = if (account.method == SignInMethod.Google) Res.string.profile_edit_name else Res.string.profile_edit,
                onClick = onEdit,
            )
        }
        if (stacked) texts(Modifier.fillMaxWidth())
    }
}

/** A inicial faz de retrato. É só desenho: não cresce com a letra, porque o nome está ao lado. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun InitialBadge(initial: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.size(BadgeSize).background(colors.tertiary, MaterialShapes.Cookie9Sided.toShape()),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            modifier = Modifier.clearAndSetSemantics {},
            color = colors.onTertiary,
            style = MaterialTheme.typography.displaySmall.copy(fontSize = with(LocalDensity.current) { 42.dp.toSp() }),
        )
    }
}

/** "4 viagens, 3 países". Sem nenhum país conhecido, só as viagens. */
@Composable
private fun contentsText(contents: AccountContents): String {
    if (contents.trips == 0) return stringResource(Res.string.profile_no_trips)
    val trips = pluralStringResource(Res.plurals.profile_trips, contents.trips, contents.trips)
    if (contents.countries == 0) return trips
    val countries = pluralStringResource(Res.plurals.profile_countries, contents.countries, contents.countries)
    return stringResource(Res.string.profile_trips_and_countries, trips, countries)
}

/** Cartão que junta opções do mesmo assunto. */
@Composable
private fun Group(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}

/** Toca-se na linha toda, e não só no interruptor. */
@Composable
private fun DriveCopyRow(copy: DriveCopy, onChange: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(copy.isOn, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 60.dp)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_cloud), contentDescription = null, Modifier.size(24.dp), tint = colors.primary)
        OptionText(stringResource(Res.string.profile_drive), driveCopyText(copy), colors.onSecondaryContainer, Modifier.weight(1f))
        Switch(
            checked = copy.isOn,
            onCheckedChange = null,
            thumbContent = if (copy.isOn) {
                { Icon(painterResource(Res.drawable.ic_check), contentDescription = null, Modifier.size(SwitchDefaults.IconSize)) }
            } else {
                null
            },
            colors = SwitchDefaults.colors(checkedIconColor = colors.primary),
        )
    }
}

@Composable
private fun driveCopyText(copy: DriveCopy): String {
    val last = copy.last
    val today = rememberToday()
    return when {
        !copy.isOn -> stringResource(Res.string.profile_drive_off)
        last == null -> stringResource(Res.string.profile_drive_none_yet)
        last.date == today -> stringResource(Res.string.profile_drive_today, timeText(last.time))
        last.date == today.minus(1, DateTimeUnit.DAY) ->
            stringResource(Res.string.profile_drive_yesterday, timeText(last.time))
        else -> stringResource(Res.string.profile_drive_on, shortDate(last.date, today), timeText(last.time))
    }
}

private val Appearance.label: StringResource
    get() = when (this) {
        Appearance.Automatic -> Res.string.profile_appearance_automatic
        Appearance.Light -> Res.string.profile_appearance_light
        Appearance.Dark -> Res.string.profile_appearance_dark
    }

/** Lado a lado ou, se alguma palavra não couber inteira, uns por baixo dos outros. */
@Composable
private fun AppearanceRow() {
    val setting = LocalAppearance.current
    val style = MaterialTheme.typography.labelMedium
    val measurer = rememberTextMeasurer()
    val options = Appearance.entries
    val labels = options.map { stringResource(it.label) }
    Column(
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(Res.string.profile_appearance),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
            val widest = with(LocalDensity.current) { labels.maxOf { measurer.measure(it, style).size.width }.toDp() }
            val sideBySide = widest + OptionPadding * 2 <= (maxWidth - OptionGap * 2) / options.size
            val button: @Composable (Int, Modifier) -> Unit = { index, modifier ->
                AppearanceButton(
                    label = labels[index],
                    selected = options[index] == setting.current,
                    shape = optionShape(index, options.size, sideBySide, options[index] == setting.current),
                    onClick = { setting.choose(options[index]) },
                    modifier = modifier,
                )
            }
            if (sideBySide) {
                Row(horizontalArrangement = Arrangement.spacedBy(OptionGap)) {
                    options.indices.forEach { button(it, Modifier.weight(1f)) }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(OptionGap)) {
                    options.indices.forEach { button(it, Modifier.fillMaxWidth()) }
                }
            }
        }
    }
}

private val OptionGap = 4.dp
private val OptionPadding = 6.dp

/** Os cantos das pontas são sempre redondos, e o escolhido é redondo todo. */
private fun optionShape(index: Int, count: Int, sideBySide: Boolean, selected: Boolean): RoundedCornerShape {
    val first = if (selected || index == 0) 24.dp else 10.dp
    val last = if (selected || index == count - 1) 24.dp else 10.dp
    return if (sideBySide) {
        RoundedCornerShape(topStart = first, bottomStart = first, topEnd = last, bottomEnd = last)
    } else {
        RoundedCornerShape(topStart = first, topEnd = first, bottomStart = last, bottomEnd = last)
    }
}

@Composable
private fun AppearanceButton(
    label: String,
    selected: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.semantics { role = Role.RadioButton },
        shape = shape,
        color = if (selected) colors.primary else colors.background,
        contentColor = if (selected) colors.onPrimary else colors.onBackground,
    ) {
        Box(Modifier.heightIn(min = 48.dp).padding(OptionPadding), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun OptionRow(
    icon: DrawableResource,
    title: StringResource,
    detail: StringResource? = null,
    /** Mostra a seta de que se vai para outro ecrã. */
    opensScreen: Boolean = false,
    isDanger: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = if (isDanger) colors.error else colors.primary,
        )
        OptionText(
            title = stringResource(title),
            detail = detail?.let { stringResource(it) },
            titleColor = if (isDanger) colors.error else colors.onSecondaryContainer,
            modifier = Modifier.weight(1f),
        )
        if (opensScreen) {
            Icon(
                painter = painterResource(Res.drawable.ic_chevron),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OptionText(title: String, detail: String?, titleColor: Color, modifier: Modifier) {
    Column(modifier) {
        Text(
            text = title,
            color = titleColor,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        if (detail != null) {
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

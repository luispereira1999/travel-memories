/**
 * Campo de texto da app: nome por cima, e ajuda ou erro por baixo.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.access_hide_password
import com.ipca.travelmemories.resources.access_show_password
import com.ipca.travelmemories.resources.ic_alert
import com.ipca.travelmemories.resources.ic_eye
import com.ipca.travelmemories.resources.ic_eye_off
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    /** O que o telemóvel pode preencher sozinho. */
    contentType: ContentType? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    BasicTextField(
        state = state,
        modifier = modifier.fieldSemantics(error, contentType),
        textStyle = fieldTextStyle(),
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = TextFieldLineLimits.SingleLine,
        interactionSource = interactions,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorator = { innerField -> FieldFrame(label, focused, hint = null, error, innerField = innerField) },
    )
}

/** Campo da palavra-passe, com o botão de a mostrar. Ao voltar ao ecrã, aparece sempre escondida. */
@Composable
fun AppPasswordField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    error: String? = null,
    contentType: ContentType = ContentType.Password,
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    var visible by remember { mutableStateOf(false) }
    BasicSecureTextField(
        state = state,
        modifier = modifier.fieldSemantics(error, contentType),
        textStyle = fieldTextStyle(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        onKeyboardAction = onKeyboardAction,
        interactionSource = interactions,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        decorator = { innerField ->
            FieldFrame(
                label = label,
                focused = focused,
                hint = hint,
                error = error,
                trailing = {
                    IconButton(onClick = { visible = !visible }, modifier = Modifier.size(48.dp)) {
                        Icon(
                            painter = painterResource(if (visible) Res.drawable.ic_eye_off else Res.drawable.ic_eye),
                            contentDescription = stringResource(
                                if (visible) Res.string.access_hide_password else Res.string.access_show_password,
                            ),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                innerField = innerField,
            )
        },
    )
}

/** Mensagem de erro com o sinal de aviso ao lado, para não depender só da cor. */
@Composable
fun ErrorText(text: String, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.error
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_alert), contentDescription = null, Modifier.size(20.dp), tint = color)
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
private fun fieldTextStyle(): TextStyle = MaterialTheme.typography.bodyLarge.copy(
    color = MaterialTheme.colorScheme.onSurface,
    fontSize = 18.sp,
    fontWeight = FontWeight.Medium,
)

private fun Modifier.fieldSemantics(error: String?, type: ContentType?) =
    fillMaxWidth().semantics(mergeDescendants = true) {
        if (error != null) error(error)
        if (type != null) contentType = type
    }

/** O nome e o erro estão dentro do campo, para quem usa leitor de ecrã os ouvir ao chegar a ele. */
@Composable
private fun FieldFrame(
    label: String,
    focused: Boolean,
    hint: String?,
    error: String?,
    trailing: @Composable (() -> Unit)? = null,
    innerField: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val border = when {
        error != null -> colors.error
        focused -> colors.primary
        else -> colors.outline
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 4.dp),
            color = colors.onSurface,
            style = MaterialTheme.typography.labelMedium,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .background(colors.surfaceContainerLowest, MaterialTheme.shapes.medium)
                .border(2.dp, border, MaterialTheme.shapes.medium)
                .padding(start = 18.dp, end = if (trailing == null) 18.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f).padding(vertical = 12.dp)) { innerField() }
            trailing?.invoke()
        }
        if (error != null) {
            // O leitor de ecrã já recebe o erro do próprio campo.
            ErrorText(error, Modifier.clearAndSetSemantics {})
        } else if (hint != null) {
            Text(
                text = hint,
                modifier = Modifier.padding(horizontal = 4.dp),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 15.sp),
            )
        }
    }
}

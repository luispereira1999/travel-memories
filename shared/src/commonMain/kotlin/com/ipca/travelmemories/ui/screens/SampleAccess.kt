/**
 * Provisório: respostas de exemplo e uma fila de botões para ver cada estado no telemóvel.
 * Com o Firebase ligado, este ficheiro sai e o AppNavigation chama os ecrãs diretamente.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ipca.travelmemories.access.AccessFailure
import com.ipca.travelmemories.access.AccessForm
import com.ipca.travelmemories.access.AccessService
import kotlinx.coroutines.delay

/** Mostra a fila de botões das respostas. */
private const val SHOW_ANSWER_SWITCH = true

/** O que o servidor de exemplo responde quando se carrega no botão do formulário. */
private enum class SampleAnswer(
    val label: String,
    val failure: AccessFailure?,
    val forms: List<AccessForm> = AccessForm.entries,
) {
    Success("Corre bem", null),
    WrongCredentials(
        "Dados errados",
        AccessFailure.WrongCredentials,
        listOf(AccessForm.SignIn, AccessForm.EditAccount, AccessForm.ChangePassword, AccessForm.DeleteAccount),
    ),
    EmailInUse("Email já usado", AccessFailure.EmailInUse, listOf(AccessForm.SignUp)),
    Offline("Sem internet", AccessFailure.Offline),
    Server("Falha do servidor", AccessFailure.Server),
    TooManyAttempts("Muitas tentativas", AccessFailure.TooManyAttempts),
}

/** Fila de botões para trocar de caso. */
@Composable
internal fun <T> SampleChips(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            FilterChip(selected = option == selected, onClick = { onSelect(option) }, label = { Text(label(option)) })
        }
    }
}

object SampleAccess : AccessService {
    private var answer by mutableStateOf(SampleAnswer.Success)

    override suspend fun signIn(email: String, password: String) = reply(AccessForm.SignIn)

    override suspend fun signUp(name: String, email: String, password: String) = reply(AccessForm.SignUp)

    override suspend fun sendRecovery(email: String) = reply(AccessForm.Recover)

    override suspend fun changeName(name: String) = reply(AccessForm.EditName)

    override suspend fun changeEmail(name: String, newEmail: String, password: String) = reply(AccessForm.EditAccount)

    override suspend fun resendEmailChange(newEmail: String) = reply(AccessForm.ResendEmailChange)

    override suspend fun changePassword(current: String, new: String) = reply(AccessForm.ChangePassword)

    override suspend fun deleteAccount(password: String?) =
        reply(if (password == null) AccessForm.DeleteGoogleAccount else AccessForm.DeleteAccount)

    private suspend fun reply(form: AccessForm): AccessFailure? {
        // Sem internet sabe-se logo; o resto demora o suficiente para se ver o botão a enviar.
        if (answer != SampleAnswer.Offline) delay(1_500)
        return answer.failure.takeIf { form in answer.forms }
    }

    @Composable
    fun Frame(form: AccessForm, screen: @Composable () -> Unit) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            if (SHOW_ANSWER_SWITCH) {
                SampleChips(SampleAnswer.entries.filter { form in it.forms }, answer, { it.label }) { answer = it }
            }
            Box(Modifier.weight(1f)) { screen() }
        }
    }
}

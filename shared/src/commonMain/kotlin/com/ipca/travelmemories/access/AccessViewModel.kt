/**
 * Estado de um formulário de acesso, que se mantém ao rodar o telemóvel e ao abrir outro ecrã por cima.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.access

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class AccessViewModel(private val form: AccessForm, private val service: AccessService) : ViewModel() {

    /** As palavras-passe ficam só em memória. O nome e o email guardam-se no ecrã, com o resto do estado dele. */
    val password = TextFieldState()
    val newPassword = TextFieldState()

    var attempt by mutableStateOf<AccessAttempt?>(null)
        private set

    var sending by mutableStateOf(false)
        private set

    /** Sobe a cada tentativa falhada, para o ecrã vibrar e levar a pessoa ao erro. */
    var rejections by mutableIntStateOf(0)
        private set

    var succeeded by mutableStateOf(false)
        private set

    fun submit(
        name: String = "",
        email: String = "",
        /** Ao editar a conta, só se sabe ao carregar no botão se é preciso a palavra-passe. */
        form: AccessForm = this.form,
    ) {
        if (sending) return
        val input = AccessInput(name, email, password.text.toString(), newPassword.text.toString())
        val checked = AccessAttempt(form, input)
        if (checked.firstWrongField != null) {
            reject(checked)
            return
        }
        attempt = null
        sending = true
        viewModelScope.launch {
            val failure = when (form) {
                AccessForm.SignIn -> service.signIn(input.email, input.password)
                AccessForm.SignUp -> service.signUp(input.name, input.email, input.password)
                AccessForm.Recover -> service.sendRecovery(input.email)
                AccessForm.EditName -> service.changeName(input.name)
                AccessForm.EditAccount -> service.changeEmail(input.name, input.email, input.password)
                AccessForm.ResendEmailChange -> service.resendEmailChange(input.email)
                AccessForm.ChangePassword -> service.changePassword(input.password, input.newPassword)
                AccessForm.DeleteAccount -> service.deleteAccount(input.password)
                AccessForm.DeleteGoogleAccount -> service.deleteAccount(password = null)
            }
            sending = false
            if (failure == null) succeeded = true else reject(AccessAttempt(form, input, failure))
        }
    }

    /** O ecrã já tratou do sucesso. Sem isto, ao voltar atrás avançava outra vez sozinho. */
    fun successHandled() {
        succeeded = false
    }

    /** O formulário fechou-se ou já serviu. Ao voltar a ele, não traz a palavra-passe nem o erro de antes. */
    fun startOver() {
        if (sending) return
        password.clearText()
        newPassword.clearText()
        attempt = null
    }

    private fun reject(failed: AccessAttempt) {
        attempt = failed
        rejections++
    }
}

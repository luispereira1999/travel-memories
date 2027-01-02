/**
 * Testes de editar o nome e o email, e de mudar a palavra-passe.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.access

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EditAccountTest {
    private val dispatcher = StandardTestDispatcher()
    private val account = Account("Luís", "luis@exemplo.pt", SignInMethod.Email)

    private class FakeService(var failure: AccessFailure? = null) : AccessService {
        val requests = mutableListOf<String>()

        private fun reply(request: String): AccessFailure? {
            requests += request
            return failure
        }

        override suspend fun signIn(email: String, password: String) = reply("signIn")
        override suspend fun signUp(name: String, email: String, password: String) = reply("signUp")
        override suspend fun sendRecovery(email: String) = reply("sendRecovery")
        override suspend fun changeName(name: String) = reply("name $name")
        override suspend fun changeEmail(name: String, newEmail: String, password: String) =
            reply("email $name $newEmail $password")

        override suspend fun resendEmailChange(newEmail: String) = reply("resend $newEmail")
        override suspend fun changePassword(current: String, new: String) = reply("password $current $new")
        override suspend fun deleteAccount(password: String?) = reply("deleteAccount")
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun onlyANewEmailAsksForThePassword() {
        assertEquals(AccessForm.EditName, editForm(account, AccessInput("Ana", " luis@exemplo.pt ")))
        assertEquals(AccessForm.EditAccount, editForm(account, AccessInput("Luís", "novo@exemplo.pt")))
        assertEquals(AccessForm.EditAccount, editForm(account, AccessInput("Luís", "")))
        val google = account.copy(method = SignInMethod.Google)
        assertEquals(AccessForm.EditName, editForm(google, AccessInput("Luís", "novo@exemplo.pt")))
    }

    @Test
    fun everyFieldOfTheAccountIsChecked() {
        val input = AccessInput(name = " ", email = "novo@exemplo")
        val attempt = AccessAttempt(AccessForm.EditAccount, input)
        assertEquals(
            listOf(AccessIssue.NameEmpty, AccessIssue.EmailInvalid, AccessIssue.PasswordEmpty),
            AccessForm.EditAccount.fields.map { attempt.issueAt(it, input) },
        )
    }

    @Test
    fun theNewPasswordNeedsEightCharactersButNotTheCurrentOne() {
        val input = AccessInput(password = "antiga", newPassword = "1234567")
        val attempt = AccessAttempt(AccessForm.ChangePassword, input)
        assertNull(attempt.issueAt(AccessField.Password, input))
        assertEquals(AccessIssue.PasswordShort, attempt.issueAt(AccessField.NewPassword, input))
        assertEquals(AccessField.NewPassword, attempt.firstWrongField)
        val fixed = AccessInput(password = "antiga", newPassword = "12345678")
        assertNull(attempt.issueAt(AccessField.NewPassword, fixed))
    }

    @Test
    fun aWrongPasswordIsOnlyAboutThePassword() {
        val input = AccessInput("Luís", "novo@exemplo.pt", "errada", "viagens2027")
        listOf(AccessForm.EditAccount, AccessForm.ChangePassword).forEach { form ->
            val attempt = AccessAttempt(form, input, AccessFailure.WrongCredentials)
            assertEquals(AccessIssue.WrongPassword, attempt.issueAt(AccessField.Password, input))
            assertEquals(AccessField.Password, attempt.firstWrongField)
        }
    }

    @Test
    fun theFormSentDecidesTheRequest() = runTest(dispatcher) {
        val service = FakeService()
        val model = AccessViewModel(AccessForm.EditAccount, service)
        model.submit("Ana", account.email, AccessForm.EditName)
        advanceUntilIdle()
        assertTrue(model.succeeded)
        model.successHandled()

        model.password.edit { append("viagens2026") }
        model.submit("Ana", "novo@exemplo.pt", AccessForm.EditAccount)
        advanceUntilIdle()
        assertEquals(listOf("name Ana", "email Ana novo@exemplo.pt viagens2026"), service.requests)
    }

    @Test
    fun thePasswordOnlyChangesWithBothFieldsRight() = runTest(dispatcher) {
        val service = FakeService()
        val model = AccessViewModel(AccessForm.ChangePassword, service)
        model.newPassword.edit { append("viagens2027") }
        model.submit()
        advanceUntilIdle()
        assertEquals(emptyList(), service.requests)
        assertFalse(model.succeeded)

        model.password.edit { append("viagens2026") }
        model.submit()
        advanceUntilIdle()
        assertEquals(listOf("password viagens2026 viagens2027"), service.requests)
        assertTrue(model.succeeded)

        model.startOver()
        assertEquals("", model.password.text.toString() + model.newPassword.text.toString())
    }
}

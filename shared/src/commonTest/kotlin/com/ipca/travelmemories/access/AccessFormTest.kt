/**
 * Testes das regras de entrar, criar conta, recuperar o acesso e apagar a conta.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.access

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccessFormTest {
    private val email = "luis@exemplo.pt"

    private fun issues(form: AccessForm, input: AccessInput, failure: AccessFailure? = null) =
        AccessAttempt(form, input, failure).let { attempt -> form.fields.map { attempt.issueAt(it, input) } }

    @Test
    fun emptySignInAsksForBothFields() {
        assertEquals(
            listOf(AccessIssue.EmailEmpty, AccessIssue.PasswordEmpty),
            issues(AccessForm.SignIn, AccessInput()),
        )
    }

    @Test
    fun signInAcceptsAShortPassword() {
        assertEquals(listOf(null, null), issues(AccessForm.SignIn, AccessInput(email = email, password = "123456")))
    }

    @Test
    fun signUpNeedsNameAndEightCharacters() {
        assertEquals(
            listOf(AccessIssue.NameEmpty, null, AccessIssue.PasswordShort),
            issues(AccessForm.SignUp, AccessInput(name = "  ", email = email, password = "1234567")),
        )
        assertEquals(
            listOf(null, null, null),
            issues(AccessForm.SignUp, AccessInput(name = "Luís", email = email, password = "12345678")),
        )
    }

    @Test
    fun recoverOnlyLooksAtTheEmail() {
        assertEquals(listOf<AccessIssue?>(null), issues(AccessForm.Recover, AccessInput(email = email)))
    }

    @Test
    fun spacesAroundTheEmailDoNotCount() {
        val input = AccessInput(email = " $email ", password = " a ")
        assertEquals(email, input.email)
        assertEquals(" a ", input.password)
    }

    @Test
    fun obviousEmailMistakesAreCaught() {
        listOf("luis", "luis@", "@exemplo.pt", "luis@exemplo", "luis@exemplo.", "luis@.pt", "a@b@c.pt", "lu is@exemplo.pt")
            .forEach { assertFalse(looksLikeEmail(it), it) }
        listOf(email, "luis+viagens@mail.exemplo.pt").forEach { assertTrue(looksLikeEmail(it), it) }
    }

    @Test
    fun errorLeavesWhenTheFieldChanges() {
        val attempt = AccessAttempt(AccessForm.SignUp, AccessInput(email = email, password = "12345678"))
        assertNull(attempt.issueAt(AccessField.Name, AccessInput(name = "L")))
    }

    @Test
    fun wrongCredentialsLeaveWhenEitherFieldChanges() {
        val input = AccessInput(email = email, password = "errada")
        val attempt = AccessAttempt(AccessForm.SignIn, input, AccessFailure.WrongCredentials)
        assertEquals(AccessField.Password, attempt.firstWrongField)
        assertEquals(AccessIssue.WrongCredentials, attempt.issueAt(AccessField.Password, input))
        assertNull(attempt.issueAt(AccessField.Password, AccessInput(email = email, password = "certa")))
        assertNull(attempt.issueAt(AccessField.Password, AccessInput(email = "outro@exemplo.pt", password = "errada")))
    }

    @Test
    fun deletingAsksOnlyForThePassword() {
        assertEquals(listOf<AccessIssue?>(AccessIssue.PasswordEmpty), issues(AccessForm.DeleteAccount, AccessInput()))
        val input = AccessInput(password = "errada")
        assertEquals(listOf<AccessIssue?>(null), issues(AccessForm.DeleteAccount, input))
        assertEquals(
            listOf<AccessIssue?>(AccessIssue.WrongPassword),
            issues(AccessForm.DeleteAccount, input, AccessFailure.WrongCredentials),
        )
    }

    @Test
    fun deletingAGoogleAccountAsksForNothing() {
        assertNull(AccessAttempt(AccessForm.DeleteGoogleAccount, AccessInput()).firstWrongField)
    }

    @Test
    fun theInitialComesFromTheNameOrTheEmail() {
        assertEquals("L", Account(" luís", email, SignInMethod.Email).initial)
        assertEquals("L", Account(" ", email, SignInMethod.Google).initial)
    }

    @Test
    fun emailInUseShowsOnTheEmail() {
        val input = AccessInput(name = "Luís", email = email, password = "12345678")
        assertEquals(
            listOf(null, AccessIssue.EmailInUse, null),
            issues(AccessForm.SignUp, input, AccessFailure.EmailInUse),
        )
    }

    @Test
    fun serverProblemsBelongToNoField() {
        listOf(AccessFailure.Offline, AccessFailure.Server, AccessFailure.TooManyAttempts).forEach {
            assertNull(AccessAttempt(AccessForm.Recover, AccessInput(email = email), it).firstWrongField)
        }
    }
}

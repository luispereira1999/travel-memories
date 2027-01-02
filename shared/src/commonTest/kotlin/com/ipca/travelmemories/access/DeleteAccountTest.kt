/**
 * Testes de apagar a conta: o que se diz que desaparece, e o que se apaga mesmo.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.access

import com.ipca.travelmemories.photos.FakePhotoStore
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.trips.MemoryTripStore
import com.ipca.travelmemories.trips.TextDraft
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.trips.deleteEverything
import com.ipca.travelmemories.ui.screens.AccountContents
import com.ipca.travelmemories.ui.screens.AccountLoss
import com.ipca.travelmemories.ui.screens.accountLosses
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteAccountTest {
    private val dispatcher = StandardTestDispatcher()

    private class FakeService(var failure: AccessFailure? = null) : AccessService {
        val passwords = mutableListOf<String?>()
        override suspend fun signIn(email: String, password: String) = failure
        override suspend fun signUp(name: String, email: String, password: String) = failure
        override suspend fun sendRecovery(email: String) = failure
        override suspend fun changeName(name: String) = failure
        override suspend fun changeEmail(name: String, newEmail: String, password: String) = failure
        override suspend fun resendEmailChange(newEmail: String) = failure
        override suspend fun changePassword(current: String, new: String) = failure
        override suspend fun deleteAccount(password: String?): AccessFailure? {
            passwords += password
            return failure
        }
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun onlyWhatExistsIsListed() {
        assertEquals(emptyList(), accountLosses(AccountContents(trips = 0, countries = 0, photos = 0), hasDriveCopy = false))
        assertEquals(
            listOf(AccountLoss.Trips),
            accountLosses(AccountContents(trips = 1, countries = 0, photos = 0), hasDriveCopy = false),
        )
        assertEquals(
            AccountLoss.entries.toList(),
            accountLosses(AccountContents(trips = 4, countries = 3, photos = 9), hasDriveCopy = true),
        )
    }

    @Test
    fun nothingIsAskedWithoutAPassword() = runTest(dispatcher) {
        val service = FakeService()
        val model = AccessViewModel(AccessForm.DeleteAccount, service)
        model.submit()
        advanceUntilIdle()
        assertEquals(emptyList(), service.passwords)
        assertFalse(model.succeeded)
        assertEquals(1, model.rejections)
    }

    @Test
    fun aFailureIsNotASuccess() = runTest(dispatcher) {
        val service = FakeService(AccessFailure.Server)
        val model = AccessViewModel(AccessForm.DeleteGoogleAccount, service)
        model.submit()
        advanceUntilIdle()
        assertEquals(listOf<String?>(null), service.passwords)
        assertFalse(model.succeeded)
        assertEquals(AccessFailure.Server, model.attempt?.failure)

        service.failure = null
        model.submit()
        advanceUntilIdle()
        assertTrue(model.succeeded)
    }

    @Test
    fun closingForgetsThePasswordButNotWhileSending() = runTest(dispatcher) {
        val model = AccessViewModel(AccessForm.DeleteAccount, FakeService(AccessFailure.WrongCredentials))
        model.password.edit { append("errada") }
        model.submit()
        model.startOver()
        assertEquals("errada", model.password.text.toString())
        advanceUntilIdle()
        model.startOver()
        assertEquals("", model.password.text.toString())
        assertNull(model.attempt)
    }

    @Test
    fun nothingIsLeftOnThePhone() {
        val day = LocalDate(2027, 4, 3)
        val files = FakePhotoStore().apply {
            kept += listOf("capa.jpg", "1.jpg")
            drafts += "esquecida.jpg"
        }
        val store = MemoryTripStore(
            trips = listOf(Trip("a", "Itália", emptyList(), day, day, "EUR", Photo("capa.jpg"))),
            days = mapOf("a" to listOf(TripDay(day, listOf(Photo("1.jpg"))))),
        )
        store.keepTextDraft("a", day, TextDraft("Por acabar", day))
        deleteEverything(store, files)
        assertEquals(emptyList(), store.trips.value)
        assertEquals(emptyMap(), store.days.value)
        assertEquals(emptySet(), store.draftDays("a"))
        assertEquals(emptySet(), files.kept + files.drafts)
    }
}

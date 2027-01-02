/**
 * Provisório: uma conta de exemplo e uma fila de botões para ver cada caso do perfil no telemóvel.
 * Com o Firebase ligado, este ficheiro sai e o AppNavigation chama o ProfileScreen.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ipca.travelmemories.access.AccessForm
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.access.Account
import com.ipca.travelmemories.access.SignInMethod
import com.ipca.travelmemories.photos.DriveCopy
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.trips.countriesVisited
import com.ipca.travelmemories.trips.deleteEverything
import com.ipca.travelmemories.trips.tripPhotos
import com.ipca.travelmemories.ui.readToday
import com.ipca.travelmemories.ui.rememberToday
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import kotlinx.datetime.minus

private val Luis = Account("Luís", "luis@exemplo.pt", SignInMethod.Email)
private val Copied = DriveCopy(isOn = true, last = readToday().atTime(LocalTime(9, 12)))

private enum class SampleAccount(val label: String, val account: Account, val driveCopy: DriveCopy?) {
    Email("Com email", Luis, Copied),
    Google("Com Google", Luis.copy(method = SignInMethod.Google), Copied),
    NoDrive("Sem Drive", Luis, null),
    OldCopy("Cópia antiga", Luis, Copied.copy(last = readToday().minus(40, DateTimeUnit.DAY).atTime(LocalTime(1, 5)))),
    LongName(
        "Nome comprido",
        Account("Maria da Conceição Albuquerque", "maria.conceicao.albuquerque@exemplo.pt", SignInMethod.Email),
        Copied.copy(last = null),
    ),
}

object SampleProfile {
    private var case by mutableStateOf(SampleAccount.Email)
    private var driveCopy by mutableStateOf(case.driveCopy)
    var account by mutableStateOf(case.account)
        private set

    val initial: String get() = account.initial

    fun rename(name: String) {
        account = account.copy(name = name)
    }

    @Composable
    fun Screen(
        onBack: () -> Unit,
        onEdit: () -> Unit,
        onPassword: () -> Unit,
        onSignedOut: () -> Unit,
        passwordChanged: Boolean,
        onPasswordChangedShown: () -> Unit,
    ) {
        val photos = rememberPhotoStore()
        val form = when (account.method) {
            SignInMethod.Email -> AccessForm.DeleteAccount
            SignInMethod.Google -> AccessForm.DeleteGoogleAccount
        }
        // Depois de apagar, o que estava à vista não muda enquanto o ecrã fecha.
        var last by remember { mutableStateOf<AccountContents?>(null) }
        val contents = last ?: currentContents()
        SampleAccess.Frame(form) {
            Column {
                SampleChips(SampleAccount.entries, case, { it.label }) {
                    case = it
                    driveCopy = it.driveCopy
                    account = it.account
                }
                Box(Modifier.weight(1f)) {
                    ProfileScreen(
                        account = account,
                        contents = contents,
                        driveCopy = driveCopy,
                        deletion = viewModel(key = form.name) { AccessViewModel(form, SampleAccess) },
                        actions = ProfileActions(
                            onBack = onBack,
                            onEdit = onEdit,
                            onPassword = onPassword,
                            onDriveCopy = { driveCopy = driveCopy?.copy(isOn = it) },
                            onSignOut = onSignedOut,
                            onDeleted = {
                                last = contents
                                deleteEverything(SampleTripStore, photos)
                                onSignedOut()
                            },
                        ),
                        passwordChanged = passwordChanged,
                        onPasswordChangedShown = onPasswordChangedShown,
                    )
                }
            }
        }
    }

    /** As mesmas viagens que estão à vista em "As tuas viagens". */
    @Composable
    private fun currentContents(): AccountContents {
        val trips = sampleTripsShown()
        val days by SampleTripStore.days.collectAsState()
        val world = rememberWorld()
        val today = rememberToday()
        return AccountContents(
            trips = trips.size,
            countries = remember(trips, world, today) { if (world == null) 0 else countriesVisited(trips, world, today) },
            photos = trips.sumOf { tripPhotos(it, days[it.id].orEmpty()).size },
        )
    }
}

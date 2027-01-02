/**
 * Lista dos ecrãs da app.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/**
 * Os ecrãs da app. "Ainda sem viagens" e "Remover foto" não estão aqui por serem estados de [Trips] e de
 * [Photo], e os dias, as fotos e as despesas são separadores de [Trip].
 */
@Serializable
sealed interface AppRoute : NavKey {
    @Serializable data object Welcome : AppRoute
    @Serializable data object SignIn : AppRoute
    @Serializable data object SignUp : AppRoute

    /**
     * Leva o email que já estava escrito ao entrar, para não o pedir outra vez. Também se abre ao mudar a
     * palavra-passe: aí a sessão está aberta, e no fim volta-se ao perfil.
     */
    @Serializable data class Recover(val email: String, val signedIn: Boolean = false) : AppRoute
    @Serializable data class RecoverSent(val email: String, val signedIn: Boolean = false) : AppRoute
    @Serializable data object Trips : AppRoute
    @Serializable data object NewTrip : AppRoute
    @Serializable data object Profile : AppRoute
    @Serializable data object EditAccount : AppRoute
    @Serializable data class EmailChangeSent(val email: String) : AppRoute
    @Serializable data object ChangePassword : AppRoute
    @Serializable data class Trip(val tripId: String) : AppRoute
    @Serializable data class EditTrip(val tripId: String) : AppRoute

    /** Como os dois seguintes, leva o dia que estava à vista. */
    @Serializable data class AddPhotos(val tripId: String, val date: LocalDate) : AppRoute
    @Serializable data class DiaryEntry(val tripId: String, val date: LocalDate) : AppRoute
    @Serializable data class NewExpense(val tripId: String, val date: LocalDate) : AppRoute
    @Serializable data class EditExpense(val tripId: String, val expenseId: String) : AppRoute
    @Serializable data class Photo(val tripId: String, val photoId: String) : AppRoute
}

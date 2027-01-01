package com.ipca.travelmemories.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Os ecrãs da app. "Ainda sem viagens" e "Remover foto" não estão aqui por serem estados de [Trips] e de
 * [Photo], e os dias, as fotos e as despesas são separadores de [Trip].
 */
@Serializable
sealed interface AppRoute : NavKey {
    @Serializable data object Welcome : AppRoute
    @Serializable data object SignIn : AppRoute
    @Serializable data object Trips : AppRoute
    @Serializable data object NewTrip : AppRoute
    @Serializable data object Profile : AppRoute
    @Serializable data class Trip(val tripId: String) : AppRoute
    @Serializable data class AddPhotos(val tripId: String) : AppRoute
    @Serializable data class Photo(val tripId: String, val photoId: String) : AppRoute
    @Serializable data class DiaryEntry(val tripId: String) : AppRoute
    @Serializable data class NewExpense(val tripId: String) : AppRoute
}

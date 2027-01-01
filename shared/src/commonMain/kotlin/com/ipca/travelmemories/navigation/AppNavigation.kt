// O "subclassesOfSealed" ainda é experimental, mas é a forma recomendada na documentação do Navigation 3.
@file:OptIn(ExperimentalSerializationApi::class)

package com.ipca.travelmemories.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.add_photos_save
import com.ipca.travelmemories.resources.add_photos_title
import com.ipca.travelmemories.resources.diary_save
import com.ipca.travelmemories.resources.diary_title
import com.ipca.travelmemories.resources.expense_save
import com.ipca.travelmemories.resources.expense_title
import com.ipca.travelmemories.resources.new_trip_save
import com.ipca.travelmemories.resources.new_trip_title
import com.ipca.travelmemories.resources.photo_title
import com.ipca.travelmemories.resources.profile_sign_out
import com.ipca.travelmemories.resources.profile_title
import com.ipca.travelmemories.resources.sign_in_submit
import com.ipca.travelmemories.resources.sign_in_title
import com.ipca.travelmemories.ui.components.ButtonKind
import com.ipca.travelmemories.ui.components.HeaderExit
import com.ipca.travelmemories.ui.screens.PlaceholderScreen
import com.ipca.travelmemories.ui.screens.TripScreen
import com.ipca.travelmemories.ui.screens.SampleTripsScreen
import com.ipca.travelmemories.ui.screens.WelcomeScreen
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclassesOfSealed

// O iOS não tem reflexão: sem este registo, a pilha de ecrãs não se consegue guardar e repor.
private val savedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) { subclassesOfSealed<AppRoute>() }
    }
}

// Provisório: enquanto não há dados, todas as viagens abertas são esta.
private const val SAMPLE_TRIP_ID = "exemplo"
private const val SAMPLE_PHOTO_ID = "exemplo"

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(savedStateConfiguration, AppRoute.Welcome)
    val navigator = remember(backStack) { Navigator(backStack) }

    NavDisplay(
        backStack = backStack,
        onBack = navigator::back,
        transitionSpec = appTransitionSpec(),
        popTransitionSpec = appPopTransitionSpec(),
        entryProvider = { key -> NavEntry(key) { Screen(key as AppRoute, navigator) } },
    )
}

@Composable
private fun Screen(route: AppRoute, navigator: Navigator) {
    when (route) {
        AppRoute.Welcome -> WelcomeScreen(
            onContinueWithGoogle = { navigator.restartAt(AppRoute.Trips) },
            onContinueWithEmail = { navigator.open(AppRoute.SignIn) },
        )

        AppRoute.SignIn -> PlaceholderScreen(
            title = Res.string.sign_in_title,
            exit = HeaderExit.Back,
            onExit = navigator::back,
            action = Res.string.sign_in_submit,
            onAction = { navigator.restartAt(AppRoute.Trips) },
        )

        AppRoute.Trips -> SampleTripsScreen(
            onOpenProfile = { navigator.open(AppRoute.Profile) },
            onCreateTrip = { navigator.open(AppRoute.NewTrip) },
            onOpenTrip = { tripId -> navigator.open(AppRoute.Trip(tripId)) },
        )

        AppRoute.NewTrip -> PlaceholderScreen(
            title = Res.string.new_trip_title,
            exit = HeaderExit.Cancel,
            onExit = navigator::back,
            action = Res.string.new_trip_save,
            actionKind = ButtonKind.Create,
            onAction = { navigator.replaceCurrent(AppRoute.Trip(SAMPLE_TRIP_ID)) },
        )

        is AppRoute.Trip -> TripScreen(
            onBack = navigator::back,
            onAddPhotos = { navigator.open(AppRoute.AddPhotos(route.tripId)) },
            onOpenPhoto = { navigator.open(AppRoute.Photo(route.tripId, SAMPLE_PHOTO_ID)) },
            onWriteDiary = { navigator.open(AppRoute.DiaryEntry(route.tripId)) },
            onAddExpense = { navigator.open(AppRoute.NewExpense(route.tripId)) },
        )

        is AppRoute.AddPhotos -> PlaceholderScreen(
            title = Res.string.add_photos_title,
            exit = HeaderExit.Cancel,
            onExit = navigator::back,
            action = Res.string.add_photos_save,
            onAction = navigator::back,
        )

        is AppRoute.Photo -> PlaceholderScreen(
            title = Res.string.photo_title,
            exit = HeaderExit.Back,
            onExit = navigator::back,
        )

        is AppRoute.DiaryEntry -> PlaceholderScreen(
            title = Res.string.diary_title,
            exit = HeaderExit.Cancel,
            onExit = navigator::back,
            action = Res.string.diary_save,
            onAction = navigator::back,
        )

        is AppRoute.NewExpense -> PlaceholderScreen(
            title = Res.string.expense_title,
            exit = HeaderExit.Cancel,
            onExit = navigator::back,
            action = Res.string.expense_save,
            onAction = navigator::back,
        )

        AppRoute.Profile -> PlaceholderScreen(
            title = Res.string.profile_title,
            exit = HeaderExit.Back,
            onExit = navigator::back,
            action = Res.string.profile_sign_out,
            actionKind = ButtonKind.Secondary,
            onAction = { navigator.restartAt(AppRoute.Welcome) },
        )
    }
}

/**
 * Liga cada rota ao seu ecrã.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
// O "subclassesOfSealed" ainda é experimental, mas é a forma recomendada na documentação do Navigation 3.
@file:OptIn(ExperimentalSerializationApi::class)

package com.ipca.travelmemories.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.ipca.travelmemories.access.AccessForm
import com.ipca.travelmemories.access.AccessViewModel
import com.ipca.travelmemories.photos.rememberPhotoStore
import com.ipca.travelmemories.resources.Res
import com.ipca.travelmemories.resources.email_change_body
import com.ipca.travelmemories.resources.email_change_title
import com.ipca.travelmemories.resources.email_change_until
import com.ipca.travelmemories.resources.profile_back
import com.ipca.travelmemories.resources.recover_sent_back
import com.ipca.travelmemories.resources.recover_sent_body
import com.ipca.travelmemories.resources.recover_sent_title
import com.ipca.travelmemories.trips.Removal
import com.ipca.travelmemories.trips.TripFocus
import com.ipca.travelmemories.trips.dayAfterAdding
import com.ipca.travelmemories.ui.LocalCoverTransition
import com.ipca.travelmemories.ui.screens.ChangePasswordScreen
import com.ipca.travelmemories.ui.screens.EditAccountScreen
import com.ipca.travelmemories.ui.screens.EmailSentScreen
import com.ipca.travelmemories.ui.screens.PhotosOnlyHereSheet
import com.ipca.travelmemories.ui.screens.PrepareSamplePhotos
import com.ipca.travelmemories.ui.screens.RecoverScreen
import com.ipca.travelmemories.ui.screens.SampleAccess
import com.ipca.travelmemories.ui.screens.SampleAddPhotosScreen
import com.ipca.travelmemories.ui.screens.SampleDiaryScreen
import com.ipca.travelmemories.ui.screens.SampleEditTripScreen
import com.ipca.travelmemories.ui.screens.SampleExpenseScreen
import com.ipca.travelmemories.ui.screens.SamplePhotoScreen
import com.ipca.travelmemories.ui.screens.SampleProfile
import com.ipca.travelmemories.ui.screens.SampleTripScreen
import com.ipca.travelmemories.ui.screens.SampleTripStore
import com.ipca.travelmemories.ui.screens.SampleTripsScreen
import com.ipca.travelmemories.ui.screens.SignInScreen
import com.ipca.travelmemories.ui.screens.SignUpScreen
import com.ipca.travelmemories.ui.screens.TripFormScreen
import com.ipca.travelmemories.ui.screens.WelcomeScreen
import kotlinx.datetime.LocalDate
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclassesOfSealed
import org.jetbrains.compose.resources.stringResource

// O iOS não tem reflexão: sem este registo, a pilha de ecrãs não se consegue guardar e repor.
private val savedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) { subclassesOfSealed<AppRoute>() }
    }
}

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(savedStateConfiguration, AppRoute.Welcome)
    val navigator = remember(backStack) { Navigator(backStack) }
    var photosNotice by rememberSaveable { mutableStateOf(PhotosNotice.NotYet) }
    PrepareSamplePhotos()
    val photoStore = rememberPhotoStore()
    val removal = viewModel { Removal(SampleTripStore, photoStore) }

    val news = remember { News() }
    SharedTransitionLayout {
        CompositionLocalProvider(LocalCoverTransition provides this) {
            Screens(
                backStack = backStack,
                navigator = navigator,
                news = news,
                removal = removal,
                onPhotosSaved = { if (photosNotice == PhotosNotice.NotYet) photosNotice = PhotosNotice.Open },
            )
        }
    }
    if (photosNotice == PhotosNotice.Open) PhotosOnlyHereSheet(onDismiss = { photosNotice = PhotosNotice.Seen })
}

/** O aviso de que as fotos estão só neste telemóvel. Por agora volta a cada arranque: falta onde guardar que já se viu. */
private enum class PhotosNotice { NotYet, Open, Seen }

/**
 * O que um ecrã acabou de guardar e o anterior ainda tem de mostrar. Lê-se dentro de cada ecrã, porque um que já
 * está aberto não recebe valores novos da navegação: ao anular, não se ia até ao que voltou.
 */
private class News {
    /** A viagem acabada de criar, até a lista a mostrar. */
    var tripId by mutableStateOf<String?>(null)

    /** O dia que recebeu fotos, a última foto vista, a despesa ou o texto guardado, até a viagem o mostrar. */
    var focus by mutableStateOf<TripFocus?>(null)

    /** A palavra-passe acabou de mudar, até o perfil o dizer. */
    var passwordChanged by mutableStateOf(false)
}

@Composable
private fun Screens(
    backStack: NavBackStack<NavKey>,
    navigator: Navigator,
    news: News,
    removal: Removal,
    onPhotosSaved: () -> Unit,
) {
    NavDisplay(
        backStack = backStack,
        // Cada ecrã guarda o seu estado e o seu ViewModel enquanto está na pilha. Ao sair dela, limpam-se
        // os dois, e é assim que uma palavra-passe escrita não fica esquecida em memória.
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        onBack = navigator::back,
        transitionSpec = appTransitionSpec(),
        popTransitionSpec = appPopTransitionSpec(),
        entryProvider = { key -> NavEntry(key) { Screen(key as AppRoute, navigator, news, removal, onPhotosSaved) } },
    )
}

@Composable
private fun Screen(
    route: AppRoute,
    navigator: Navigator,
    news: News,
    removal: Removal,
    onPhotosSaved: () -> Unit,
) {
    when (route) {
        AppRoute.Welcome -> WelcomeScreen(
            onContinueWithGoogle = { navigator.restartAt(AppRoute.Trips) },
            onContinueWithEmail = { navigator.open(AppRoute.SignIn) },
        )

        AppRoute.SignIn -> AccessFrame(AccessForm.SignIn) { model ->
            SignInScreen(
                model = model,
                onBack = navigator::back,
                onSignedIn = { navigator.restartAt(AppRoute.Trips) },
                onForgotPassword = { email -> navigator.open(AppRoute.Recover(email)) },
                onCreateAccount = { navigator.open(AppRoute.SignUp) },
            )
        }

        AppRoute.SignUp -> AccessFrame(AccessForm.SignUp) { model ->
            SignUpScreen(
                model = model,
                onBack = navigator::back,
                onSignedUp = { navigator.restartAt(AppRoute.Trips) },
            )
        }

        is AppRoute.Recover -> AccessFrame(AccessForm.Recover) { model ->
            RecoverScreen(
                model = model,
                initialEmail = route.email,
                onBack = navigator::back,
                onSent = { email -> navigator.open(AppRoute.RecoverSent(email, route.signedIn)) },
            )
        }

        is AppRoute.RecoverSent -> AccessFrame(AccessForm.Recover) { model ->
            EmailSentScreen(
                model = model,
                email = route.email,
                title = stringResource(Res.string.recover_sent_title),
                paragraphs = listOf(stringResource(Res.string.recover_sent_body, route.email)),
                leave = stringResource(if (route.signedIn) Res.string.profile_back else Res.string.recover_sent_back),
                onBack = navigator::back,
                onLeave = { navigator.backTo(if (route.signedIn) AppRoute.Profile else AppRoute.SignIn) },
            )
        }

        AppRoute.Trips -> SampleTripsScreen(
            onOpenProfile = { navigator.open(AppRoute.Profile) },
            onCreateTrip = { navigator.open(AppRoute.NewTrip) },
            onOpenTrip = { tripId -> navigator.open(AppRoute.Trip(tripId)) },
            newTripId = news.tripId,
            onNewTripShown = { news.tripId = null },
        )

        AppRoute.NewTrip -> TripFormScreen(
            onLeave = navigator::back,
            onSave = { trip ->
                SampleTripStore.add(trip)
                news.tripId = trip.id
                navigator.back()
            },
        )

        is AppRoute.Trip -> SampleTripScreen(
            tripId = route.tripId,
            onBack = navigator::back,
            onEdit = { navigator.open(AppRoute.EditTrip(route.tripId)) },
            onAddPhotos = { navigator.open(AppRoute.AddPhotos(route.tripId, it)) },
            onWriteDiary = { navigator.open(AppRoute.DiaryEntry(route.tripId, it)) },
            onAddExpense = { navigator.open(AppRoute.NewExpense(route.tripId, it)) },
            onOpenPhoto = { navigator.open(AppRoute.Photo(route.tripId, it)) },
            onOpenExpense = { navigator.open(AppRoute.EditExpense(route.tripId, it)) },
            focus = news.focus,
            onFocusShown = { news.focus = null },
            removal = removal,
            onPutBack = { news.focus = it },
        )

        is AppRoute.EditTrip -> SampleEditTripScreen(route.tripId, removal, onBack = navigator::back)

        is AppRoute.AddPhotos -> SampleAddPhotosScreen(
            tripId = route.tripId,
            date = route.date,
            onLeave = navigator::back,
            onSaved = { days ->
                news.focus = TripFocus(dayAfterAdding(route.date, days))
                onPhotosSaved()
                navigator.back()
            },
        )

        is AppRoute.Photo -> SamplePhotoScreen(
            tripId = route.tripId,
            photoId = route.photoId,
            removal = removal,
            onBack = navigator::back,
            onShown = { news.focus = it },
        )

        is AppRoute.DiaryEntry -> SampleDiaryScreen(
            tripId = route.tripId,
            date = route.date,
            removal = removal,
            onBack = navigator::back,
            onAddPhotos = { navigator.open(AppRoute.AddPhotos(route.tripId, it)) },
            onSaved = {
                news.focus = it
                navigator.back()
            },
        )

        is AppRoute.NewExpense -> ExpenseFrame(route.tripId, route.date, null, navigator, news, removal)
        is AppRoute.EditExpense -> ExpenseFrame(route.tripId, null, route.expenseId, navigator, news, removal)

        AppRoute.Profile -> SampleProfile.Screen(
            onBack = navigator::back,
            onEdit = { navigator.open(AppRoute.EditAccount) },
            onPassword = { navigator.open(AppRoute.ChangePassword) },
            onSignedOut = { navigator.restartAt(AppRoute.Welcome) },
            passwordChanged = news.passwordChanged,
            onPasswordChangedShown = { news.passwordChanged = false },
        )

        AppRoute.EditAccount -> AccessFrame(AccessForm.EditAccount) { model ->
            EditAccountScreen(
                model = model,
                account = SampleProfile.account,
                onLeave = navigator::back,
                onSaved = { name ->
                    SampleProfile.rename(name)
                    navigator.back()
                },
                onEmailSent = { name, email ->
                    SampleProfile.rename(name)
                    navigator.open(AppRoute.EmailChangeSent(email))
                },
            )
        }

        is AppRoute.EmailChangeSent -> AccessFrame(AccessForm.ResendEmailChange) { model ->
            EmailSentScreen(
                model = model,
                email = route.email,
                title = stringResource(Res.string.email_change_title),
                paragraphs = listOf(
                    stringResource(Res.string.email_change_body, route.email),
                    stringResource(Res.string.email_change_until, SampleProfile.account.email),
                ),
                leave = stringResource(Res.string.profile_back),
                onBack = navigator::back,
                onLeave = { navigator.backTo(AppRoute.Profile) },
            )
        }

        AppRoute.ChangePassword -> AccessFrame(AccessForm.ChangePassword) { model ->
            ChangePasswordScreen(
                model = model,
                onLeave = navigator::back,
                onForgotPassword = { navigator.open(AppRoute.Recover(SampleProfile.account.email, signedIn = true)) },
                onChanged = {
                    news.passwordChanged = true
                    navigator.back()
                },
            )
        }
    }
}

@Composable
private fun ExpenseFrame(
    tripId: String,
    date: LocalDate?,
    expenseId: String?,
    navigator: Navigator,
    news: News,
    removal: Removal,
) = SampleExpenseScreen(
    tripId = tripId,
    date = date,
    expenseId = expenseId,
    removal = removal,
    onBack = navigator::back,
    onSaved = {
        news.focus = it
        navigator.back()
    },
)

/** Dá a cada formulário o seu estado e, por agora, as respostas de exemplo. */
@Composable
private fun AccessFrame(form: AccessForm, screen: @Composable (AccessViewModel) -> Unit) {
    val model = viewModel { AccessViewModel(form, SampleAccess) }
    SampleAccess.Frame(form) { screen(model) }
}

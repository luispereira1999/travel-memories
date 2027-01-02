/**
 * Testes das regras das viagens: formulário, ordem da lista, países e moedas.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.Photo
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TripRulesTest {
    private val start = LocalDate(2027, 4, 3)
    private val end = LocalDate(2027, 4, 16)
    private val filled = TripDraft(destination = " Japão ", start = start, end = end)

    @Test
    fun emptyDraftAsksForDestinationThenDates() {
        assertEquals(listOf(TripIssue.DestinationEmpty, TripIssue.DatesEmpty), TripDraft(destination = "  ").issues)
        assertNull(TripDraft().toTrip("1", "EUR"))
    }

    @Test
    fun anythingFilledInCountsAsTouched() {
        assertTrue(TripDraft(destination = " ").isUntouched)
        listOf(
            TripDraft(destination = "J"),
            TripDraft(cities = listOf("Roma")),
            TripDraft(pendingCity = "Ro"),
            TripDraft(start = start, end = end),
            TripDraft(chosenCurrency = "USD"),
            TripDraft(cover = Photo("capa.jpg")),
        ).forEach { assertFalse(it.isUntouched) }
    }

    @Test
    fun tripTakesTheSuggestedCurrencyUnlessAnotherWasChosen() {
        assertEquals("JPY", filled.toTrip("1", "JPY")?.currency)
        assertEquals("USD", filled.copy(chosenCurrency = "USD").toTrip("1", "JPY")?.currency)
        assertEquals("Japão", filled.toTrip("1", "JPY")?.destination)
    }

    @Test
    fun aCityLeftInTheFieldGoesIntoTheTrip() {
        val draft = filled.copy(cities = listOf("Tóquio"), pendingCity = " Quioto ")
        assertEquals(listOf("Tóquio", "Quioto"), draft.toTrip("1", "JPY")?.cities)
    }

    @Test
    fun repeatedAndEmptyCitiesAreIgnored() {
        assertEquals(listOf("Tóquio"), listOf("Tóquio").withCity("toquio").withCity("  "))
    }

    @Test
    fun aOneDayTripIsValid() {
        assertEquals(1, filled.copy(end = start).toTrip("1", "EUR")?.days)
        assertEquals(14, filled.toTrip("1", "EUR")?.days)
    }

    @Test
    fun theCoverGoesIntoTheTrip() {
        assertEquals(Photo("capa.jpg"), filled.copy(cover = Photo("capa.jpg")).toTrip("1", "EUR")?.cover)
        assertNull(filled.toTrip("1", "EUR")?.cover)
    }

    @Test
    fun editingOnlyCountsWhatReallyChanges() {
        val trip = filled.copy(cities = listOf("Tóquio"), cover = Photo("capa.jpg")).toTrip("1", "JPY")!!
        val same = TripDraft("Japão ", trip.cities, "", trip.start, trip.end, trip.currency, trip.cover)
        assertFalse(same.changes(trip))
        assertFalse(same.copy(pendingCity = "toquio").changes(trip))
        listOf(
            same.copy(destination = ""),
            same.copy(cities = emptyList()),
            same.copy(pendingCity = "Quioto"),
            same.copy(end = trip.start),
            same.copy(chosenCurrency = "EUR"),
            same.copy(cover = null),
        ).forEach { assertTrue(it.changes(trip)) }
    }

    private fun trip(id: String, from: LocalDate, to: LocalDate) = Trip(id, id, emptyList(), from, to, "EUR")
    private val today = LocalDate(2027, 1, 1)
    private val now = trip("agora", LocalDate(2026, 12, 29), LocalDate(2027, 1, 1))
    private val soon = trip("perto", LocalDate(2027, 1, 2), LocalDate(2027, 1, 2))
    private val later = trip("longe", LocalDate(2027, 8, 1), LocalDate(2027, 8, 9))
    private val recent = trip("recente", LocalDate(2026, 12, 20), LocalDate(2026, 12, 31))
    private val old = trip("antiga", LocalDate(2019, 1, 1), LocalDate(2019, 1, 5))

    @Test
    fun theTripUnderWayComesFirst() {
        val overview = tripsOverview(listOf(old, later, now, recent, soon), today)
        assertEquals(now, overview.highlight)
        assertEquals(listOf(soon, later), overview.upcoming)
        assertEquals(listOf(recent, old), overview.past)
    }

    @Test
    fun withoutOneUnderWayTheNextTakesItsPlace() {
        val overview = tripsOverview(listOf(later, soon), today)
        assertEquals(soon, overview.highlight)
        assertEquals(listOf(later), overview.upcoming)
        assertNull(tripsOverview(listOf(old), today).highlight)
    }

    private val world = World(
        countries = listOf(
            Country("JP", listOf("Japão", "Japan"), "JPY"),
            Country("GB", listOf("Reino Unido", "United Kingdom"), "GBP"),
            Country("IT", listOf("Itália", "Italy"), "EUR"),
            Country("CH", listOf("Suíça", "Switzerland"), "CHF"),
            Country("AQ", listOf("Antártida", "Antarctica"), null),
        ),
        currencies = listOf(
            CurrencyOption("ALL", "Lek albanês"),
            CurrencyOption("CHF", "Franco suíço"),
            CurrencyOption("EUR", "Euro"),
            CurrencyOption("GBP", "Libra esterlina"),
            CurrencyOption("JPY", "Iene japonês"),
            CurrencyOption("AFN", "Afegani"),
        ),
        phoneCurrency = "EUR",
    )

    @Test
    fun countriesAreKnownWithoutAccentsAndByCommonNames() {
        listOf("Japão", " japao ", "JAPAN").forEach { assertEquals("JP", world.countryNamed(it)?.code) }
        assertEquals("GB", world.countryNamed("Escócia")?.code)
        listOf("", "Jap", "Açores", "Japão e Coreia").forEach { assertNull(world.countryNamed(it)) }
        assertNotNull(world.countryNamed("Antártida"))
    }

    @Test
    fun onlyKnownCountriesAlreadyVisitedCount() {
        val before = LocalDate(2027, 1, 10)
        fun went(destination: String) = trip(destination, before, before)
        // O Japão repete-se, a Escócia fica no Reino Unido, os Açores não são um país e a Itália ainda não chegou.
        val trips = listOf(went("Japão"), went("japao"), went("Escócia"), went("Açores"), trip("Itália", start, end))
        assertEquals(2, countriesVisited(trips, world, today = LocalDate(2027, 2, 1)))
        assertEquals(3, countriesVisited(trips, world, today = start))
        assertEquals(0, countriesVisited(emptyList(), world, today = start))
    }

    @Test
    fun suggestedCurrencyComesFirstAndUncommonOnesLast() {
        assertEquals(
            listOf("JPY", "EUR", "GBP", "CHF", "AFN", "ALL"),
            world.currencies(suggested = "JPY").map { it.code },
        )
    }

    @Test
    fun currenciesAreFoundByNameCodeOrCountry() {
        fun found(query: String) = world.currencies("EUR", query).map { it.code }
        assertEquals(listOf("JPY"), found("iene japones"))
        assertEquals(listOf("GBP"), found("gbp"))
        assertEquals(listOf("EUR"), found("Itália"))
        assertEquals(emptyList(), found("xpto"))
    }
}

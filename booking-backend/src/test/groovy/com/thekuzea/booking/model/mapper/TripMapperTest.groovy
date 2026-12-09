package com.thekuzea.booking.model.mapper

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.model.entity.Profile
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripClass

import java.time.ZonedDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull

@CompileStatic
class TripMapperTest {

  @Test
  void toTripResponseDtoMapsTripAndNestedDetailsWithoutPassword() {
    final Profile passenger = new Profile(username: "traveler", firstName: "Taylor", password: "secret")
    final Trip trip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: ZonedDateTime.parse("2026-01-10T09:00:00Z"),
        countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ZonedDateTime.parse("2026-01-10T11:00:00Z"), tripClass: TripClass.ECONOMY,
        passengers: [(1): passenger], plane: new Plane(id: "plane-1", name: "Airbus A320"))
    final TripMapper tripMapper = new TripMapper(new PlaneMapper(), new ProfileMapper())

    final TripResponseDto response = tripMapper.toTripResponseDto(trip)

    assertEquals("trip-1", response.getId())
    assertEquals("Country A", response.getCountryOfDeparture())
    assertEquals("A", response.getCityOfDeparture())
    assertEquals("Country B", response.getCountryOfArrival())
    assertEquals("B", response.getCityOfArrival())
    assertEquals(ZonedDateTime.parse("2026-01-10T09:00:00Z"), response.getDepartureTimestamp())
    assertEquals(ZonedDateTime.parse("2026-01-10T11:00:00Z"), response.getArrivalTimestamp())
    assertEquals("Airbus A320", response.getPlane().getName())
    assertNotNull(response.getPassengers())
    assertEquals("Taylor", response.getPassengers().get(1).getFirstName())
  }

  @Test
  void toTripEntityMapsTripDtoAndNestedDetails() {
    final TripDto dto = new TripDto(
        countryOfDeparture: "Country A",
        cityOfDeparture: "A",
        countryOfArrival: "Country B",
        cityOfArrival: "B",
        departureTimestamp: ZonedDateTime.parse("2026-01-10T09:00:00Z"),
        arrivalTimestamp: ZonedDateTime.parse("2026-01-10T11:00:00Z"),
        isOneway: true,
        tripClass: TripClass.ECONOMY,
        plane: new PlaneResponseDto(id: "plane-1", name: "Airbus A320"),
        passengers: [(1): new RegistrationProfileResponseDto(username: "traveler", firstName: "Taylor")]
    )
    final TripMapper tripMapper = new TripMapper(new PlaneMapper(), new ProfileMapper())

    final Trip trip = tripMapper.toTripEntity(dto)

    assertEquals("Country A", trip.getCountryOfDeparture())
    assertEquals("A", trip.getCityOfDeparture())
    assertEquals("Country B", trip.getCountryOfArrival())
    assertEquals("B", trip.getCityOfArrival())
    assertEquals(dto.getDepartureTimestamp(), trip.getDepartureTimestamp())
    assertEquals(dto.getArrivalTimestamp(), trip.getArrivalTimestamp())
    assertEquals("plane-1", trip.getPlane().getId())
    assertEquals("traveler", trip.getPassengers().get(1).getUsername())
    assertEquals("Taylor", trip.getPassengers().get(1).getFirstName())
  }
}

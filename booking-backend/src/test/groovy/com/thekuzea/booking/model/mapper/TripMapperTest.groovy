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

import java.time.LocalDate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull

@CompileStatic
class TripMapperTest {

  @Test
  void toTripResponseDtoMapsTripAndNestedDetailsWithoutPassword() {
    final Profile passenger = new Profile(username: "traveler", firstName: "Taylor", password: "secret")
    final Trip trip = new Trip(id: "trip-1", placeOfDeparture: "A", placeOfArrival: "B",
        departureDate: LocalDate.of(2026, 1, 10), tripClass: TripClass.ECONOMY,
        passengers: [(1): passenger], plane: new Plane(id: "plane-1", name: "Airbus A320"))
    final TripMapper tripMapper = new TripMapper(new PlaneMapper(), new ProfileMapper())

    final TripResponseDto response = tripMapper.toTripResponseDto(trip)

    assertEquals("trip-1", response.getId())
    assertEquals("A", response.getPlaceOfDeparture())
    assertEquals("B", response.getPlaceOfArrival())
    assertEquals("Airbus A320", response.getPlane().getName())
    assertNotNull(response.getPassengers())
    assertEquals("Taylor", response.getPassengers().get(1).getFirstName())
  }

  @Test
  void toTripEntityMapsTripDtoAndNestedDetails() {
    final TripDto dto = new TripDto(
        placeOfDeparture: "A",
        placeOfArrival: "B",
        departureDate: LocalDate.of(2026, 1, 10),
        isOneway: true,
        tripClass: TripClass.ECONOMY,
        plane: new PlaneResponseDto(id: "plane-1", name: "Airbus A320"),
        passengers: [(1): new RegistrationProfileResponseDto(username: "traveler", firstName: "Taylor")]
    )
    final TripMapper tripMapper = new TripMapper(new PlaneMapper(), new ProfileMapper())

    final Trip trip = tripMapper.toTripEntity(dto)

    assertEquals("A", trip.getPlaceOfDeparture())
    assertEquals("B", trip.getPlaceOfArrival())
    assertEquals(true, trip.getIsOneway())
    assertEquals("plane-1", trip.getPlane().getId())
    assertEquals("traveler", trip.getPassengers().get(1).getUsername())
    assertEquals("Taylor", trip.getPassengers().get(1).getFirstName())
  }
}

package com.thekuzea.booking.trip.model.mapper

import java.time.Instant
import java.time.ZonedDateTime

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.modelmapper.ModelMapper
import org.mockito.InjectMocks
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension

import com.thekuzea.booking.trip.model.dto.PassengerSeatDto
import com.thekuzea.booking.trip.model.dto.TripDto
import com.thekuzea.booking.trip.model.dto.TripResponseDto
import com.thekuzea.booking.trip.model.entity.PassengerSeat
import com.thekuzea.booking.trip.model.entity.Trip
import com.thekuzea.booking.trip.model.enums.TripClass
import com.thekuzea.booking.trip.model.value.TripPlaneDetails

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

@CompileStatic
@ExtendWith(MockitoExtension)
class TripMapperTest {

  @Spy
  private ModelMapper modelMapper = new ModelMapper()

  @Spy
  private PassengerSeatMapper passengerSeatMapper = new PassengerSeatMapper(modelMapper)

  @InjectMocks
  private TripMapper tripMapper

  @Test
  @DisplayName("""
    GIVEN: A trip with a plane and UTC locations
    WHEN: Mapping it to a response DTO
    THEN: Preserve trip and plane fields
    AND: Convert timestamps
    """)
  void toTripResponseDtoMapsTripFieldsAndPlane() {
    final Trip trip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: Instant.parse("2026-01-10T09:00:00Z"),
        countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: Instant.parse("2026-01-10T11:00:00Z"), tripClass: TripClass.ECONOMY,
        passengerSeats: [] as Set, planeId: "plane-1")

    final TripResponseDto response = tripMapper.toTripResponseDto(
        trip, new TripPlaneDetails("plane-1", "Airbus A320", 2, 3), "UTC", "UTC")

    assertEquals("trip-1", response.getId())
    assertEquals("Country A", response.getCountryOfDeparture())
    assertEquals("A", response.getCityOfDeparture())
    assertEquals("Country B", response.getCountryOfArrival())
    assertEquals("B", response.getCityOfArrival())
    assertEquals(Instant.parse("2026-01-10T09:00:00Z"), response.getDepartureTimestamp().toInstant())
    assertEquals(Instant.parse("2026-01-10T11:00:00Z"), response.getArrivalTimestamp().toInstant())
    assertEquals("plane-1", response.getPlane().getId())
    assertEquals("Airbus A320", response.getPlane().getName())
    assertEquals(2, response.getPlane().getNumberOfRows())
    assertEquals(3, response.getPlane().getNumberOfColumns())
  }

  @Test
  @DisplayName("""
    GIVEN: A trip with passenger seats and UTC locations
    WHEN: Mapping it to a response DTO
    THEN: Map the passenger seats
    AND: Preserve seat availability
    """)
  void toTripResponseDtoMapsPassengerSeats() {
    final Trip trip = new Trip(
        countryOfDeparture: "Country A",
        cityOfDeparture: "A",
        departureTimestamp: Instant.parse("2026-01-10T09:00:00Z"),
        countryOfArrival: "Country B",
        cityOfArrival: "B",
        arrivalTimestamp: Instant.parse("2026-01-10T11:00:00Z"),
        passengerSeats: [new PassengerSeat(column: 'B' as char, row: 2, isAvailable: true)] as Set
    )
    final TripResponseDto response = tripMapper.toTripResponseDto(trip, null, "UTC", "UTC")

    assertEquals(1, response.getPassengers().size())
    final PassengerSeatDto passenger = response.getPassengers().iterator().next()
    assertEquals('B' as char, passenger.getColumn())
    assertEquals(2, passenger.getRow())
    assertTrue(passenger.isAvailable)
  }

  @Test
  @DisplayName("""
    GIVEN: A trip DTO with a valid plane identifier
    WHEN: Mapping it to an entity
    THEN: Preserve trip fields and the plane identifier
    """)
  void toTripEntityMapsTripDtoFieldsAndPlaneId() {
    final TripDto dto = new TripDto(
        countryOfDeparture: "Country A",
        cityOfDeparture: "A",
        countryOfArrival: "Country B",
        cityOfArrival: "B",
        departureTimestamp: ZonedDateTime.parse("2026-01-10T09:00:00Z"),
        arrivalTimestamp: ZonedDateTime.parse("2026-01-10T11:00:00Z"),
        isOneway: true,
        tripClass: TripClass.ECONOMY,
        planeId: "plane-1"
    )
    final Trip trip = tripMapper.toTripEntity(dto)

    assertEquals("Country A", trip.getCountryOfDeparture())
    assertEquals("A", trip.getCityOfDeparture())
    assertEquals("Country B", trip.getCountryOfArrival())
    assertEquals("B", trip.getCityOfArrival())
    assertEquals(dto.getDepartureTimestamp().toInstant(), trip.getDepartureTimestamp())
    assertEquals(dto.getArrivalTimestamp().toInstant(), trip.getArrivalTimestamp())
    assertEquals(TripClass.ECONOMY, trip.getTripClass())
    assertNotNull(trip.getPlaneId())
    assertEquals("plane-1", trip.getPlaneId())
  }
}

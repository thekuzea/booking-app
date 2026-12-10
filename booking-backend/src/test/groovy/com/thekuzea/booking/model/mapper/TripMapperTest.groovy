package com.thekuzea.booking.model.mapper

import java.time.Instant
import java.time.ZonedDateTime

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.modelmapper.ModelMapper

import com.thekuzea.booking.model.dto.PassengerSeatDto
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.entity.Location
import com.thekuzea.booking.model.entity.PassengerSeat
import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripClass
import com.thekuzea.booking.repository.LocationRepository
import com.thekuzea.booking.repository.PlaneRepository

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

@CompileStatic
class TripMapperTest {

  @Test
  void toTripResponseDtoMapsTripFieldsAndPlane() {
    final Trip trip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: Instant.parse("2026-01-10T09:00:00Z"),
        countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: Instant.parse("2026-01-10T11:00:00Z"), tripClass: TripClass.ECONOMY,
        passengerSeats: [] as Set,
        plane: new Plane(id: "plane-1", name: "Airbus A320", numberOfRows: 2, numberOfColumns: 3))
    final TripMapper tripMapper = createTripMapper()

    final TripResponseDto response = tripMapper.toTripResponseDto(trip)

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
    final TripMapper tripMapper = createTripMapper()

    final TripResponseDto response = tripMapper.toTripResponseDto(trip)

    assertEquals(1, response.getPassengers().size())
    final PassengerSeatDto passenger = response.getPassengers().iterator().next()
    assertEquals('B' as char, passenger.getColumn())
    assertEquals(2, passenger.getRow())
    assertTrue(passenger.isAvailable)
  }

  @Test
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
    final TripMapper tripMapper = createTripMapper()

    final Trip trip = tripMapper.toTripEntity(dto)

    assertEquals("Country A", trip.getCountryOfDeparture())
    assertEquals("A", trip.getCityOfDeparture())
    assertEquals("Country B", trip.getCountryOfArrival())
    assertEquals("B", trip.getCityOfArrival())
    assertEquals(dto.getDepartureTimestamp().toInstant(), trip.getDepartureTimestamp())
    assertEquals(dto.getArrivalTimestamp().toInstant(), trip.getArrivalTimestamp())
    assertEquals(TripClass.ECONOMY, trip.getTripClass())
    assertNotNull(trip.getPlane())
    assertEquals("plane-1", trip.getPlane().getId())
  }

  private static TripMapper createTripMapper() {
    final ModelMapper mapper = new ModelMapper()
    final PlaneRepository planeRepository = mock(PlaneRepository)
    when(planeRepository.findById("plane-1")).thenReturn(Optional.of(new Plane(id: "plane-1")))
    final LocationRepository locationRepository = mock(LocationRepository)
    when(locationRepository.findByCountryAndCity(any(String), any(String)))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity(null, null))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    return new TripMapper(mapper, new PassengerSeatMapper(mapper), planeRepository, locationRepository)
  }
}

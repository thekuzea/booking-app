package com.thekuzea.booking.service.impl

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.enums.TripClass
import com.thekuzea.booking.model.enums.TripType
import com.thekuzea.booking.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.model.exception.TripNotFoundException
import com.thekuzea.booking.model.mapper.PlaneMapper
import com.thekuzea.booking.model.mapper.ProfileMapper
import com.thekuzea.booking.model.mapper.TripMapper
import com.thekuzea.booking.repository.TripRepository

import java.time.LocalDate
import java.util.Optional

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.never
import static org.mockito.Mockito.when

@CompileStatic
class TripServiceImplTest {

  private static final LocalDate DEPARTURE_DATE = LocalDate.of(2026, 1, 10)
  private static final LocalDate RETURN_DATE = LocalDate.of(2026, 1, 17)

  @Test
  void getSpecifiedTripReturnsOnewayTripsByType() {
    final TripRepository tripRepository = mock(TripRepository)
    final Trip outboundTrip = new Trip(placeOfDeparture: "A", placeOfArrival: "B")
    when(tripRepository.searchSpecifiedTrip("A", "B", DEPARTURE_DATE, TripClass.ECONOMY)).thenReturn([outboundTrip])
    final TripServiceImpl tripService = new TripServiceImpl(tripRepository, createTripMapper())

    final Map<TripType, List<TripResponseDto>> result = tripService.getSpecifiedTrip(
        new TripDto(placeOfDeparture: "A", placeOfArrival: "B", departureDate: DEPARTURE_DATE,
            tripClass: TripClass.ECONOMY, isOneway: true)
    )

    assertEquals([TripType.ONEWAY], new ArrayList<>(result.keySet()))
    final TripResponseDto response = (TripResponseDto) result.get(TripType.ONEWAY).get(0)
    assertEquals("A", response.getPlaceOfDeparture())
  }

  @Test
  void getSpecifiedTripReturnsBothDirectionsByType() {
    final TripRepository tripRepository = mock(TripRepository)
    final Trip outboundTrip = new Trip(placeOfDeparture: "A", placeOfArrival: "B")
    final Trip inboundTrip = new Trip(placeOfDeparture: "B", placeOfArrival: "A")
    when(tripRepository.searchSpecifiedTrip("A", "B", DEPARTURE_DATE, TripClass.ECONOMY)).thenReturn([outboundTrip])
    when(tripRepository.searchSpecifiedTrip("B", "A", RETURN_DATE, TripClass.ECONOMY)).thenReturn([inboundTrip])
    final TripServiceImpl tripService = new TripServiceImpl(tripRepository, createTripMapper())

    final Map<TripType, List<TripResponseDto>> result = tripService.getSpecifiedTrip(
        new TripDto(placeOfDeparture: "A", placeOfArrival: "B", departureDate: DEPARTURE_DATE,
            returningDate: RETURN_DATE, tripClass: TripClass.ECONOMY, isOneway: false)
    )

    assertEquals([TripType.BI_DIRECTIONAL], new ArrayList<>(result.keySet()))
    final List<TripResponseDto> returnLegs = result.get(TripType.BI_DIRECTIONAL)
    final TripResponseDto resultOutboundTrip = returnLegs.get(0)
    final TripResponseDto resultInboundTrip = returnLegs.get(1)
    assertEquals("A", resultOutboundTrip.getPlaceOfDeparture())
    assertEquals("B", resultInboundTrip.getPlaceOfDeparture())
  }

  @Test
  void getSpecifiedTripThrowsWhenOnewayTripsAreNotFound() {
    final TripRepository tripRepository = mock(TripRepository)
    when(tripRepository.searchSpecifiedTrip("A", "B", DEPARTURE_DATE, TripClass.ECONOMY)).thenReturn([])
    final TripServiceImpl tripService = new TripServiceImpl(tripRepository, createTripMapper())

    assertThrows(TripNotFoundException, {
      tripService.getSpecifiedTrip(new TripDto(placeOfDeparture: "A", placeOfArrival: "B",
          departureDate: DEPARTURE_DATE, tripClass: TripClass.ECONOMY, isOneway: true))
    })
  }

  @Test
  void getSpecifiedTripThrowsWhenEitherReturnDirectionIsNotFound() {
    final TripRepository tripRepository = mock(TripRepository)
    when(tripRepository.searchSpecifiedTrip("A", "B", DEPARTURE_DATE, TripClass.ECONOMY)).thenReturn(
        [new Trip(placeOfDeparture: "A", placeOfArrival: "B")]
    )
    when(tripRepository.searchSpecifiedTrip("B", "A", RETURN_DATE, TripClass.ECONOMY)).thenReturn([])
    final TripServiceImpl tripService = new TripServiceImpl(tripRepository, createTripMapper())

    assertThrows(TripNotFoundException, {
      tripService.getSpecifiedTrip(new TripDto(placeOfDeparture: "A", placeOfArrival: "B",
          departureDate: DEPARTURE_DATE, returningDate: RETURN_DATE, tripClass: TripClass.ECONOMY,
          isOneway: false))
    })
  }

  @Test
  void saveReturnsDtoMappedFromSavedTrip() {
    final TripRepository tripRepository = mock(TripRepository)
    final Trip savedTrip = new Trip(id: "trip-1", placeOfDeparture: "A", placeOfArrival: "B",
        departureDate: DEPARTURE_DATE, tripClass: TripClass.ECONOMY)
    when(tripRepository.existsByPlaceOfDepartureAndPlaceOfArrivalAndDepartureDateAndTripClass(
        "A", "B", DEPARTURE_DATE, TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.save(any(Trip))).thenReturn(savedTrip)
    final TripServiceImpl tripService = new TripServiceImpl(tripRepository, createTripMapper())

    final TripResponseDto result = tripService.save(new TripDto(placeOfDeparture: "A", placeOfArrival: "B",
        departureDate: DEPARTURE_DATE, tripClass: TripClass.ECONOMY))

    assertEquals("trip-1", result.getId())
    assertEquals("A", result.getPlaceOfDeparture())
    verify(tripRepository).save(any(Trip))
  }

  @Test
  void saveThrowsWhenTripSpecificationAlreadyExists() {
    final TripRepository tripRepository = mock(TripRepository)
    when(tripRepository.existsByPlaceOfDepartureAndPlaceOfArrivalAndDepartureDateAndTripClass(
        "A", "B", DEPARTURE_DATE, TripClass.ECONOMY)).thenReturn(true)
    final TripServiceImpl tripService = new TripServiceImpl(tripRepository, createTripMapper())

    assertThrows(TripAlreadyExistsException, {
      tripService.save(new TripDto(placeOfDeparture: "A", placeOfArrival: "B",
          departureDate: DEPARTURE_DATE, tripClass: TripClass.ECONOMY))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  void updateAppliesProvidedFieldsAndReturnsUpdatedTrip() {
    final TripRepository tripRepository = mock(TripRepository)
    final Trip currentTrip = new Trip(id: "trip-1", placeOfDeparture: "A", placeOfArrival: "B",
        departureDate: DEPARTURE_DATE, tripClass: TripClass.ECONOMY)
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(currentTrip))
    when(tripRepository.save(any(Trip))).thenReturn(currentTrip)
    final TripServiceImpl tripService = new TripServiceImpl(tripRepository, createTripMapper())

    final TripResponseDto result = tripService.update("trip-1", new TripDto(
        placeOfArrival: "C", departureDate: RETURN_DATE))

    assertEquals("C", currentTrip.getPlaceOfArrival())
    assertEquals(RETURN_DATE, currentTrip.getDepartureDate())
    assertEquals("A", currentTrip.getPlaceOfDeparture())
    assertEquals(TripClass.ECONOMY, currentTrip.getTripClass())
    assertEquals("C", result.getPlaceOfArrival())
    verify(tripRepository).save(currentTrip)
  }

  @Test
  void updateThrowsWhenTripIsNotFound() {
    final TripRepository tripRepository = mock(TripRepository)
    when(tripRepository.findById("missing-trip")).thenReturn(Optional.empty())
    final TripServiceImpl tripService = new TripServiceImpl(tripRepository, createTripMapper())

    assertThrows(TripNotFoundException, {
      tripService.update("missing-trip", new TripDto(placeOfArrival: "C"))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  private static TripMapper createTripMapper() {
    return new TripMapper(new PlaneMapper(), new ProfileMapper())
  }
}

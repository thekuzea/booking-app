package com.thekuzea.booking.service.impl

import groovy.transform.CompileStatic
import org.modelmapper.ModelMapper
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.dto.TripBookProfileDto
import com.thekuzea.booking.model.entity.PassengerSeat
import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.entity.Location
import com.thekuzea.booking.model.enums.TripClass
import com.thekuzea.booking.model.enums.TripType
import com.thekuzea.booking.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.model.exception.PassengerSeatAlreadyBookedException
import com.thekuzea.booking.model.exception.PassengerSeatNotFoundException
import com.thekuzea.booking.model.exception.TripNotFoundException
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.model.mapper.TripMapper
import com.thekuzea.booking.model.mapper.PassengerSeatMapper
import com.thekuzea.booking.repository.PlaneRepository
import com.thekuzea.booking.repository.LocationRepository
import com.thekuzea.booking.repository.TripRepository

import java.time.Instant
import java.time.ZonedDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.ArgumentCaptor.forClass
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.never
import static org.mockito.Mockito.when

@CompileStatic
class TripServiceImplTest {

  private static final ZonedDateTime DEPARTURE_TIMESTAMP = ZonedDateTime.parse("2026-01-10T09:00:00Z")
  private static final ZonedDateTime ARRIVAL_TIMESTAMP = ZonedDateTime.parse("2026-01-10T11:00:00Z")
  private static final ZonedDateTime UPDATE_TIMESTAMP = ZonedDateTime.parse("2026-01-17T09:00:00Z")
  private static final Instant DEPARTURE_INSTANT = DEPARTURE_TIMESTAMP.toInstant()
  private static final Instant ARRIVAL_INSTANT = ARRIVAL_TIMESTAMP.toInstant()
  private static final Instant UPDATE_INSTANT = UPDATE_TIMESTAMP.toInstant()

  private static TripDto tripRequest(final boolean oneway = true) {
    return new TripDto(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_TIMESTAMP, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_TIMESTAMP, tripClass: TripClass.ECONOMY, isOneway: oneway, planeId: "plane-1")
  }

  @Test
  void bookForProfileAssignsProfileToAvailableSeatAndSavesTrip() {
    final TripRepository tripRepository = mock(TripRepository)
    final PassengerSeat seat = new PassengerSeat(column: 'B' as char, row: 2, isAvailable: true)
    final Trip trip = new Trip(id: "trip-1", passengerSeats: [seat] as Set)
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(trip))
    final TripServiceImpl tripService = createTripService(tripRepository)

    tripService.bookForProfile(new TripBookProfileDto(
        tripId: "trip-1", profileId: "profile-1", column: "B", row: 2))

    assertEquals("profile-1", seat.getAssignedProfileUsername())
    assertEquals(false, seat.isAvailable)
    verify(tripRepository).save(trip)
  }

  @Test
  void getAllBuildsPageableFromOffsetAndSize() {
    final TripRepository tripRepository = mock(TripRepository)
    final def pageable = PageRequest.of(2, 5)
    when(tripRepository.findAll(pageable)).thenReturn(new PageImpl<Trip>([], pageable, 0))
    final TripServiceImpl tripService = createTripService(tripRepository)

    final def trips = tripService.getAll(2, 5)

    assertEquals(0, trips.getTotalItems())
    assertEquals(2, trips.getOffset())
    assertEquals(5, trips.getSize())
    verify(tripRepository).findAll(pageable)
  }

  @Test
  void bookForProfileThrowsWhenSeatDoesNotExist() {
    final TripRepository tripRepository = mock(TripRepository)
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(new Trip(passengerSeats: [] as Set)))
    final TripServiceImpl tripService = createTripService(tripRepository)

    assertThrows(PassengerSeatNotFoundException, {
      tripService.bookForProfile(new TripBookProfileDto(
          tripId: "trip-1", profileId: "profile-1", column: "B", row: 2))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  void bookForProfileThrowsWhenSeatIsAlreadyBooked() {
    final TripRepository tripRepository = mock(TripRepository)
    final PassengerSeat seat = new PassengerSeat(
        column: 'B' as char, row: 2, isAvailable: false, assignedProfileUsername: "profile-existing")
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(new Trip(passengerSeats: [seat] as Set)))
    final TripServiceImpl tripService = createTripService(tripRepository)

    assertThrows(PassengerSeatAlreadyBookedException, {
      tripService.bookForProfile(new TripBookProfileDto(
          tripId: "trip-1", profileId: "profile-1", column: "B", row: 2))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  void getSpecifiedTripReturnsOnewayTripsByType() {
    final TripRepository tripRepository = mock(TripRepository)
    final Trip outboundTrip = new Trip(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, passengerSeats: [] as Set)
    when(tripRepository.searchSpecifiedTrip("Country A", "A", DEPARTURE_INSTANT, "Country B", "B",
        TripClass.ECONOMY)).thenReturn([outboundTrip])
    final TripServiceImpl tripService = createTripService(tripRepository)

    final Map<TripType, List<TripResponseDto>> result = tripService.getSpecifiedTrip(tripRequest())

    assertEquals([TripType.ONEWAY], new ArrayList<>(result.keySet()))
    final TripResponseDto response = (TripResponseDto) result.get(TripType.ONEWAY).get(0)
    assertEquals("A", response.getCityOfDeparture())
  }

  @Test
  void getSpecifiedTripReturnsBothDirectionsByType() {
    final TripRepository tripRepository = mock(TripRepository)
    final Trip outboundTrip = new Trip(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, passengerSeats: [] as Set)
    final Trip inboundTrip = new Trip(countryOfDeparture: "Country B", cityOfDeparture: "B",
        departureTimestamp: ARRIVAL_INSTANT, countryOfArrival: "Country A", cityOfArrival: "A",
        arrivalTimestamp: DEPARTURE_INSTANT, passengerSeats: [] as Set)
    when(tripRepository.searchSpecifiedTrip("Country A", "A", DEPARTURE_INSTANT, "Country B", "B",
        TripClass.ECONOMY)).thenReturn([outboundTrip])
    when(tripRepository.searchSpecifiedTrip("Country B", "B", ARRIVAL_INSTANT, "Country A", "A",
        TripClass.ECONOMY)).thenReturn([inboundTrip])
    final TripServiceImpl tripService = createTripService(tripRepository)

    final Map<TripType, List<TripResponseDto>> result = tripService.getSpecifiedTrip(tripRequest(false))

    assertEquals([TripType.BI_DIRECTIONAL], new ArrayList<>(result.keySet()))
    final List<TripResponseDto> returnLegs = result.get(TripType.BI_DIRECTIONAL)
    final TripResponseDto resultOutboundTrip = returnLegs.get(0)
    final TripResponseDto resultInboundTrip = returnLegs.get(1)
    assertEquals("A", resultOutboundTrip.getCityOfDeparture())
    assertEquals("B", resultInboundTrip.getCityOfDeparture())
  }

  @Test
  void getSpecifiedTripThrowsWhenOnewayTripsAreNotFound() {
    final TripRepository tripRepository = mock(TripRepository)
    when(tripRepository.searchSpecifiedTrip("Country A", "A", DEPARTURE_INSTANT, "Country B", "B",
        TripClass.ECONOMY)).thenReturn([])
    final TripServiceImpl tripService = createTripService(tripRepository)

    assertThrows(TripNotFoundException, {
      tripService.getSpecifiedTrip(tripRequest())
    })
  }

  @Test
  void getSpecifiedTripThrowsWhenEitherReturnDirectionIsNotFound() {
    final TripRepository tripRepository = mock(TripRepository)
    when(tripRepository.searchSpecifiedTrip("Country A", "A", DEPARTURE_INSTANT, "Country B", "B",
        TripClass.ECONOMY)).thenReturn(
        [new Trip(cityOfDeparture: "A", cityOfArrival: "B", passengerSeats: [] as Set)]
    )
    when(tripRepository.searchSpecifiedTrip("Country B", "B", ARRIVAL_INSTANT, "Country A", "A",
        TripClass.ECONOMY)).thenReturn([])
    final TripServiceImpl tripService = createTripService(tripRepository)

    assertThrows(TripNotFoundException, {
      tripService.getSpecifiedTrip(tripRequest(false))
    })
  }

  @Test
  void saveReturnsDtoMappedFromSavedTrip() {
    final TripRepository tripRepository = mock(TripRepository)
    final PlaneRepository planeRepository = mock(PlaneRepository)
    final Trip savedTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, passengerSeats: [] as Set)
    when(planeRepository.findById("plane-1")).thenReturn(Optional.of(new Plane(id: "plane-1")))
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.save(any(Trip))).thenReturn(savedTrip)
    final TripServiceImpl tripService = createTripService(tripRepository, planeRepository)

    final TripResponseDto result = tripService.save(tripRequest())

    assertEquals("trip-1", result.getId())
    assertEquals("A", result.getCityOfDeparture())
    verify(tripRepository).save(any(Trip))
  }

  @Test
  void saveInitializesPassengerSeatsFromPlaneSpecification() {
    final TripRepository tripRepository = mock(TripRepository)
    final PlaneRepository planeRepository = mock(PlaneRepository)
    when(planeRepository.findById("plane-1")).thenReturn(Optional.of(
        new Plane(id: "plane-1", numberOfRows: 2, numberOfColumns: 3)))
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.save(any(Trip))).thenReturn(new Trip(
        countryOfDeparture: "Country A", cityOfDeparture: "A", departureTimestamp: DEPARTURE_INSTANT,
        countryOfArrival: "Country B", cityOfArrival: "B", arrivalTimestamp: ARRIVAL_INSTANT,
        passengerSeats: [] as Set))
    final TripServiceImpl tripService = createTripService(tripRepository, planeRepository)
    final TripDto tripDto = tripRequest()

    tripService.save(tripDto)

    final def tripCaptor = forClass(Trip)
    verify(tripRepository).save(tripCaptor.capture())
    final Set<PassengerSeat> seats = tripCaptor.getValue().getPassengerSeats()
    assertEquals(6, seats.size())
    assertEquals(["A", "B", "C"], seats.collect { it.getColumn().toString() }.unique().sort())
    assertEquals([1, 2], seats.collect { it.getRow() }.unique().sort())
    seats.each { PassengerSeat seat ->
      assertTrue(seat.isAvailable)
      assertNull(seat.getAssignedProfileUsername())
    }
  }

  @Test
  void saveThrowsWhenTripSpecificationAlreadyExists() {
    final TripRepository tripRepository = mock(TripRepository)
    final PlaneRepository planeRepository = mock(PlaneRepository)
    when(planeRepository.findById("plane-1")).thenReturn(Optional.of(new Plane(id: "plane-1")))
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(true)
    final TripServiceImpl tripService = createTripService(tripRepository, planeRepository)

    assertThrows(TripAlreadyExistsException, {
      tripService.save(tripRequest())
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  void updateAppliesProvidedFieldsAndReturnsUpdatedTrip() {
    final TripRepository tripRepository = mock(TripRepository)
    final Trip currentTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, passengerSeats: [] as Set)
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(currentTrip))
    when(tripRepository.existsMatchingTripExceptId(
        "Country A updated", "A updated", UPDATE_INSTANT, "Country B updated", "C", TripClass.BUSINESS,
        "trip-1")).thenReturn(false)
    when(tripRepository.save(any(Trip))).thenReturn(currentTrip)
    final TripServiceImpl tripService = createTripService(tripRepository)

    final TripResponseDto result = tripService.update("trip-1", new TripDto(
        countryOfDeparture: "Country A updated", cityOfDeparture: "A updated",
        departureTimestamp: UPDATE_TIMESTAMP, countryOfArrival: "Country B updated",
        cityOfArrival: "C", arrivalTimestamp: UPDATE_TIMESTAMP, tripClass: TripClass.BUSINESS))

    assertEquals("Country A updated", currentTrip.getCountryOfDeparture())
    assertEquals("A updated", currentTrip.getCityOfDeparture())
    assertEquals(UPDATE_INSTANT, currentTrip.getDepartureTimestamp())
    assertEquals("Country B updated", currentTrip.getCountryOfArrival())
    assertEquals("C", currentTrip.getCityOfArrival())
    assertEquals(UPDATE_INSTANT, currentTrip.getArrivalTimestamp())
    assertEquals(TripClass.BUSINESS, currentTrip.getTripClass())
    assertEquals("C", result.getCityOfArrival())
    verify(tripRepository).save(currentTrip)
  }

  @Test
  void updateThrowsWhenTripSpecificationAlreadyExists() {
    final TripRepository tripRepository = mock(TripRepository)
    final Trip currentTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY)
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(currentTrip))
    when(tripRepository.existsMatchingTripExceptId(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "C", TripClass.ECONOMY, "trip-1")).thenReturn(true)
    final TripServiceImpl tripService = createTripService(tripRepository)

    assertThrows(TripAlreadyExistsException, {
      tripService.update("trip-1", new TripDto(cityOfArrival: "C"))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  void updateThrowsWhenTripIsNotFound() {
    final TripRepository tripRepository = mock(TripRepository)
    when(tripRepository.findById("missing-trip")).thenReturn(Optional.empty())
    final TripServiceImpl tripService = createTripService(tripRepository)

    assertThrows(TripNotFoundException, {
      tripService.update("missing-trip", new TripDto(cityOfArrival: "C"))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  private static TripMapper createTripMapper() {
    final ModelMapper mapper = new ModelMapper()
    final PlaneRepository planeRepository = mock(PlaneRepository)
    final LocationRepository locationRepository = mock(LocationRepository)
    when(locationRepository.findByCountryAndCity(any(String), any(String)))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity(null, "A"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity(null, "B"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity("Country A", "A"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity("Country B", "B"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity(null, "A"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity(null, "B"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity("Country A", "A"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity("Country B", "B"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    return new TripMapper(mapper, new PassengerSeatMapper(mapper), planeRepository, locationRepository)
  }

  private static TripServiceImpl createTripService(final TripRepository tripRepository) {
    return createTripService(tripRepository, mock(PlaneRepository))
  }

  private static TripServiceImpl createTripService(
      final TripRepository tripRepository, final PlaneRepository planeRepository) {
    final ModelMapper mapper = new ModelMapper()
    final LocationRepository locationRepository = mock(LocationRepository)
    when(locationRepository.findByCountryAndCity(any(String), any(String)))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity(null, "A"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity(null, "B"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity("Country A", "A"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    when(locationRepository.findByCountryAndCity("Country B", "B"))
        .thenReturn(Optional.of(new Location(timezone: "UTC")))
    final TripMapper tripMapper = new TripMapper(
        mapper, new PassengerSeatMapper(mapper), planeRepository, locationRepository)
    return new TripServiceImpl(tripRepository, tripMapper, new PageableResponseMapper())
  }
}

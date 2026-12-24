package com.thekuzea.booking.service.impl

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentCaptor
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.dto.TripBookProfileDto
import com.thekuzea.booking.model.entity.PassengerSeat
import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripClass
import com.thekuzea.booking.model.enums.TripType
import com.thekuzea.booking.model.exception.PassengerSeatAlreadyBookedException
import com.thekuzea.booking.model.exception.PassengerSeatNotFoundException
import com.thekuzea.booking.model.exception.PlaneAlreadyAssignedException
import com.thekuzea.booking.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.model.exception.TripNotFoundException
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.model.mapper.TripMapper
import com.thekuzea.booking.repository.TripRepository

import java.time.Instant
import java.time.ZonedDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.ArgumentCaptor.forClass
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.never
import static org.mockito.Mockito.when

@CompileStatic
@ExtendWith(MockitoExtension)
class TripServiceImplTest {

  private static final ZonedDateTime DEPARTURE_TIMESTAMP = ZonedDateTime.parse("2026-01-10T09:00:00Z")
  private static final ZonedDateTime ARRIVAL_TIMESTAMP = ZonedDateTime.parse("2026-01-10T11:00:00Z")
  private static final ZonedDateTime UPDATE_TIMESTAMP = ZonedDateTime.parse("2026-01-17T09:00:00Z")
  private static final Instant DEPARTURE_INSTANT = DEPARTURE_TIMESTAMP.toInstant()
  private static final Instant ARRIVAL_INSTANT = ARRIVAL_TIMESTAMP.toInstant()
  private static final Instant UPDATE_INSTANT = UPDATE_TIMESTAMP.toInstant()

  @Mock
  private TripRepository tripRepository

  @Mock
  private TripMapper tripMapper

  @Mock
  private PageableResponseMapper pageableResponseMapper

  @InjectMocks
  private TripServiceImpl tripService

  @Test
  @DisplayName("""
    GIVEN: A trip with an available seat
    WHEN: Booking it for a profile
    THEN: Assign the profile to the seat
    AND: Save the trip
    """)
  void bookForProfileAssignsProfileToAvailableSeatAndSavesTrip() {
    final PassengerSeat seat = new PassengerSeat(column: 'B' as char, row: 2, isAvailable: true)
    final Trip trip = new Trip(id: "trip-1", passengerSeats: [seat] as Set)
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(trip))

    tripService.bookForProfile(new TripBookProfileDto(
        tripId: "trip-1", profileId: "profile-1", column: "B", row: 2))

    assertEquals("profile-1", seat.getAssignedProfileUsername())
    assertEquals(false, seat.isAvailable)
    verify(tripRepository).save(trip)
  }

  @Test
  @DisplayName("""
    GIVEN: A profile already has a seat on the trip
    WHEN: Booking a different available seat
    THEN: Release the previous seat and assign the new one
    AND: Leave seats assigned to other profiles unchanged
    """)
  void bookForProfileReleasesPreviousSeatForProfile() {
    final PassengerSeat previousSeat = new PassengerSeat(
        column: 'A' as char, row: 1, isAvailable: false, assignedProfileUsername: "profile-1")
    final PassengerSeat selectedSeat = new PassengerSeat(column: 'B' as char, row: 1, isAvailable: true)
    final PassengerSeat otherProfileSeat = new PassengerSeat(
        column: 'C' as char, row: 1, isAvailable: false, assignedProfileUsername: "profile-2")
    final Trip trip = new Trip(id: "trip-1",
        passengerSeats: [previousSeat, selectedSeat, otherProfileSeat] as Set)
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(trip))

    tripService.bookForProfile(new TripBookProfileDto(
        tripId: "trip-1", profileId: "profile-1", column: "B", row: 1))

    assertNull(previousSeat.getAssignedProfileUsername())
    assertEquals(true, previousSeat.isAvailable)
    assertEquals("profile-1", selectedSeat.getAssignedProfileUsername())
    assertEquals(false, selectedSeat.isAvailable)
    assertEquals("profile-2", otherProfileSeat.getAssignedProfileUsername())
    assertEquals(false, otherProfileSeat.isAvailable)
    verify(tripRepository).save(trip)
  }

  @Test
  @DisplayName("""
    GIVEN: A requested page offset and size
    WHEN: Retrieving all trips
    THEN: Return paginated trip data
    AND: Query the matching page
    """)
  void getAllBuildsPageableFromOffsetAndSize() {
    final PageRequest pageable = PageRequest.of(2, 5)
    when(tripRepository.findAll(pageable)).thenReturn(new PageImpl<Trip>([], pageable, 0))
    final PageableResponseDto<TripResponseDto> response =
        new PageableResponseDto<TripResponseDto>(offset: 2, size: 5, totalItems: 0, content: [])
    when(pageableResponseMapper.toPageableResponseDto(any())).thenReturn(response)

    final PageableResponseDto<TripResponseDto> trips = tripService.getAll(2, 5)

    assertEquals(0, trips.getTotalItems())
    assertEquals(2, trips.getOffset())
    assertEquals(5, trips.getSize())
    verify(tripRepository).findAll(pageable)
  }

  @Test
  @DisplayName("""
    GIVEN: A trip without the requested seat
    WHEN: Booking for a profile
    THEN: Throw a seat-not-found exception
    AND: Do not save the trip
    """)
  void bookForProfileThrowsWhenSeatDoesNotExist() {
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(new Trip(passengerSeats: [] as Set)))

    assertThrows(PassengerSeatNotFoundException, {
      tripService.bookForProfile(new TripBookProfileDto(
          tripId: "trip-1", profileId: "profile-1", column: "B", row: 2))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  @DisplayName("""
    GIVEN: A trip with an already-booked seat
    WHEN: Booking for a profile
    THEN: Throw a seat-already-booked exception
    AND: Do not save the trip
    """)
  void bookForProfileThrowsWhenSeatIsAlreadyBooked() {
    final PassengerSeat seat = new PassengerSeat(
        column: 'B' as char, row: 2, isAvailable: false, assignedProfileUsername: "profile-existing")
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(new Trip(passengerSeats: [seat] as Set)))

    assertThrows(PassengerSeatAlreadyBookedException, {
      tripService.bookForProfile(new TripBookProfileDto(
          tripId: "trip-1", profileId: "profile-1", column: "B", row: 2))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  @DisplayName("""
    GIVEN: Matching outbound trips for a one-way request
    WHEN: Searching for trips
    THEN: Return one-way results
    AND: Map each trip
    """)
  void getSpecifiedTripReturnsOnewayTripsByType() {
    final Trip outboundTrip = new Trip(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, passengerSeats: [] as Set)
    when(tripRepository.searchSpecifiedTrip("Country A", "A", DEPARTURE_INSTANT, "Country B", "B",
        TripClass.ECONOMY)).thenReturn([outboundTrip])
    when(tripMapper.toTripResponseDto(outboundTrip)).thenReturn(new TripResponseDto(cityOfDeparture: "A"))

    final Map<TripType, List<TripResponseDto>> result = tripService.getSpecifiedTrip(tripRequest())

    assertEquals([TripType.ONEWAY], new ArrayList<>(result.keySet()))
    final TripResponseDto response = (TripResponseDto) result.get(TripType.ONEWAY).get(0)
    assertEquals("A", response.getCityOfDeparture())
  }

  @Test
  @DisplayName("""
    GIVEN: Outbound and return dates with matching trips
    WHEN: Searching for a return trip
    THEN: Search both routes within their selected local-date ranges
    """)
  void getSpecifiedTripUsesDateRangesForBothDirections() {
    final Instant outboundStart = Instant.parse("2026-01-10T00:00:00Z")
    final Instant outboundEndExclusive = Instant.parse("2026-01-11T00:00:00Z")
    final Instant returnStart = Instant.parse("2026-01-17T00:00:00Z")
    final Instant returnEndExclusive = Instant.parse("2026-01-18T00:00:00Z")
    final Trip outboundTrip = new Trip(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, passengerSeats: [] as Set)
    final Trip inboundTrip = new Trip(countryOfDeparture: "Country B", cityOfDeparture: "B",
        departureTimestamp: ARRIVAL_INSTANT, countryOfArrival: "Country A", cityOfArrival: "A",
        arrivalTimestamp: DEPARTURE_INSTANT, passengerSeats: [] as Set)
    final TripDto request = new TripDto(
        countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: ZonedDateTime.parse("2026-01-10T00:00:00Z"),
        departureTimestampEndExclusive: ZonedDateTime.parse("2026-01-11T00:00:00Z"),
        countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ZonedDateTime.parse("2026-01-17T00:00:00Z"),
        arrivalTimestampEndExclusive: ZonedDateTime.parse("2026-01-18T00:00:00Z"),
        tripClass: TripClass.ECONOMY, isOneway: false)
    when(tripRepository.searchSpecifiedTripsInDateRange(
        "Country A", "A", outboundStart, outboundEndExclusive, "Country B", "B",
        TripClass.ECONOMY)).thenReturn([outboundTrip])
    when(tripRepository.searchSpecifiedTripsInDateRange(
        "Country B", "B", returnStart, returnEndExclusive, "Country A", "A",
        TripClass.ECONOMY)).thenReturn([inboundTrip])
    when(tripMapper.toTripResponseDto(outboundTrip)).thenReturn(new TripResponseDto(cityOfDeparture: "A"))
    when(tripMapper.toTripResponseDto(inboundTrip)).thenReturn(new TripResponseDto(cityOfDeparture: "B"))

    final Map<TripType, List<TripResponseDto>> result = tripService.getSpecifiedTrip(request)

    assertEquals([TripType.BI_DIRECTIONAL], new ArrayList<>(result.keySet()))
    verify(tripRepository).searchSpecifiedTripsInDateRange(
        "Country A", "A", outboundStart, outboundEndExclusive, "Country B", "B", TripClass.ECONOMY)
    verify(tripRepository).searchSpecifiedTripsInDateRange(
        "Country B", "B", returnStart, returnEndExclusive, "Country A", "A", TripClass.ECONOMY)
  }

  @Test
  @DisplayName("""
    GIVEN: Matching outbound and inbound trips
    WHEN: Searching for a return request
    THEN: Return both directions
    AND: Preserve their order
    """)
  void getSpecifiedTripReturnsBothDirectionsByType() {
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
    when(tripMapper.toTripResponseDto(outboundTrip)).thenReturn(new TripResponseDto(cityOfDeparture: "A"))
    when(tripMapper.toTripResponseDto(inboundTrip)).thenReturn(new TripResponseDto(cityOfDeparture: "B"))

    final Map<TripType, List<TripResponseDto>> result = tripService.getSpecifiedTrip(tripRequest(false))

    assertEquals([TripType.BI_DIRECTIONAL], new ArrayList<>(result.keySet()))
    final List<TripResponseDto> returnLegs = result.get(TripType.BI_DIRECTIONAL)
    final TripResponseDto resultOutboundTrip = returnLegs.get(0)
    final TripResponseDto resultInboundTrip = returnLegs.get(1)
    assertEquals("A", resultOutboundTrip.getCityOfDeparture())
    assertEquals("B", resultInboundTrip.getCityOfDeparture())
  }

  @Test
  @DisplayName("""
    GIVEN: No matching outbound trip
    WHEN: Searching for a one-way request
    THEN: Throw a trip-not-found exception
    AND: Reject the search
    """)
  void getSpecifiedTripThrowsWhenOnewayTripsAreNotFound() {
    when(tripRepository.searchSpecifiedTrip("Country A", "A", DEPARTURE_INSTANT, "Country B", "B",
        TripClass.ECONOMY)).thenReturn([])

    assertThrows(TripNotFoundException, {
      tripService.getSpecifiedTrip(tripRequest())
    })
  }

  @Test
  @DisplayName("""
    GIVEN: One return direction has no matching trip
    WHEN: Searching for a return request
    THEN: Throw a trip-not-found exception
    AND: Reject the incomplete return search
    """)
  void getSpecifiedTripThrowsWhenEitherReturnDirectionIsNotFound() {
    when(tripRepository.searchSpecifiedTrip("Country A", "A", DEPARTURE_INSTANT, "Country B", "B",
        TripClass.ECONOMY)).thenReturn(
        [new Trip(cityOfDeparture: "A", cityOfArrival: "B", passengerSeats: [] as Set)]
    )
    when(tripRepository.searchSpecifiedTrip("Country B", "B", ARRIVAL_INSTANT, "Country A", "A",
        TripClass.ECONOMY)).thenReturn([])

    assertThrows(TripNotFoundException, {
      tripService.getSpecifiedTrip(tripRequest(false))
    })
  }

  @Test
  @DisplayName("""
    GIVEN: A requested trip whose plane is already assigned during that time
    WHEN: Checking for an overlap
    THEN: Report that the plane is unavailable
    """)
  void hasOverlappingTripReportsPlaneUnavailable() {
    final TripDto request = tripRequest()
    final Plane plane = new Plane(id: "plane-1", numberOfRows: 1, numberOfColumns: 1)
    when(tripMapper.toTripEntity(request)).thenReturn(new Trip(
        departureTimestamp: DEPARTURE_INSTANT, arrivalTimestamp: ARRIVAL_INSTANT, plane: plane))
    when(tripRepository.existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        plane, ARRIVAL_INSTANT, DEPARTURE_INSTANT)).thenReturn(true)

    assertTrue(tripService.hasOverlappingTrip(request))
  }

  @Test
  @DisplayName("""
    GIVEN: A valid trip request with no duplicate and a mapped entity with an ID
    WHEN: Saving the trip
    THEN: Return the mapped saved trip
    AND: Insert a new trip without reusing its mapped ID
    """)
  void saveInsertsTripWithoutReusingMappedId() {
    final TripDto request = tripRequest()
    final Trip trip = new Trip(id: "existing-trip-id", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, passengerSeats: [] as Set,
        plane: new Plane(id: "plane-1", numberOfRows: 1, numberOfColumns: 1))
    final Trip savedTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, passengerSeats: [] as Set)
    final TripResponseDto response = new TripResponseDto(id: "trip-1", cityOfDeparture: "A")
    when(tripMapper.toTripEntity(request)).thenReturn(trip)
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        trip.getPlane(), ARRIVAL_INSTANT, DEPARTURE_INSTANT)).thenReturn(false)
    when(tripRepository.insert(any(Trip))).thenReturn(savedTrip)
    when(tripMapper.toTripResponseDto(savedTrip)).thenReturn(response)

    final TripResponseDto result = tripService.save(request)

    assertEquals("trip-1", result.getId())
    assertEquals("A", result.getCityOfDeparture())
    verify(tripRepository).insert(trip)
    assertNull(trip.getId())
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  @DisplayName("""
    GIVEN: A valid trip request and plane dimensions
    WHEN: Saving the trip
    THEN: Initialize all passenger seats
    AND: Mark them available
    """)
  void saveInitializesPassengerSeatsFromPlaneSpecification() {
    final Trip trip = new Trip(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, passengerSeats: [] as Set,
        plane: new Plane(id: "plane-1", numberOfRows: 2, numberOfColumns: 3))
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(trip)
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        trip.getPlane(), ARRIVAL_INSTANT, DEPARTURE_INSTANT)).thenReturn(false)
    when(tripRepository.insert(any(Trip))).thenReturn(new Trip(
        countryOfDeparture: "Country A", cityOfDeparture: "A", departureTimestamp: DEPARTURE_INSTANT,
        countryOfArrival: "Country B", cityOfArrival: "B", arrivalTimestamp: ARRIVAL_INSTANT,
        passengerSeats: [] as Set))
    final TripDto tripDto = tripRequest()

    tripService.save(tripDto)

    final ArgumentCaptor<Trip> tripCaptor = forClass(Trip)
    verify(tripRepository).insert(tripCaptor.capture())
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
  @DisplayName("""
    GIVEN: A trip specification that already exists
    WHEN: Saving the trip
    THEN: Throw a trip-already-exists exception
    AND: Do not save the trip
    """)
  void saveThrowsWhenTripSpecificationAlreadyExists() {
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(new Trip(
        countryOfDeparture: "Country A", cityOfDeparture: "A", departureTimestamp: DEPARTURE_INSTANT,
        countryOfArrival: "Country B", cityOfArrival: "B", tripClass: TripClass.ECONOMY,
        plane: new Plane(id: "plane-1", numberOfRows: 1, numberOfColumns: 1)))
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(true)

    assertThrows(TripAlreadyExistsException, {
      tripService.save(tripRequest())
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  @DisplayName("""
    GIVEN: A trip that overlaps another trip assigned to the same plane
    WHEN: Saving the trip
    THEN: Throw a plane-already-assigned exception
    AND: Do not insert the trip
    """)
  void saveThrowsWhenPlaneIsAlreadyAssignedDuringTripTime() {
    final Plane plane = new Plane(id: "plane-1", numberOfRows: 1, numberOfColumns: 1)
    final Trip trip = new Trip(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, plane: plane)
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(trip)
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        plane, ARRIVAL_INSTANT, DEPARTURE_INSTANT)).thenReturn(true)

    assertThrows(PlaneAlreadyAssignedException, { tripService.save(tripRequest()) })
    verify(tripRepository, never()).insert(any(Trip))
  }

  @Test
  @DisplayName("""
    GIVEN: An existing trip and updated fields without a duplicate
    WHEN: Updating the trip
    THEN: Apply the provided fields
    AND: Return the updated trip
    """)
  void updateAppliesProvidedFieldsAndReturnsUpdatedTrip() {
    final Trip currentTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, passengerSeats: [] as Set)
    final TripDto request = new TripDto(
        countryOfDeparture: "Country A updated", cityOfDeparture: "A updated",
        departureTimestamp: UPDATE_TIMESTAMP, countryOfArrival: "Country B updated",
        cityOfArrival: "C", arrivalTimestamp: UPDATE_TIMESTAMP, tripClass: TripClass.BUSINESS)
    when(tripMapper.toTripEntity(request)).thenReturn(new Trip(
        countryOfDeparture: "Country A updated", cityOfDeparture: "A updated",
        departureTimestamp: UPDATE_INSTANT, countryOfArrival: "Country B updated",
        cityOfArrival: "C", arrivalTimestamp: UPDATE_INSTANT, tripClass: TripClass.BUSINESS))
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(currentTrip))
    when(tripRepository.existsMatchingTripExceptId(
        "Country A updated", "A updated", UPDATE_INSTANT, "Country B updated", "C", TripClass.BUSINESS,
        "trip-1")).thenReturn(false)
    when(tripRepository.existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThanAndIdNot(
        currentTrip.getPlane(), UPDATE_INSTANT, UPDATE_INSTANT, "trip-1")).thenReturn(false)
    when(tripRepository.save(any(Trip))).thenReturn(currentTrip)
    when(tripMapper.toTripResponseDto(currentTrip)).thenReturn(new TripResponseDto(cityOfArrival: "C"))

    final TripResponseDto result = tripService.update("trip-1", request)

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
  @DisplayName("""
    GIVEN: An update matching another trip
    WHEN: Updating the trip
    THEN: Throw a trip-already-exists exception
    AND: Do not save the trip
    """)
  void updateThrowsWhenTripSpecificationAlreadyExists() {
    final Trip currentTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY)
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(new Trip(cityOfArrival: "C"))
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(currentTrip))
    when(tripRepository.existsMatchingTripExceptId(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "C", TripClass.ECONOMY, "trip-1")).thenReturn(true)

    assertThrows(TripAlreadyExistsException, {
      tripService.update("trip-1", new TripDto(cityOfArrival: "C"))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  @DisplayName("""
    GIVEN: An update that overlaps another trip assigned to the same plane
    WHEN: Updating the trip
    THEN: Throw a plane-already-assigned exception
    AND: Do not save the trip
    """)
  void updateThrowsWhenPlaneIsAlreadyAssignedDuringTripTime() {
    final Plane plane = new Plane(id: "plane-1", numberOfRows: 1, numberOfColumns: 1)
    final Trip currentTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, plane: plane)
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(new Trip(arrivalTimestamp: UPDATE_INSTANT))
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(currentTrip))
    when(tripRepository.existsMatchingTripExceptId(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY, "trip-1")).thenReturn(false)
    when(tripRepository.existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThanAndIdNot(
        plane, UPDATE_INSTANT, DEPARTURE_INSTANT, "trip-1")).thenReturn(true)

    assertThrows(PlaneAlreadyAssignedException, {
      tripService.update("trip-1", new TripDto(arrivalTimestamp: UPDATE_TIMESTAMP))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  @DisplayName("""
    GIVEN: The requested trip does not exist
    WHEN: Updating the trip
    THEN: Throw a trip-not-found exception
    AND: Do not save the trip
    """)
  void updateThrowsWhenTripIsNotFound() {
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(new Trip(cityOfArrival: "C"))
    when(tripRepository.findById("missing-trip")).thenReturn(Optional.empty())

    assertThrows(TripNotFoundException, {
      tripService.update("missing-trip", new TripDto(cityOfArrival: "C"))
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  private static TripDto tripRequest(final boolean oneway = true) {
    return new TripDto(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_TIMESTAMP, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_TIMESTAMP, tripClass: TripClass.ECONOMY, isOneway: oneway, planeId: "plane-1")
  }
}

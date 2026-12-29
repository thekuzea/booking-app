package com.thekuzea.booking.trip.service.impl

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentCaptor
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder

import com.thekuzea.booking.trip.model.dto.TripDto
import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.trip.model.dto.TripSearchDto
import com.thekuzea.booking.trip.model.dto.TripResponseDto
import com.thekuzea.booking.trip.model.dto.TripBookProfileDto
import com.thekuzea.booking.trip.model.entity.PassengerSeat
import com.thekuzea.booking.trip.model.entity.Trip
import com.thekuzea.booking.trip.model.enums.TripClass
import com.thekuzea.booking.trip.model.exception.PassengerSeatAlreadyBookedException
import com.thekuzea.booking.trip.model.exception.PassengerSeatNotFoundException
import com.thekuzea.booking.trip.model.exception.TripPlaneAlreadyAssignedException
import com.thekuzea.booking.trip.model.exception.TripPlaneNotAssignedException
import com.thekuzea.booking.trip.model.exception.TripPlaneNotFoundException
import com.thekuzea.booking.trip.model.exception.TripProfileNotFoundException
import com.thekuzea.booking.trip.model.value.TripPlaneDetails
import com.thekuzea.booking.trip.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.trip.model.exception.TripNotFoundException
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.trip.model.mapper.TripMapper
import com.thekuzea.booking.trip.repository.TripRepository
import com.thekuzea.booking.trip.service.port.TripLocationTimezoneLookup
import com.thekuzea.booking.trip.service.port.TripPlaneLookup
import com.thekuzea.booking.trip.service.port.TripProfileLookup

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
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
import static org.mockito.Mockito.lenient
import static org.mockito.ArgumentMatchers.anyString
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.ArgumentMatchers.nullable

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
  private TripPlaneLookup tripPlaneLookup

  @Mock
  private TripLocationTimezoneLookup tripLocationTimezoneLookup

  @Mock
  private TripProfileLookup tripProfileLookup

  @Mock
  private TripMapper tripMapper

  @Mock
  private PageableResponseMapper pageableResponseMapper

  @InjectMocks
  private TripServiceImpl tripService

  @BeforeEach
  void authenticateAsUser() {
    setAuthentication("profile-1", "ROLE_USER")
    lenient().when(tripLocationTimezoneLookup.findTimezone(any(), any())).thenReturn(Optional.of("UTC"))
  }

  @AfterEach
  void clearAuthentication() {
    SecurityContextHolder.clearContext()
  }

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
  void bookForProfileRejectsUserBookingForAnotherProfile() {
    assertThrows(AccessDeniedException, {
      tripService.bookForProfile(new TripBookProfileDto(
          tripId: "trip-1", profileId: "other-profile", column: "B", row: 2))
    })
    verify(tripRepository, never()).findById("trip-1")
  }

  @Test
  void bookForProfileRejectsAdminBookingForSelf() {
    setAuthentication("admin", "ROLE_ADMIN")
    assertThrows(AccessDeniedException, {
      tripService.bookForProfile(new TripBookProfileDto(
          tripId: "trip-1", profileId: "admin", column: "B", row: 2))
    })
    verify(tripRepository, never()).findById("trip-1")
  }

  @Test
  void bookForProfileAllowsAdminToBookForAnotherExistingProfile() {
    setAuthentication("admin", "ROLE_ADMIN")
    final PassengerSeat seat = new PassengerSeat(column: 'B' as char, row: 2, isAvailable: true)
    final Trip trip = new Trip(id: "trip-1", passengerSeats: [seat] as Set)
    when(tripProfileLookup.existsByUsername("traveler")).thenReturn(true)
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(trip))

    tripService.bookForProfile(new TripBookProfileDto(
        tripId: "trip-1", profileId: "traveler", column: "B", row: 2))

    assertEquals("traveler", seat.getAssignedProfileUsername())
    verify(tripRepository).save(trip)
  }

  @Test
  void bookForProfileRejectsAdminBookingForMissingProfile() {
    setAuthentication("admin", "ROLE_ADMIN")
    when(tripProfileLookup.existsByUsername("missing-profile")).thenReturn(false)

    assertThrows(TripProfileNotFoundException, {
      tripService.bookForProfile(new TripBookProfileDto(
          tripId: "trip-1", profileId: "missing-profile", column: "B", row: 2))
    })
    verify(tripRepository, never()).findById("trip-1")
  }

  private static void setAuthentication(final String username, final String role) {
    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
        username, "unused", [new SimpleGrantedAuthority(role)]))
  }

  @Test
  @DisplayName("""
    GIVEN: Optional search filters and a requested page
    WHEN: Searching one-way trips
    THEN: Return only the requested page with paging metadata
    """)
  void getSpecifiedTripReturnsPageForOneWaySearch() {
    final Instant outboundStart = Instant.parse("2026-01-10T00:00:00Z")
    final Instant outboundEnd = Instant.parse("2026-01-11T00:00:00Z")
    final TripSearchDto request = new TripSearchDto(
        countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: ZonedDateTime.parse("2026-01-10T00:00:00Z"),
        departureTimestampEndExclusive: ZonedDateTime.parse("2026-01-11T00:00:00Z"),
        countryOfArrival: "Country B", cityOfArrival: "B",
        tripClass: TripClass.ECONOMY, isOneway: true)
    final Trip trip = new Trip(cityOfDeparture: "A", passengerSeats: [] as Set)
    when(tripRepository.countSpecifiedTrips(
        "Country A", "A", outboundStart, outboundEnd, "Country B", "B", TripClass.ECONOMY)).thenReturn(3L)
    when(tripRepository.findSpecifiedTrips(
        "Country A", "A", outboundStart, outboundEnd, "Country B", "B", TripClass.ECONOMY, 2L, 1))
        .thenReturn([trip])
    stubTripResponse(trip, new TripResponseDto(cityOfDeparture: "A"))

    final PageableResponseDto<TripResponseDto> result = tripService.getSpecifiedTrip(request, 1, 2)

    assertEquals(1, result.getOffset())
    assertEquals(2, result.getSize())
    assertEquals(3L, result.getTotalItems())
    assertEquals("A", result.getContent().get(0).getCityOfDeparture())
  }

  @Test
  @DisplayName("""
    GIVEN: No dates or class in a search request
    WHEN: Searching one-way trips
    THEN: Search the default two-week UTC date window without a class filter
    """)
  void getSpecifiedTripDefaultsDateRangeAndLeavesClassOptional() {
    final LocalDate today = LocalDate.now(ZoneOffset.UTC)
    final Instant start = today.atStartOfDay(ZoneOffset.UTC).toInstant()
    final Instant end = today.plusWeeks(2).atStartOfDay(ZoneOffset.UTC).toInstant()
    final TripSearchDto request = new TripSearchDto(
        countryOfDeparture: "Country A", cityOfDeparture: "A",
        countryOfArrival: "Country B", cityOfArrival: "B", isOneway: true)
    when(tripRepository.countSpecifiedTrips(
        "Country A", "A", start, end, "Country B", "B", null)).thenReturn(0L)

    final PageableResponseDto<TripResponseDto> result = tripService.getSpecifiedTrip(request, 0, 25)

    assertEquals(0L, result.getTotalItems())
    assertEquals([], result.getContent())
    verify(tripRepository).countSpecifiedTrips(
        "Country A", "A", start, end, "Country B", "B", null)
  }

  @Test
  @DisplayName("""
    GIVEN: A return search page that begins after outbound results
    WHEN: Searching both directions
    THEN: Fill the page from inbound results
    """)
  void getSpecifiedTripPagesReturnDirectionsAsOneResultSet() {
    final Instant outboundStart = Instant.parse("2026-01-10T00:00:00Z")
    final Instant outboundEnd = Instant.parse("2026-01-11T00:00:00Z")
    final Instant returnStart = Instant.parse("2026-01-17T00:00:00Z")
    final Instant returnEnd = Instant.parse("2026-01-18T00:00:00Z")
    final Trip inboundTrip = new Trip(cityOfDeparture: "B", passengerSeats: [] as Set)
    final TripSearchDto request = new TripSearchDto(
        countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: ZonedDateTime.parse("2026-01-10T00:00:00Z"),
        departureTimestampEndExclusive: ZonedDateTime.parse("2026-01-11T00:00:00Z"),
        countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ZonedDateTime.parse("2026-01-17T00:00:00Z"),
        arrivalTimestampEndExclusive: ZonedDateTime.parse("2026-01-18T00:00:00Z"),
        isOneway: false)
    when(tripRepository.countSpecifiedTrips(
        "Country A", "A", outboundStart, outboundEnd, "Country B", "B", null)).thenReturn(1L)
    when(tripRepository.countSpecifiedTrips(
        "Country B", "B", returnStart, returnEnd, "Country A", "A", null)).thenReturn(2L)
    when(tripRepository.findSpecifiedTrips(
        "Country B", "B", returnStart, returnEnd, "Country A", "A", null, 0L, 1))
        .thenReturn([inboundTrip])
    stubTripResponse(inboundTrip, new TripResponseDto(cityOfDeparture: "B"))

    final PageableResponseDto<TripResponseDto> result = tripService.getSpecifiedTrip(request, 1, 1)

    assertEquals(3L, result.getTotalItems())
    assertEquals("B", result.getContent().get(0).getCityOfDeparture())
    verify(tripRepository).findSpecifiedTrips(
        "Country B", "B", returnStart, returnEnd, "Country A", "A", null, 0L, 1)
  }

  @Test
  @DisplayName("""
    GIVEN: A requested trip whose plane is already assigned during that time
    WHEN: Checking for an overlap
    THEN: Report that the plane is unavailable
    """)
  void hasOverlappingTripReportsPlaneUnavailable() {
    final TripDto request = tripRequest()
    final TripPlaneDetails plane = new TripPlaneDetails("plane-1", "Plane", 1, 1)
    when(tripMapper.toTripEntity(request)).thenReturn(new Trip(
        departureTimestamp: DEPARTURE_INSTANT, arrivalTimestamp: ARRIVAL_INSTANT, planeId: plane.getId()))
    when(tripRepository.existsByPlaneIdAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        plane.getId(), ARRIVAL_INSTANT, DEPARTURE_INSTANT)).thenReturn(true)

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
        planeId: "plane-1")
    final Trip savedTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, passengerSeats: [] as Set,
        planeId: "plane-1")
    final TripResponseDto response = new TripResponseDto(id: "trip-1", cityOfDeparture: "A")
    when(tripMapper.toTripEntity(request)).thenReturn(trip)
    when(tripPlaneLookup.findById("plane-1"))
        .thenReturn(Optional.of(new TripPlaneDetails("plane-1", "Plane", 1, 1)))
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.existsByPlaneIdAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        "plane-1", ARRIVAL_INSTANT, DEPARTURE_INSTANT)).thenReturn(false)
    when(tripRepository.insert(any(Trip))).thenReturn(savedTrip)
    stubTripResponse(savedTrip, response)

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
        planeId: "plane-1")
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(trip)
    when(tripPlaneLookup.findById("plane-1"))
        .thenReturn(Optional.of(new TripPlaneDetails("plane-1", "Plane", 2, 3)))
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.existsByPlaneIdAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        "plane-1", ARRIVAL_INSTANT, DEPARTURE_INSTANT)).thenReturn(false)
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
        planeId: "plane-1"))
    when(tripPlaneLookup.findById("plane-1"))
        .thenReturn(Optional.of(new TripPlaneDetails("plane-1", "Plane", 1, 1)))
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(true)

    assertThrows(TripAlreadyExistsException, {
      tripService.save(tripRequest())
    })
    verify(tripRepository, never()).save(any(Trip))
  }

  @Test
  void saveThrowsTripOwnedNotFoundWhenPlaneLookupFails() {
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(new Trip(planeId: "missing-plane"))
    when(tripPlaneLookup.findById("missing-plane")).thenReturn(Optional.empty())

    assertThrows(TripPlaneNotFoundException, { tripService.save(tripRequest()) })
    verify(tripRepository, never()).insert(any(Trip))
  }

  @Test
  void saveThrowsWhenNoPlaneWasProvided() {
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(new Trip())

    assertThrows(TripPlaneNotAssignedException, { tripService.save(tripRequest()) })
    verify(tripPlaneLookup, never()).findById(any())
    verify(tripRepository, never()).insert(any(Trip))
  }

  @Test
  @DisplayName("""
    GIVEN: A trip that overlaps another trip assigned to the same plane
    WHEN: Saving the trip
    THEN: Throw a plane-already-assigned exception
    AND: Do not insert the trip
    """)
  void saveThrowsWhenPlaneIsAlreadyAssignedDuringTripTime() {
    final TripPlaneDetails plane = new TripPlaneDetails("plane-1", "Plane", 1, 1)
    final Trip trip = new Trip(countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, planeId: plane.getId())
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(trip)
    when(tripPlaneLookup.findById("plane-1")).thenReturn(Optional.of(plane))
    when(tripRepository.existsMatchingTrip(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY)).thenReturn(false)
    when(tripRepository.existsByPlaneIdAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        plane.getId(), ARRIVAL_INSTANT, DEPARTURE_INSTANT)).thenReturn(true)

    assertThrows(TripPlaneAlreadyAssignedException, { tripService.save(tripRequest()) })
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
    when(tripRepository.existsByPlaneIdAndDepartureTimestampLessThanAndArrivalTimestampGreaterThanAndIdNot(
        currentTrip.getPlaneId(), UPDATE_INSTANT, UPDATE_INSTANT, "trip-1")).thenReturn(false)
    when(tripRepository.save(any(Trip))).thenReturn(currentTrip)
    stubTripResponse(currentTrip, new TripResponseDto(cityOfArrival: "C"))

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
    final TripPlaneDetails plane = new TripPlaneDetails("plane-1", "Plane", 1, 1)
    final Trip currentTrip = new Trip(id: "trip-1", countryOfDeparture: "Country A", cityOfDeparture: "A",
        departureTimestamp: DEPARTURE_INSTANT, countryOfArrival: "Country B", cityOfArrival: "B",
        arrivalTimestamp: ARRIVAL_INSTANT, tripClass: TripClass.ECONOMY, planeId: plane.getId())
    when(tripMapper.toTripEntity(any(TripDto))).thenReturn(new Trip(arrivalTimestamp: UPDATE_INSTANT))
    when(tripRepository.findById("trip-1")).thenReturn(Optional.of(currentTrip))
    when(tripRepository.existsMatchingTripExceptId(
        "Country A", "A", DEPARTURE_INSTANT, "Country B", "B", TripClass.ECONOMY, "trip-1")).thenReturn(false)
    when(tripRepository.existsByPlaneIdAndDepartureTimestampLessThanAndArrivalTimestampGreaterThanAndIdNot(
        plane.getId(), UPDATE_INSTANT, DEPARTURE_INSTANT, "trip-1")).thenReturn(true)

    assertThrows(TripPlaneAlreadyAssignedException, {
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

  private void stubTripResponse(final Trip trip, final TripResponseDto response) {
    when(tripMapper.toTripResponseDto(
        eq(trip), nullable(TripPlaneDetails), anyString(), anyString())).thenReturn(response)
  }
}

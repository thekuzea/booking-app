package com.thekuzea.booking.trip.service.impl

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.trip.model.dto.TripBookProfileDto
import com.thekuzea.booking.trip.model.dto.TripDto
import com.thekuzea.booking.trip.model.dto.TripResponseDto
import com.thekuzea.booking.trip.model.dto.TripSearchDto
import com.thekuzea.booking.trip.model.entity.PassengerSeat
import com.thekuzea.booking.trip.model.entity.Trip
import com.thekuzea.booking.trip.model.exception.PassengerSeatAlreadyBookedException
import com.thekuzea.booking.trip.model.exception.PassengerSeatNotFoundException
import com.thekuzea.booking.trip.model.exception.TripLocationNotFoundException
import com.thekuzea.booking.trip.model.exception.TripPlaneAlreadyAssignedException
import com.thekuzea.booking.trip.model.exception.TripPlaneNotAssignedException
import com.thekuzea.booking.trip.model.exception.TripPlaneNotFoundException
import com.thekuzea.booking.trip.model.exception.TripProfileNotFoundException
import com.thekuzea.booking.trip.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.trip.model.exception.TripNotFoundException
import com.thekuzea.booking.trip.model.value.TripPlaneDetails
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.trip.model.mapper.TripMapper
import com.thekuzea.booking.trip.repository.TripRepository
import com.thekuzea.booking.trip.service.TripService
import com.thekuzea.booking.trip.service.port.TripLocationTimezoneLookup
import com.thekuzea.booking.trip.service.port.TripPlaneLookup
import com.thekuzea.booking.trip.service.port.TripProfileLookup

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.ZonedDateTime

@Service
@Transactional(readOnly = true)
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class TripServiceImpl implements TripService {

  private final TripRepository tripRepository

  private final TripPlaneLookup tripPlaneLookup

  private final TripLocationTimezoneLookup tripLocationTimezoneLookup

  private final TripProfileLookup tripProfileLookup

  private final TripMapper tripMapper

  private final PageableResponseMapper pageableResponseMapper

  @Override
  PageableResponseDto<TripResponseDto> getAll(final int offset, final int size) {
    final PageRequest pageable = PageRequest.of(offset, size)
    final Page<TripResponseDto> page = tripRepository.findAll(pageable)
        .map { Trip trip -> toTripResponseDto(trip) }

    return pageableResponseMapper.toPageableResponseDto(page)
  }

  @Override
  PageableResponseDto<TripResponseDto> getSpecifiedTrip(
      final TripSearchDto trip,
      final int offset,
      final int size
  ) {
    final PageRequest pageable = PageRequest.of(offset, size)
    ZonedDateTime departureTimestamp = trip.getDepartureTimestamp()
    ZonedDateTime departureTimestampEndExclusive = trip.getDepartureTimestampEndExclusive()
    ZonedDateTime arrivalTimestamp = trip.getArrivalTimestamp()
    ZonedDateTime arrivalTimestampEndExclusive = trip.getArrivalTimestampEndExclusive()

    if (departureTimestamp == null && departureTimestampEndExclusive == null
        && arrivalTimestamp == null && arrivalTimestampEndExclusive == null) {
      final LocalDate today = LocalDate.now(ZoneOffset.UTC)
      departureTimestamp = today.atStartOfDay(ZoneOffset.UTC)
      departureTimestampEndExclusive = today.plusWeeks(2).atStartOfDay(ZoneOffset.UTC)
      arrivalTimestamp = departureTimestamp
      arrivalTimestampEndExclusive = departureTimestampEndExclusive
    }

    final Instant departureStart = toInstant(departureTimestamp)
    final Instant departureEnd = toInstant(departureTimestampEndExclusive)
    final Instant arrivalStart = toInstant(arrivalTimestamp)
    final Instant arrivalEnd = toInstant(arrivalTimestampEndExclusive)

    final long inboundTotal = trip.getIsOneway()
        ? 0
        : tripRepository.countSpecifiedTrips(
        trip.getCountryOfArrival(), trip.getCityOfArrival(), arrivalStart, arrivalEnd,
        trip.getCountryOfDeparture(), trip.getCityOfDeparture(), trip.getTripClass())

    final long outboundTotal = tripRepository.countSpecifiedTrips(
        trip.getCountryOfDeparture(), trip.getCityOfDeparture(), departureStart, departureEnd,
        trip.getCountryOfArrival(), trip.getCityOfArrival(), trip.getTripClass()
    )

    final long pageStart = pageable.getOffset()
    final long outboundSkip = Math.min(pageStart, outboundTotal)
    final int outboundLimit = (int) Math.min(size, outboundTotal - outboundSkip)
    final List<Trip> pageTrips = new ArrayList<>()

    if (outboundLimit > 0) {
      pageTrips.addAll(tripRepository.findSpecifiedTrips(
          trip.getCountryOfDeparture(), trip.getCityOfDeparture(), departureStart, departureEnd,
          trip.getCountryOfArrival(), trip.getCityOfArrival(), trip.getTripClass(),
          outboundSkip, outboundLimit))
    }

    if (!trip.getIsOneway()) {
      final long inboundSkip = Math.max(0L, pageStart - outboundTotal)
      final int inboundLimitForPage = size - outboundLimit

      if (inboundLimitForPage > 0 && inboundSkip < inboundTotal) {
        pageTrips.addAll(tripRepository.findSpecifiedTrips(
            trip.getCountryOfArrival(), trip.getCityOfArrival(), arrivalStart, arrivalEnd,
            trip.getCountryOfDeparture(), trip.getCityOfDeparture(), trip.getTripClass(),
            inboundSkip, (int) Math.min(inboundLimitForPage, inboundTotal - inboundSkip)))
      }
    }

    return PageableResponseDto<TripResponseDto>.builder()
        .offset(offset)
        .size(size)
        .totalItems(outboundTotal + inboundTotal)
        .content(toTripResponseDtoList(pageTrips))
        .build()
  }

  @Override
  boolean hasOverlappingTrip(final TripDto tripDto) {
    final Trip trip = tripMapper.toTripEntity(tripDto)
    return tripOverlapsExistingTrip(trip)
  }

  @Override
  @Transactional
  TripResponseDto save(final TripDto tripDto) {
    final Trip trip = tripMapper.toTripEntity(tripDto)
    trip.setId(null)
    final TripPlaneDetails plane = requirePlane(trip.getPlaneId())
    trip.initializePassengerSeats(plane.getNumberOfRows(), plane.getNumberOfColumns())

    if (tripRepository.existsMatchingTrip(
        trip.getCountryOfDeparture(), trip.getCityOfDeparture(), trip.getDepartureTimestamp(),
        trip.getCountryOfArrival(), trip.getCityOfArrival(), trip.getTripClass()
    )) {
      throw new TripAlreadyExistsException()
    }
    if (tripOverlapsExistingTrip(trip)) {
      throw new TripPlaneAlreadyAssignedException()
    }

    final Trip savedTrip = tripRepository.insert(trip)
    return toTripResponseDto(savedTrip)
  }

  @Override
  @Transactional
  TripResponseDto update(final String id, final TripDto tripDto) {
    final Trip trip = tripMapper.toTripEntity(tripDto)
    final Trip currentTrip = tripRepository.findById(id).orElseThrow { new TripNotFoundException(id) }

    if (trip.getCountryOfDeparture() != null) {
      currentTrip.setCountryOfDeparture(trip.getCountryOfDeparture())
    }
    if (trip.getCityOfDeparture() != null) {
      currentTrip.setCityOfDeparture(trip.getCityOfDeparture())
    }
    if (trip.getDepartureTimestamp() != null) {
      currentTrip.setDepartureTimestamp(trip.getDepartureTimestamp())
    }
    if (trip.getCountryOfArrival() != null) {
      currentTrip.setCountryOfArrival(trip.getCountryOfArrival())
    }
    if (trip.getCityOfArrival() != null) {
      currentTrip.setCityOfArrival(trip.getCityOfArrival())
    }
    if (trip.getArrivalTimestamp() != null) {
      currentTrip.setArrivalTimestamp(trip.getArrivalTimestamp())
    }
    if (trip.getTripClass() != null) {
      currentTrip.setTripClass(trip.getTripClass())
    }

    if (tripRepository.existsMatchingTripExceptId(
        currentTrip.getCountryOfDeparture(), currentTrip.getCityOfDeparture(), currentTrip.getDepartureTimestamp(),
        currentTrip.getCountryOfArrival(), currentTrip.getCityOfArrival(), currentTrip.getTripClass(), id
    )) {
      throw new TripAlreadyExistsException()
    }

    if (tripRepository.existsByPlaneIdAndDepartureTimestampLessThanAndArrivalTimestampGreaterThanAndIdNot(
        currentTrip.getPlaneId(), currentTrip.getArrivalTimestamp(), currentTrip.getDepartureTimestamp(), id
    )) {
      throw new TripPlaneAlreadyAssignedException()
    }

    final Trip savedTrip = tripRepository.save(currentTrip)
    return toTripResponseDto(savedTrip)
  }

  @Override
  @Transactional
  void bookForProfile(final TripBookProfileDto booking) {
    final Authentication authentication = SecurityContextHolder.getContext().getAuthentication()
    final String requesterUsername = authentication.getName()
    final boolean isAdmin = authentication.getAuthorities()
        .any { authority -> authority.getAuthority() == "ROLE_ADMIN" }

    if (isAdmin ? booking.getProfileId() == requesterUsername : booking.getProfileId() != requesterUsername) {
      throw new AccessDeniedException("You are not allowed to book a seat for this profile.")
    }
    if (isAdmin && !tripProfileLookup.existsByUsername(booking.getProfileId())) {
      throw new TripProfileNotFoundException(booking.getProfileId())
    }

    final Trip trip = tripRepository.findById(booking.getTripId())
        .orElseThrow(() -> new TripNotFoundException(booking.getTripId()))

    final char column = booking.getColumn().charAt(0)
    PassengerSeat selectedSeat = null

    if (trip.getPassengerSeats() != null) {
      for (final PassengerSeat seat : trip.getPassengerSeats()) {
        if (seat.getColumn() == column && seat.getRow() == booking.getRow()) {
          selectedSeat = seat
          break
        }
      }
    }
    if (selectedSeat == null) {
      throw new PassengerSeatNotFoundException(booking.getColumn(), booking.getRow())
    }
    if (!selectedSeat.getIsAvailable()) {
      throw new PassengerSeatAlreadyBookedException(booking.getColumn(), booking.getRow())
    }

    if (trip.getPassengerSeats() != null) {
      for (final PassengerSeat seat : trip.getPassengerSeats()) {
        if (seat.getAssignedProfileUsername() == booking.getProfileId()) {
          seat.setAssignedProfileUsername(null)
          seat.setIsAvailable(true)
        }
      }
    }

    selectedSeat.setAssignedProfileUsername(booking.getProfileId())
    selectedSeat.setIsAvailable(false)
    tripRepository.save(trip)
  }

  private List<TripResponseDto> toTripResponseDtoList(final List<Trip> trips) {
    return trips.collect { Trip trip -> toTripResponseDto(trip) }
  }

  private TripResponseDto toTripResponseDto(final Trip trip) {
    final TripPlaneDetails plane = trip.getPlaneId() == null
        ? null
        : tripPlaneLookup.findById(trip.getPlaneId()).orElse(null)
    final String departureTimezone = tripLocationTimezoneLookup
        .findTimezone(trip.getCountryOfDeparture(), trip.getCityOfDeparture())
        .orElseThrow(() -> new TripLocationNotFoundException(
            trip.getCountryOfDeparture(), trip.getCityOfDeparture()))
    final String arrivalTimezone = tripLocationTimezoneLookup
        .findTimezone(trip.getCountryOfArrival(), trip.getCityOfArrival())
        .orElseThrow(() -> new TripLocationNotFoundException(
            trip.getCountryOfArrival(), trip.getCityOfArrival()))

    return tripMapper.toTripResponseDto(trip, plane, departureTimezone, arrivalTimezone)
  }

  private TripPlaneDetails requirePlane(final String planeId) {
    if (planeId == null) {
      throw new TripPlaneNotAssignedException()
    }
    return tripPlaneLookup.findById(planeId)
        .orElseThrow(() -> new TripPlaneNotFoundException(planeId))
  }

  private static Instant toInstant(final ZonedDateTime timestamp) {
    return timestamp == null ? null : timestamp.toInstant()
  }

  private boolean tripOverlapsExistingTrip(final Trip trip) {
    return tripRepository.existsByPlaneIdAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        trip.getPlaneId(), trip.getArrivalTimestamp(), trip.getDepartureTimestamp()
    )
  }
}

package com.thekuzea.booking.service.impl

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.apache.commons.collections4.CollectionUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.model.dto.TripBookProfileDto
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.entity.PassengerSeat
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripClass
import com.thekuzea.booking.model.enums.TripType
import com.thekuzea.booking.model.exception.PassengerSeatAlreadyBookedException
import com.thekuzea.booking.model.exception.PassengerSeatNotFoundException
import com.thekuzea.booking.model.exception.PlaneAlreadyAssignedException
import com.thekuzea.booking.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.model.exception.TripNotFoundException
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.model.mapper.TripMapper
import com.thekuzea.booking.repository.TripRepository
import com.thekuzea.booking.service.TripService

import java.time.ZonedDateTime

@Service
@Transactional(readOnly = true)
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class TripServiceImpl implements TripService {

  private final TripRepository tripRepository

  private final TripMapper tripMapper

  private final PageableResponseMapper pageableResponseMapper

  @Override
  PageableResponseDto<TripResponseDto> getAll(final int offset, final int size) {
    final PageRequest pageable = PageRequest.of(offset, size)
    final Page<TripResponseDto> page = tripRepository.findAll(pageable)
        .map { Trip trip -> tripMapper.toTripResponseDto(trip) }

    return pageableResponseMapper.toPageableResponseDto(page)
  }

  @Override
  Map<TripType, List<TripResponseDto>> getSpecifiedTrip(final TripDto trip) {
    final Map<TripType, List<TripResponseDto>> specifiedTrips = new EnumMap<>(TripType)
    final List<Trip> tripsTo = searchSpecifiedTrips(
        trip.getCountryOfDeparture(), trip.getCityOfDeparture(), trip.getDepartureTimestamp(),
        trip.getDepartureTimestampEndExclusive(), trip.getCountryOfArrival(), trip.getCityOfArrival(),
        trip.getTripClass()
    )

    if (trip.getIsOneway()) {
      if (CollectionUtils.isEmpty(tripsTo)) {
        throw new TripNotFoundException()
      }

      specifiedTrips.put(TripType.ONEWAY, toTripResponseDtoList(tripsTo))
      return specifiedTrips
    }

    final List<Trip> tripsFrom = searchSpecifiedTrips(
        trip.getCountryOfArrival(), trip.getCityOfArrival(), trip.getArrivalTimestamp(),
        trip.getArrivalTimestampEndExclusive(), trip.getCountryOfDeparture(), trip.getCityOfDeparture(),
        trip.getTripClass()
    )

    if (CollectionUtils.isEmpty(tripsTo) || CollectionUtils.isEmpty(tripsFrom)) {
      throw new TripNotFoundException()
    }

    specifiedTrips.put(TripType.BI_DIRECTIONAL, toTripResponseDtoList(tripsTo) + toTripResponseDtoList(tripsFrom))
    return specifiedTrips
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
    trip.initializePassengerSeats()

    if (tripRepository.existsMatchingTrip(
        trip.getCountryOfDeparture(), trip.getCityOfDeparture(), trip.getDepartureTimestamp(),
        trip.getCountryOfArrival(), trip.getCityOfArrival(), trip.getTripClass()
    )) {
      throw new TripAlreadyExistsException()
    }
    if (tripOverlapsExistingTrip(trip)) {
      throw new PlaneAlreadyAssignedException()
    }

    final Trip savedTrip = tripRepository.insert(trip)
    return tripMapper.toTripResponseDto(savedTrip)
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

    if (tripRepository.existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThanAndIdNot(
        currentTrip.getPlane(), currentTrip.getArrivalTimestamp(), currentTrip.getDepartureTimestamp(), id
    )) {
      throw new PlaneAlreadyAssignedException()
    }

    final Trip savedTrip = tripRepository.save(currentTrip)
    return tripMapper.toTripResponseDto(savedTrip)
  }

  @Override
  @Transactional
  void bookForProfile(final TripBookProfileDto booking) {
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
    return trips.collect { Trip trip -> tripMapper.toTripResponseDto(trip) }
  }

  private List<Trip> searchSpecifiedTrips(
      final String countryOfDeparture,
      final String cityOfDeparture,
      final ZonedDateTime departureTimestamp,
      final ZonedDateTime departureTimestampEndExclusive,
      final String countryOfArrival,
      final String cityOfArrival,
      final TripClass tripClass
  ) {
    if (departureTimestampEndExclusive == null) {
      return tripRepository.searchSpecifiedTrip(
          countryOfDeparture, cityOfDeparture, departureTimestamp.toInstant(),
          countryOfArrival, cityOfArrival, tripClass
      )
    }

    return tripRepository.searchSpecifiedTripsInDateRange(
        countryOfDeparture, cityOfDeparture, departureTimestamp.toInstant(),
        departureTimestampEndExclusive.toInstant(), countryOfArrival, cityOfArrival, tripClass
    )
  }

  private boolean tripOverlapsExistingTrip(final Trip trip) {
    return tripRepository.existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
        trip.getPlane(), trip.getArrivalTimestamp(), trip.getDepartureTimestamp()
    )
  }
}

package com.thekuzea.booking.service.impl

import groovy.transform.TupleConstructor
import org.apache.commons.collections4.CollectionUtils
import org.springframework.stereotype.Service

import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripType
import com.thekuzea.booking.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.model.exception.TripNotFoundException
import com.thekuzea.booking.model.mapper.TripMapper
import com.thekuzea.booking.repository.TripRepository
import com.thekuzea.booking.service.TripService

@Service
@TupleConstructor(includeFields = true, defaults = false)
class TripServiceImpl implements TripService {

  private final TripRepository tripRepository

  private final TripMapper tripMapper

  @Override
  List<TripResponseDto> getAll() {
    return toTripResponseDtoList(tripRepository.findAll())
  }

  @Override
  Map<TripType, List<TripResponseDto>> getSpecifiedTrip(final TripDto trip) {
    final Map<TripType, List<TripResponseDto>> specifiedTrips = new EnumMap<>(TripType)
    final List<Trip> tripsTo = tripRepository.searchSpecifiedTrip(
        trip.getCountryOfDeparture(), trip.getCityOfDeparture(), trip.getDepartureTimestamp(),
        trip.getCountryOfArrival(), trip.getCityOfArrival(), trip.getTripClass()
    )

    if (trip.getIsOneway()) {
      if (CollectionUtils.isEmpty(tripsTo)) {
        throw new TripNotFoundException()
      }

      specifiedTrips.put(TripType.ONEWAY, toTripResponseDtoList(tripsTo))
      return specifiedTrips
    }

    final List<Trip> tripsFrom = tripRepository.searchSpecifiedTrip(
        trip.getCountryOfArrival(), trip.getCityOfArrival(), trip.getArrivalTimestamp(),
        trip.getCountryOfDeparture(), trip.getCityOfDeparture(), trip.getTripClass()
    )

    if (CollectionUtils.isEmpty(tripsTo) || CollectionUtils.isEmpty(tripsFrom)) {
      throw new TripNotFoundException()
    }

    specifiedTrips.put(TripType.BI_DIRECTIONAL, toTripResponseDtoList(tripsTo) + toTripResponseDtoList(tripsFrom))
    return specifiedTrips
  }

  @Override
  TripResponseDto save(final TripDto tripDto) {
    final Trip trip = tripMapper.toTripEntity(tripDto)
    if (tripRepository.existsMatchingTrip(
        trip.getCountryOfDeparture(), trip.getCityOfDeparture(), trip.getDepartureTimestamp(),
        trip.getCountryOfArrival(), trip.getCityOfArrival(), trip.getTripClass()
    )) {
      throw new TripAlreadyExistsException()
    }

    final Trip savedTrip = tripRepository.save(trip)
    return tripMapper.toTripResponseDto(savedTrip)
  }

  @Override
  TripResponseDto update(final String id, final TripDto tripDto) {
    final Trip trip = tripMapper.toTripEntity(tripDto)
    final Trip currentTrip = tripRepository.findById(id).orElseThrow { new TripNotFoundException(id) }

    if (trip.getPlane() != null) {
      currentTrip.setPlane(trip.getPlane())
    }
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
    if (trip.getPassengers() != null) {
      currentTrip.setPassengers(trip.getPassengers())
    }

    if (tripRepository.existsMatchingTripExceptId(
        currentTrip.getCountryOfDeparture(), currentTrip.getCityOfDeparture(), currentTrip.getDepartureTimestamp(),
        currentTrip.getCountryOfArrival(), currentTrip.getCityOfArrival(), currentTrip.getTripClass(), id
    )) {
      throw new TripAlreadyExistsException()
    }

    final Trip savedTrip = tripRepository.save(currentTrip)
    return tripMapper.toTripResponseDto(savedTrip)
  }

  private List<TripResponseDto> toTripResponseDtoList(final List<Trip> trips) {
    return trips.collect { Trip trip -> tripMapper.toTripResponseDto(trip) }
  }
}

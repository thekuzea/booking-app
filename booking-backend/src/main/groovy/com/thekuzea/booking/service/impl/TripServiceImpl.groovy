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
    final List<Trip> tripsTo = tripRepository.searchSpecifiedTrip(trip.getPlaceOfDeparture(),
        trip.getPlaceOfArrival(), trip.getDepartureDate(), trip.getTripClass())

    if (trip.getIsOneway()) {
      if (CollectionUtils.isEmpty(tripsTo)) {
        throw new TripNotFoundException()
      }

      specifiedTrips.put(TripType.ONEWAY, toTripResponseDtoList(tripsTo))
      return specifiedTrips
    }

    final List<Trip> tripsFrom = tripRepository.searchSpecifiedTrip(trip.getPlaceOfArrival(),
        trip.getPlaceOfDeparture(), trip.getReturningDate(), trip.getTripClass())

    if (CollectionUtils.isEmpty(tripsTo) || CollectionUtils.isEmpty(tripsFrom)) {
      throw new TripNotFoundException()
    }

    specifiedTrips.put(TripType.BI_DIRECTIONAL, toTripResponseDtoList(tripsTo) + toTripResponseDtoList(tripsFrom))
    return specifiedTrips
  }

  @Override
  TripResponseDto save(final TripDto tripDto) {
    final Trip trip = tripMapper.toTripEntity(tripDto)
    if (tripRepository.existsByPlaceOfDepartureAndPlaceOfArrivalAndDepartureDateAndTripClass(
        trip.getPlaceOfDeparture(), trip.getPlaceOfArrival(), trip.getDepartureDate(), trip.getTripClass())) {
      throw new TripAlreadyExistsException()
    }

    final Trip savedTrip = tripRepository.save(trip)
    return tripMapper.toTripResponseDto(savedTrip)
  }

  @Override
  TripResponseDto update(final String id, final TripDto tripDto) {
    final Trip trip = tripMapper.toTripEntity(tripDto)
    Trip currentTrip

    try {
      currentTrip = tripRepository.findById(id).get()
    } catch (NoSuchElementException ignored) {
      return null
    }

    if (currentTrip != null) {
      if (trip.plane != null) {
        currentTrip.plane = trip.plane
      }
      if (trip.departureDate != null) {
        currentTrip.departureDate = trip.departureDate
      }
      if (trip.placeOfDeparture != null) {
        currentTrip.placeOfDeparture = trip.placeOfDeparture
      }
      if (trip.placeOfArrival != null) {
        currentTrip.placeOfArrival = trip.placeOfArrival
      }
      if (trip.tripClass != null) {
        currentTrip.tripClass = trip.tripClass
      }
      if (trip.passengers != null) {
        currentTrip.passengers = trip.passengers
      }

      final Trip savedTrip = tripRepository.save(currentTrip)
      return tripMapper.toTripResponseDto(savedTrip)
    }

    return null
  }

  private List<TripResponseDto> toTripResponseDtoList(final List<Trip> trips) {
    return trips.collect { Trip trip -> tripMapper.toTripResponseDto(trip) }
  }
}

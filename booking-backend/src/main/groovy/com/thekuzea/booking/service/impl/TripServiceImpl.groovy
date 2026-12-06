package com.thekuzea.booking.service.impl

import groovy.transform.TupleConstructor
import org.springframework.stereotype.Service

import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.repository.TripRepository
import com.thekuzea.booking.service.TripService

@Service
@TupleConstructor(includeFields = true, defaults = false)
class TripServiceImpl implements TripService {

  private final TripRepository tripRepository

  @Override
  List<Trip> getAll() {
    return tripRepository.findAll()
  }

  @Override
  Trip getById(final String id) {
    return tripRepository.findById(id).get()
  }

  @Override
  List<Trip> getSpecifiedOneway(final Trip trip) {
    return tripRepository.searchSpecifiedTrip(trip.placeOfDeparture, trip.placeOfArrival, trip.departureDate,
        trip.tripClass)
  }

  @Override
  List<List<Trip>> getSpecifiedWithReturn(final Trip trip) {
    final List<List<Trip>> doubleList = new ArrayList<>()

    final List<Trip> listTo = tripRepository.searchSpecifiedTrip(trip.placeOfDeparture, trip.placeOfArrival,
        trip.departureDate, trip.tripClass)

    final List<Trip> listFrom = tripRepository.searchSpecifiedTrip(trip.placeOfArrival, trip.placeOfDeparture,
        trip.returningDate, trip.tripClass)

    doubleList.add(listTo)
    doubleList.add(listFrom)

    return doubleList
  }

  @Override
  Trip save(final Trip trip) {
    final List<Trip> tempTripList = tripRepository.findAll()

    for (def it in tempTripList) {
      if (it == trip) {
        return null
      }
    }

    tripRepository.save(trip)
    return trip
  }

  @Override
  Trip update(final String id, final Trip trip) {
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

      tripRepository.save(currentTrip)
      return currentTrip
    }

    return null
  }

  @Override
  Trip delete(String id) {
    final Optional<Trip> trip = tripRepository.findById(id)

    if (!trip.isPresent()) {
      tripRepository.delete(trip.get())

      return trip.get()
    }

    return null
  }
}

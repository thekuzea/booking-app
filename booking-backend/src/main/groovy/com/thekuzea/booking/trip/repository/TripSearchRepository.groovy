package com.thekuzea.booking.trip.repository

import java.time.Instant

import com.thekuzea.booking.trip.model.entity.Trip
import com.thekuzea.booking.trip.model.enums.TripClass

interface TripSearchRepository {

  List<Trip> findSpecifiedTrips(
      String countryOfDeparture,
      String cityOfDeparture,
      Instant departureTimestamp,
      Instant departureTimestampEndExclusive,
      String countryOfArrival,
      String cityOfArrival,
      TripClass tripClass,
      long skip,
      int limit
  )

  long countSpecifiedTrips(
      String countryOfDeparture,
      String cityOfDeparture,
      Instant departureTimestamp,
      Instant departureTimestampEndExclusive,
      String countryOfArrival,
      String cityOfArrival,
      TripClass tripClass
  )
}

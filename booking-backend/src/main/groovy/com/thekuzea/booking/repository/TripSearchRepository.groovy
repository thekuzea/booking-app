package com.thekuzea.booking.repository

import java.time.Instant

import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripClass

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

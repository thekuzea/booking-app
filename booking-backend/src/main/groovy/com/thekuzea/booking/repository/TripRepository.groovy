package com.thekuzea.booking.repository

import java.time.Instant

import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripClass

@Repository
interface TripRepository extends MongoRepository<Trip, String> {

  boolean existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThan(
      Plane plane,
      Instant arrivalTimestamp,
      Instant departureTimestamp
  )

  boolean existsByPlaneAndDepartureTimestampLessThanAndArrivalTimestampGreaterThanAndIdNot(
      Plane plane,
      Instant arrivalTimestamp,
      Instant departureTimestamp,
      String id
  )

  @Query("""
    {
      'countryOfDeparture': ?#{#countryOfDeparture},
      'cityOfDeparture': ?#{#cityOfDeparture},
      'departureTimestamp': ?#{#departureTimestamp},
      'countryOfArrival': ?#{#countryOfArrival},
      'cityOfArrival': ?#{#cityOfArrival},
      'tripClass': ?#{#tripClass}
    }
    """)
  List<Trip> searchSpecifiedTrip(
      @Param("countryOfDeparture") String countryOfDeparture,
      @Param("cityOfDeparture") String cityOfDeparture,
      @Param("departureTimestamp") Instant departureTimestamp,
      @Param("countryOfArrival") String countryOfArrival,
      @Param("cityOfArrival") String cityOfArrival,
      @Param("tripClass") TripClass tripClass
  )

  @Query("""
    {
      'countryOfDeparture': ?#{#countryOfDeparture},
      'cityOfDeparture': ?#{#cityOfDeparture},
      'departureTimestamp': {
        '\$gte': ?#{#departureTimestamp},
        '\$lt': ?#{#departureTimestampEndExclusive}
      },
      'countryOfArrival': ?#{#countryOfArrival},
      'cityOfArrival': ?#{#cityOfArrival},
      'tripClass': ?#{#tripClass}
    }
    """)
  List<Trip> searchSpecifiedTripsInDateRange(
      @Param("countryOfDeparture") String countryOfDeparture,
      @Param("cityOfDeparture") String cityOfDeparture,
      @Param("departureTimestamp") Instant departureTimestamp,
      @Param("departureTimestampEndExclusive") Instant departureTimestampEndExclusive,
      @Param("countryOfArrival") String countryOfArrival,
      @Param("cityOfArrival") String cityOfArrival,
      @Param("tripClass") TripClass tripClass
  )

  @Query(value = """
    {
      'countryOfDeparture': ?#{#countryOfDeparture},
      'cityOfDeparture': ?#{#cityOfDeparture},
      'departureTimestamp': ?#{#departureTimestamp},
      'countryOfArrival': ?#{#countryOfArrival},
      'cityOfArrival': ?#{#cityOfArrival},
      'tripClass': ?#{#tripClass}
    }
    """, exists = true)
  boolean existsMatchingTrip(
      @Param("countryOfDeparture") String countryOfDeparture,
      @Param("cityOfDeparture") String cityOfDeparture,
      @Param("departureTimestamp") Instant departureTimestamp,
      @Param("countryOfArrival") String countryOfArrival,
      @Param("cityOfArrival") String cityOfArrival,
      @Param("tripClass") TripClass tripClass
  )

  @Query(value = """
    {
      'countryOfDeparture': ?#{#countryOfDeparture},
      'cityOfDeparture': ?#{#cityOfDeparture},
      'departureTimestamp': ?#{#departureTimestamp},
      'countryOfArrival': ?#{#countryOfArrival},
      'cityOfArrival': ?#{#cityOfArrival},
      'tripClass': ?#{#tripClass},
      '_id': {'\$ne': ?#{#id}}
    }
    """, exists = true)
  boolean existsMatchingTripExceptId(
      @Param("countryOfDeparture") String countryOfDeparture,
      @Param("cityOfDeparture") String cityOfDeparture,
      @Param("departureTimestamp") Instant departureTimestamp,
      @Param("countryOfArrival") String countryOfArrival,
      @Param("cityOfArrival") String cityOfArrival,
      @Param("tripClass") TripClass tripClass,
      @Param("id") String id
  )
}

package com.thekuzea.booking.repository

import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripClass
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

import java.time.ZonedDateTime

@Repository
interface TripRepository extends MongoRepository<Trip, String> {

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
      @Param("departureTimestamp") ZonedDateTime departureTimestamp,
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
      @Param("departureTimestamp") ZonedDateTime departureTimestamp,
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
      @Param("departureTimestamp") ZonedDateTime departureTimestamp,
      @Param("countryOfArrival") String countryOfArrival,
      @Param("cityOfArrival") String cityOfArrival,
      @Param("tripClass") TripClass tripClass,
      @Param("id") String id
  )
}

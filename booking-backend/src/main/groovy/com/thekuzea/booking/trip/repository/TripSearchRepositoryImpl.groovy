package com.thekuzea.booking.trip.repository

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query

import com.thekuzea.booking.trip.model.entity.Trip
import com.thekuzea.booking.trip.model.enums.TripClass

import java.time.Instant

@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class TripSearchRepositoryImpl implements TripSearchRepository {

  private final MongoTemplate mongoTemplate

  @Override
  List<Trip> findSpecifiedTrips(
      final String countryOfDeparture,
      final String cityOfDeparture,
      final Instant departureTimestamp,
      final Instant departureTimestampEndExclusive,
      final String countryOfArrival,
      final String cityOfArrival,
      final TripClass tripClass,
      final long skip,
      final int limit
  ) {
    final Query query = createQuery(
        countryOfDeparture, cityOfDeparture, departureTimestamp, departureTimestampEndExclusive,
        countryOfArrival, cityOfArrival, tripClass
    )

    query.skip(skip).limit(limit)
    return mongoTemplate.find(query, Trip)
  }

  @Override
  long countSpecifiedTrips(
      final String countryOfDeparture,
      final String cityOfDeparture,
      final Instant departureTimestamp,
      final Instant departureTimestampEndExclusive,
      final String countryOfArrival,
      final String cityOfArrival,
      final TripClass tripClass
  ) {
    return mongoTemplate.count(createQuery(
        countryOfDeparture, cityOfDeparture, departureTimestamp, departureTimestampEndExclusive,
        countryOfArrival, cityOfArrival, tripClass), Trip
    )
  }

  private static Query createQuery(
      final String countryOfDeparture,
      final String cityOfDeparture,
      final Instant departureTimestamp,
      final Instant departureTimestampEndExclusive,
      final String countryOfArrival,
      final String cityOfArrival,
      final TripClass tripClass
  ) {
    final Query query = new Query()
    query.addCriteria(Criteria.where('countryOfDeparture').is(countryOfDeparture))
    query.addCriteria(Criteria.where('cityOfDeparture').is(cityOfDeparture))
    query.addCriteria(Criteria.where('countryOfArrival').is(countryOfArrival))
    query.addCriteria(Criteria.where('cityOfArrival').is(cityOfArrival))

    if (departureTimestamp != null || departureTimestampEndExclusive != null) {
      final Criteria dateCriteria = Criteria.where('departureTimestamp')
      if (departureTimestamp != null) {
        dateCriteria.gte(departureTimestamp)
      }

      if (departureTimestampEndExclusive != null) {
        dateCriteria.lt(departureTimestampEndExclusive)
      }

      query.addCriteria(dateCriteria)
    }

    if (tripClass != null) {
      query.addCriteria(Criteria.where('tripClass').is(tripClass))
    }

    return query
  }
}

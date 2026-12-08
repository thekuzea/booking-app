package com.thekuzea.booking.repository

import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripClass
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository

import java.time.LocalDate

@Repository
interface TripRepository extends MongoRepository<Trip, String> {

  @Query("{'placeOfDeparture' : ?0, 'placeOfArrival' : ?1, 'departureDate' : ?2, 'tripClass': ?3}")
  List<Trip> searchSpecifiedTrip(String placeOfDeparture, String placeOfArrival, LocalDate departureDate, TripClass tripClass)

  boolean existsByPlaceOfDepartureAndPlaceOfArrivalAndDepartureDateAndTripClass(
      String placeOfDeparture, String placeOfArrival, LocalDate departureDate, TripClass tripClass)
}

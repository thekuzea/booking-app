package com.thekuzea.booking.trip.model.entity

import java.time.Instant

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.DocumentReference

import com.thekuzea.booking.trip.model.enums.TripClass
import com.thekuzea.booking.plane.model.exception.PlaneNotAssignedToTripException
import com.thekuzea.booking.plane.model.entity.Plane

@Document(collection = "trips")
class Trip {

  @Id
  String id

  String countryOfDeparture

  String cityOfDeparture

  Instant departureTimestamp

  String countryOfArrival

  String cityOfArrival

  Instant arrivalTimestamp

  TripClass tripClass

  Set<PassengerSeat> passengerSeats

  @DocumentReference
  Plane plane

  void initializePassengerSeats() {
    passengerSeats = new LinkedHashSet<>()

    if (plane == null) {
      throw new PlaneNotAssignedToTripException()
    }

    for (int row = 1; row <= plane.getNumberOfRows(); row++) {
      for (int columnIndex = 0; columnIndex < plane.getNumberOfColumns(); columnIndex++) {
        final char column = ('A'.charAt(0) + columnIndex) as char

        passengerSeats.add(
            PassengerSeat.builder()
                .column(column)
                .row(row)
                .isAvailable(true)
                .build()
        )
      }
    }
  }
}

package com.thekuzea.booking.trip.model.entity

import java.time.Instant

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import org.springframework.data.mongodb.core.mapping.FieldType

import com.thekuzea.booking.trip.model.enums.TripClass
import com.thekuzea.booking.trip.model.exception.TripPlaneNotAssignedException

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

  @Field(value = "plane", targetType = FieldType.OBJECT_ID)
  String planeId

  void initializePassengerSeats(final int numberOfRows, final int numberOfColumns) {
    passengerSeats = new LinkedHashSet<>()

    if (planeId == null) {
      throw new TripPlaneNotAssignedException()
    }

    for (int row = 1; row <= numberOfRows; row++) {
      for (int columnIndex = 0; columnIndex < numberOfColumns; columnIndex++) {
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

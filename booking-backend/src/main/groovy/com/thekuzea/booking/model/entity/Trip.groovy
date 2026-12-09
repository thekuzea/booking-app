package com.thekuzea.booking.model.entity

import java.time.ZonedDateTime

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.DBRef
import org.springframework.data.mongodb.core.mapping.Document

import com.thekuzea.booking.model.enums.TripClass

@Document(collection = "trips")
class Trip {

  @Id
  String id

  String countryOfDeparture

  String cityOfDeparture

  ZonedDateTime departureTimestamp

  String countryOfArrival

  String cityOfArrival

  ZonedDateTime arrivalTimestamp

  TripClass tripClass

  @DBRef
  Map<Integer, Profile> passengers = new HashMap<>()

  @DBRef
  Plane plane
}

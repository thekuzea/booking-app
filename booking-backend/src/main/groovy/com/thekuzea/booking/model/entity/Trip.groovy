package com.thekuzea.booking.model.entity

import groovy.transform.EqualsAndHashCode

import com.thekuzea.booking.model.enums.TripClass
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.mongodb.core.mapping.DBRef
import org.springframework.data.mongodb.core.mapping.Document

import jakarta.validation.constraints.NotNull
import java.time.LocalDate

@EqualsAndHashCode
@Document(collection = "trips")
class Trip {

  @Id
  String id

  @NotNull
  String placeOfDeparture

  @NotNull
  String placeOfArrival

  @NotNull
  LocalDate departureDate

  @Transient
  Boolean isOneway

  @Transient
  LocalDate returningDate

  @NotNull
  TripClass tripClass

  @DBRef
  Map<Integer, Profile> passengers = new HashMap<>()

  @DBRef
  Plane plane
}

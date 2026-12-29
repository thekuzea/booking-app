package com.thekuzea.booking.trip.model.dto

import java.time.ZonedDateTime

import jakarta.validation.constraints.NotNull

import com.thekuzea.booking.trip.model.enums.TripClass

class TripDto {

  @NotNull
  String countryOfDeparture

  @NotNull
  String cityOfDeparture

  @NotNull
  ZonedDateTime departureTimestamp

  ZonedDateTime departureTimestampEndExclusive

  @NotNull
  String countryOfArrival

  @NotNull
  String cityOfArrival

  @NotNull
  ZonedDateTime arrivalTimestamp

  ZonedDateTime arrivalTimestampEndExclusive

  boolean isOneway

  @NotNull
  TripClass tripClass

  String planeId
}

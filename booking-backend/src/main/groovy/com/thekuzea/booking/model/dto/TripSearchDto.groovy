package com.thekuzea.booking.model.dto

import java.time.ZonedDateTime

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

import com.thekuzea.booking.model.enums.TripClass

class TripSearchDto {

  @NotBlank
  String countryOfDeparture

  @NotBlank
  String cityOfDeparture

  ZonedDateTime departureTimestamp

  ZonedDateTime departureTimestampEndExclusive

  @NotBlank
  String countryOfArrival

  @NotBlank
  String cityOfArrival

  ZonedDateTime arrivalTimestamp

  ZonedDateTime arrivalTimestampEndExclusive

  @NotNull
  Boolean isOneway

  TripClass tripClass
}

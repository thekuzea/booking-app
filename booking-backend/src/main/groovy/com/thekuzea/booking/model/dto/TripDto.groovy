package com.thekuzea.booking.model.dto

import java.time.ZonedDateTime

import jakarta.validation.constraints.NotNull

import com.thekuzea.booking.model.enums.TripClass

class TripDto {

  @NotNull
  String countryOfDeparture

  @NotNull
  String cityOfDeparture

  @NotNull
  ZonedDateTime departureTimestamp

  @NotNull
  String countryOfArrival

  @NotNull
  String cityOfArrival

  @NotNull
  ZonedDateTime arrivalTimestamp

  boolean isOneway

  @NotNull
  TripClass tripClass

  Map<Integer, RegistrationProfileResponseDto> passengers

  PlaneResponseDto plane
}

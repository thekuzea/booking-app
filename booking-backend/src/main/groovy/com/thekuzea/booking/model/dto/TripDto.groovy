package com.thekuzea.booking.model.dto

import jakarta.validation.constraints.NotNull

import com.thekuzea.booking.model.enums.TripClass

import java.time.LocalDate

class TripDto {

  @NotNull
  String placeOfDeparture

  @NotNull
  String placeOfArrival

  @NotNull
  LocalDate departureDate

  boolean isOneway

  LocalDate returningDate

  @NotNull
  TripClass tripClass

  Map<Integer, RegistrationProfileResponseDto> passengers

  PlaneResponseDto plane
}

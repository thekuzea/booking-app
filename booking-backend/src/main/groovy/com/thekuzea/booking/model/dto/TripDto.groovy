package com.thekuzea.booking.model.dto

import com.thekuzea.booking.model.enums.TripClass

import java.time.LocalDate

class TripDto {

  String placeOfDeparture

  String placeOfArrival

  LocalDate departureDate

  Boolean isOneway

  LocalDate returningDate

  TripClass tripClass

  Map<Integer, RegistrationProfileResponseDto> passengers

  PlaneResponseDto plane
}

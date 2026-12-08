package com.thekuzea.booking.model.dto

import com.thekuzea.booking.model.enums.TripClass

import java.time.LocalDate

class TripResponseDto {

  String id

  String placeOfDeparture

  String placeOfArrival

  LocalDate departureDate

  TripClass tripClass

  Map<Integer, RegistrationProfileResponseDto> passengers

  PlaneResponseDto plane
}

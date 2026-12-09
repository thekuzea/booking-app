package com.thekuzea.booking.model.dto

import java.time.ZonedDateTime

class TripResponseDto {

  String id

  String countryOfDeparture

  String cityOfDeparture

  ZonedDateTime departureTimestamp

  String countryOfArrival

  String cityOfArrival

  ZonedDateTime arrivalTimestamp

  Map<Integer, RegistrationProfileResponseDto> passengers

  PlaneResponseDto plane
}

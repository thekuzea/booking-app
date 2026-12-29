package com.thekuzea.booking.trip.model.dto

import java.time.ZonedDateTime
import com.thekuzea.booking.plane.model.dto.PlaneResponseDto

class TripResponseDto {

  String id

  String countryOfDeparture

  String cityOfDeparture

  ZonedDateTime departureTimestamp

  String countryOfArrival

  String cityOfArrival

  ZonedDateTime arrivalTimestamp

  Set<PassengerSeatDto> passengers

  PlaneResponseDto plane
}

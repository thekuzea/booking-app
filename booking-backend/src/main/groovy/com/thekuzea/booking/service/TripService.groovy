package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripType

interface TripService {

  List<TripResponseDto> getAll()

  Map<TripType, List<?>> getSpecifiedTrip(Trip trip)

  TripResponseDto save(Trip trip)

  TripResponseDto update(String id, Trip trip)
}

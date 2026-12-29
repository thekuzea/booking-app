package com.thekuzea.booking.trip.service

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.trip.model.dto.TripBookProfileDto
import com.thekuzea.booking.trip.model.dto.TripDto
import com.thekuzea.booking.trip.model.dto.TripResponseDto
import com.thekuzea.booking.trip.model.dto.TripSearchDto

interface TripService {

  void bookForProfile(TripBookProfileDto booking)

  PageableResponseDto<TripResponseDto> getAll(int offset, int size)

  PageableResponseDto<TripResponseDto> getSpecifiedTrip(TripSearchDto trip, int offset, int size)

  boolean hasOverlappingTrip(TripDto trip)

  TripResponseDto save(TripDto trip)

  TripResponseDto update(String id, TripDto trip)
}

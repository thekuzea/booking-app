package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.model.dto.TripBookProfileDto
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.dto.TripSearchDto

interface TripService {

  void bookForProfile(TripBookProfileDto booking)

  PageableResponseDto<TripResponseDto> getAll(int offset, int size)

  PageableResponseDto<TripResponseDto> getSpecifiedTrip(TripSearchDto trip, int offset, int size)

  boolean hasOverlappingTrip(TripDto trip)

  TripResponseDto save(TripDto trip)

  TripResponseDto update(String id, TripDto trip)
}

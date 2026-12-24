package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.model.dto.TripBookProfileDto
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.enums.TripType

interface TripService {

  void bookForProfile(TripBookProfileDto booking)

  PageableResponseDto<TripResponseDto> getAll(int offset, int size)

  Map<TripType, List<TripResponseDto>> getSpecifiedTrip(TripDto trip)

  boolean hasOverlappingTrip(TripDto trip)

  TripResponseDto save(TripDto trip)

  TripResponseDto update(String id, TripDto trip)
}

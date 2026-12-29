package com.thekuzea.booking.trip.model.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

class TripBookProfileDto {

  @NotBlank
  String tripId

  @NotBlank
  String profileId

  @NotBlank
  @Size(min = 1, max = 1)
  String column

  @Positive
  int row
}

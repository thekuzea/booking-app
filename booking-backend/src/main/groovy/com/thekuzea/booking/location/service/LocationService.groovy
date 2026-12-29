package com.thekuzea.booking.location.service

import com.thekuzea.booking.location.model.dto.LocationResponseDto
import com.thekuzea.booking.model.dto.PageableResponseDto

interface LocationService {

  PageableResponseDto<LocationResponseDto> getAll(int offset, int size, String sortField, String sortOrder)
}

package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.LocationResponseDto
import com.thekuzea.booking.model.dto.PageableResponseDto

interface LocationService {

  PageableResponseDto<LocationResponseDto> getAll(int offset, int size, String sortField, String sortOrder)
}

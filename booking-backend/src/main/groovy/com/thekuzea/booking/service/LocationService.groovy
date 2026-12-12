package com.thekuzea.booking.service

import org.springframework.data.domain.Page

import com.thekuzea.booking.model.dto.LocationResponseDto

interface LocationService {

  Page<LocationResponseDto> getAll(int offset, int size)
}

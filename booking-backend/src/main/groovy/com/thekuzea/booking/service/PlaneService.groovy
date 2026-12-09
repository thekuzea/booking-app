package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import org.springframework.data.domain.Page

interface PlaneService {

  Page<PlaneResponseDto> getAll(int offset, int size)

  PlaneResponseDto save(PlaneDto planeDto)
}

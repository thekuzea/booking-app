package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto

interface PlaneService {

  List<PlaneResponseDto> getAll()

  PlaneResponseDto save(PlaneDto planeDto)
}

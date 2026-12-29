package com.thekuzea.booking.plane.service

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.plane.model.dto.PlaneDto
import com.thekuzea.booking.plane.model.dto.PlaneResponseDto

interface PlaneService {

  PageableResponseDto<PlaneResponseDto> getAll(int offset, int size)

  PlaneResponseDto save(PlaneDto planeDto)
}

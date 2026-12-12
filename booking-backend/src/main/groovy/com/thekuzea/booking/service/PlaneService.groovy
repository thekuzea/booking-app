package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto

interface PlaneService {

  PageableResponseDto<PlaneResponseDto> getAll(int offset, int size)

  PlaneResponseDto save(PlaneDto planeDto)
}

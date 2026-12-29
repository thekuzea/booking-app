package com.thekuzea.booking.plane.model.mapper

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.plane.model.dto.PlaneDto
import com.thekuzea.booking.plane.model.dto.PlaneResponseDto
import com.thekuzea.booking.plane.model.entity.Plane

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class PlaneMapper {

  private final ModelMapper mapper

  Plane toPlaneEntity(final PlaneDto dto) {
    final Plane entity = new Plane()
    mapper.map(dto, entity)
    return entity
  }

  PlaneResponseDto toPlaneResponseDto(final Plane entity) {
    final PlaneResponseDto dto = new PlaneResponseDto()
    mapper.map(entity, dto)
    return dto
  }
}

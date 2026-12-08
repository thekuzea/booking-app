package com.thekuzea.booking.model.mapper

import groovy.transform.CompileStatic
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import com.thekuzea.booking.model.entity.Plane

@Component
@CompileStatic
class PlaneMapper {

  private final ModelMapper mapper = new ModelMapper()

  Plane toPlaneEntity(PlaneDto dto) {
    Plane entity = new Plane()
    mapper.map(dto, entity)
    return entity
  }

  Plane toPlaneEntity(PlaneResponseDto dto) {
    Plane entity = new Plane()
    mapper.map(dto, entity)
    return entity
  }

  PlaneResponseDto toPlaneResponseDto(Plane entity) {
    PlaneResponseDto dto = new PlaneResponseDto()
    mapper.map(entity, dto)
    return dto
  }
}

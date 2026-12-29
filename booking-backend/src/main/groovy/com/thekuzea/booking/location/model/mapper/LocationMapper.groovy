package com.thekuzea.booking.location.model.mapper

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.location.model.dto.LocationResponseDto
import com.thekuzea.booking.location.model.entity.Location

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class LocationMapper {

  private final ModelMapper mapper

  LocationResponseDto toLocationResponseDto(Location entity) {
    LocationResponseDto dto = new LocationResponseDto()
    mapper.map(entity, dto)
    return dto
  }
}

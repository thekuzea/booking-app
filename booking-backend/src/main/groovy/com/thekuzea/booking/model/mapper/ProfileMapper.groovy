package com.thekuzea.booking.model.mapper

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.model.dto.RegistrationProfileDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.model.entity.Profile

@Component
class ProfileMapper {

  private final ModelMapper mapper = new ModelMapper()

  Profile toProfileEntity(RegistrationProfileDto dto) {
    Profile entity = new Profile()
    mapper.map(dto, entity)
    return entity
  }

  Profile toProfileEntity(RegistrationProfileResponseDto dto) {
    Profile entity = new Profile()
    mapper.map(dto, entity)
    return entity
  }

  RegistrationProfileResponseDto toRegistrationProfileResponse(Profile entity) {
    RegistrationProfileResponseDto dto = new RegistrationProfileResponseDto()
    mapper.map(entity, dto)
    return dto
  }
}

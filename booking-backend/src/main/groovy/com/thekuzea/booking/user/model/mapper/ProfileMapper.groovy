package com.thekuzea.booking.user.model.mapper

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.user.model.constant.DefaultProfileConstants
import com.thekuzea.booking.user.model.dto.ProfileSummaryDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.user.model.entity.Profile

@Component
@CompileStatic
@TupleConstructor(includeFields = true, defaults = false)
class ProfileMapper {

  private final ModelMapper mapper

  Profile toProfileEntity(final RegistrationProfileDto dto) {
    final Profile entity = new Profile()
    mapper.map(dto, entity)
    return entity
  }

  RegistrationProfileResponseDto toRegistrationProfileResponse(final Profile entity) {
    final RegistrationProfileResponseDto dto = new RegistrationProfileResponseDto()
    mapper.map(entity, dto)
    return dto
  }

  ProfileSummaryDto toProfileSummary(final Profile profile) {
    final ProfileSummaryDto dto = new ProfileSummaryDto()
    mapper.map(profile, dto)
    dto.setRole(profile.getRole() ?: DefaultProfileConstants.DEFAULT_PROFILE_ROLE)

    return dto
  }
}

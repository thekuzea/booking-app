package com.thekuzea.booking.service.impl

import groovy.transform.TupleConstructor
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.model.constant.DefaultProfileConstants
import com.thekuzea.booking.model.dto.RegistrationProfileDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.model.entity.Profile
import com.thekuzea.booking.model.exception.PasswordMismatchException
import com.thekuzea.booking.model.exception.ProfileAlreadyExistsException
import com.thekuzea.booking.model.mapper.ProfileMapper
import com.thekuzea.booking.repository.ProfileRepository
import com.thekuzea.booking.service.ProfileService

@Service
@Transactional(readOnly = true)
@TupleConstructor(includeFields = true, defaults = false)
class ProfileServiceImpl implements ProfileService {

  private final ProfileRepository profileRepository

  private final ProfileMapper profileMapper

  private final BCryptPasswordEncoder bCryptPasswordEncoder

  @Override
  @Transactional
  RegistrationProfileResponseDto register(final RegistrationProfileDto registrationProfileDto) {
    final Optional<Profile> foundProfile = profileRepository.findById(registrationProfileDto.getUsername())
    if (foundProfile.isPresent()) {
      throw new ProfileAlreadyExistsException(registrationProfileDto.getUsername())
    }

    if (registrationProfileDto.getPassword() != registrationProfileDto.getConfirmPassword()) {
      throw new PasswordMismatchException()
    }

    final Profile profile = profileMapper.toProfileEntity(registrationProfileDto)
    profile.setPassword(bCryptPasswordEncoder.encode(registrationProfileDto.getPassword()))
    profile.setRole(DefaultProfileConstants.DEFAULT_PROFILE_ROLE)

    final Profile savedProfile = profileRepository.save(profile)
    return profileMapper.toRegistrationProfileResponse(savedProfile)
  }
}

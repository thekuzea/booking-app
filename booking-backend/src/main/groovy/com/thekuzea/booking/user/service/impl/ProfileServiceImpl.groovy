package com.thekuzea.booking.user.service.impl

import groovy.transform.TupleConstructor
import org.springframework.data.domain.PageRequest
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.user.model.constant.DefaultProfileConstants
import com.thekuzea.booking.user.model.dto.ProfileSummaryDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.user.model.entity.Profile
import com.thekuzea.booking.user.model.exception.PasswordMismatchException
import com.thekuzea.booking.user.model.exception.ProfileAlreadyExistsException
import com.thekuzea.booking.user.model.exception.ProfileNotFoundException
import com.thekuzea.booking.user.model.mapper.ProfileMapper

import com.thekuzea.booking.user.repository.ProfileRepository
import com.thekuzea.booking.user.service.ProfileService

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

  @Override
  List<ProfileSummaryDto> search(final String query) {
    final String normalizedQuery = query?.trim()
    if (!normalizedQuery) {
      return []
    }

    return profileRepository
        .findByUsernameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            normalizedQuery, normalizedQuery, normalizedQuery, PageRequest.of(0, 20))
        .collect { Profile profile -> profileMapper.toProfileSummary(profile) }
  }

  @Override
  @Transactional
  ProfileSummaryDto promoteToAdmin(final String username) {
    final String requesterUsername = SecurityContextHolder.getContext().getAuthentication().getName()
    if (username == requesterUsername) {
      throw new AccessDeniedException("You cannot assign the admin role to yourself.")
    }

    final Profile profile = profileRepository.findById(username)
        .orElseThrow { new ProfileNotFoundException(username) }

    profile.setRole(DefaultProfileConstants.ADMIN_PROFILE_ROLE)
    return profileMapper.toProfileSummary(profileRepository.save(profile))
  }

  @Override
  @Transactional
  ProfileSummaryDto removeAdminRights(final String username) {
    final Profile profile = profileRepository.findById(username)
        .orElseThrow { new ProfileNotFoundException(username) }

    profile.setRole(DefaultProfileConstants.DEFAULT_PROFILE_ROLE)
    return profileMapper.toProfileSummary(profileRepository.save(profile))
  }
}

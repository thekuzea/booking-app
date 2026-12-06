package com.thekuzea.booking.service.impl

import groovy.transform.TupleConstructor
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service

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
@TupleConstructor(includeFields = true, defaults = false)
class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository

    private final ProfileMapper profileMapper

    private final BCryptPasswordEncoder bCryptPasswordEncoder

    @Override
    Profile getByUsername(String username) {
        return profileRepository.findById(username).get()
    }

    @Override
    List<Profile> getAll() {
        return profileRepository.findAll()
    }

    @Override
    RegistrationProfileResponseDto register(RegistrationProfileDto registrationProfileDto) {
        Optional<Profile> foundProfile = profileRepository.findById(registrationProfileDto.getUsername())
        if (foundProfile.isPresent()) {
            throw new ProfileAlreadyExistsException(registrationProfileDto.getUsername())
        }

        if (registrationProfileDto.getPassword() != registrationProfileDto.getConfirmPassword()) {
            throw new PasswordMismatchException()
        }

        Profile profile = profileMapper.toProfileEntity(registrationProfileDto)
        profile.setPassword(bCryptPasswordEncoder.encode(registrationProfileDto.getPassword()))
        profile.setRole(DefaultProfileConstants.DEFAULT_PROFILE_ROLE)

        Profile savedProfile = profileRepository.save(profile)
        return profileMapper.toRegistrationProfileResponse(savedProfile)
    }

    @Override
    Profile update(String username, Profile profile) {
        Profile currentProfile

        try {
            currentProfile = profileRepository.findById(username).get()
        } catch (NoSuchElementException ignored) {
            return null
        }

        if(currentProfile != null) {
            if(profile.firstName != null) {
                currentProfile.firstName = profile.firstName
            }
            if (profile.lastName != null) {
                currentProfile.lastName = profile.lastName
            }
            if (profile.password != null) {
                currentProfile.password = bCryptPasswordEncoder.encode(profile.password)
            }
            if (profile.phoneNumber != null) {
                currentProfile.phoneNumber = profile.phoneNumber
            }

            profileRepository.save(currentProfile)
            return currentProfile
        }

        return null
    }

    @Override
    Profile delete(String username) {
        Optional<Profile> profile = profileRepository.findById(username)

        if (profile.isPresent()) {
            profileRepository.delete(profile.get())

            return profile.get()
        }

        return null
    }
}

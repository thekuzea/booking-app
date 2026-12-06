package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.RegistrationProfileDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.model.entity.Profile

interface ProfileService {

    Profile getByUsername(String username)

    List<Profile> getAll()

    RegistrationProfileResponseDto register(RegistrationProfileDto profile)

    Profile update(String username, Profile profile)

    Profile delete (String username)

}

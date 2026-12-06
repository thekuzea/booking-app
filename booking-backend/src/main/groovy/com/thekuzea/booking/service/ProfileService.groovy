package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.RegistrationProfileDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto

interface ProfileService {

  RegistrationProfileResponseDto register(RegistrationProfileDto profile)
}

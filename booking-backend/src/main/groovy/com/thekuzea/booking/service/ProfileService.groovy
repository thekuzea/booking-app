package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.RegistrationProfileDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.model.dto.ProfileSummaryDto

interface ProfileService {

  RegistrationProfileResponseDto register(RegistrationProfileDto profile)

  List<ProfileSummaryDto> search(String query)

  ProfileSummaryDto promoteToAdmin(String username)

  ProfileSummaryDto removeAdminRights(String username)
}

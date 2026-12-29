package com.thekuzea.booking.user.service

import com.thekuzea.booking.user.model.dto.RegistrationProfileDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.user.model.dto.ProfileSummaryDto

interface ProfileService {

  RegistrationProfileResponseDto register(RegistrationProfileDto profile)

  List<ProfileSummaryDto> search(String query)

  ProfileSummaryDto promoteToAdmin(String username)

  ProfileSummaryDto removeAdminRights(String username)
}

package com.thekuzea.booking.user.service

import com.thekuzea.booking.user.model.dto.LoginUserDto

interface AuthenticationService {

  String generateToken(LoginUserDto loginUserDto)
}

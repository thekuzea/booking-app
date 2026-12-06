package com.thekuzea.booking.service

import com.thekuzea.booking.model.dto.LoginUserDto

interface AuthenticationService {

    String generateToken(LoginUserDto loginUserDto)
}
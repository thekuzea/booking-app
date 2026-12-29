package com.thekuzea.booking.user.service.impl

import groovy.transform.TupleConstructor
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.config.jwt.JwtTokenUtil
import com.thekuzea.booking.user.model.dto.LoginUserDto
import com.thekuzea.booking.user.model.exception.ProfileNotFoundException
import com.thekuzea.booking.user.repository.ProfileRepository
import com.thekuzea.booking.user.service.AuthenticationService

@Service
@Transactional(readOnly = true)
@TupleConstructor(includeFields = true, defaults = false)
class AuthenticationServiceImpl implements AuthenticationService {

  private final ProfileRepository profileRepository

  private final AuthenticationManager authenticationManager

  private final JwtTokenUtil jwtTokenUtil

  @Override
  String generateToken(final LoginUserDto loginUserDto) {
    if (profileRepository.findById(loginUserDto.getUsername()).isEmpty()) {
      throw new ProfileNotFoundException(loginUserDto.getUsername())
    }

    final UsernamePasswordAuthenticationToken authenticationToken =
        new UsernamePasswordAuthenticationToken(loginUserDto.getUsername(), loginUserDto.getPassword())

    final Authentication authentication = authenticationManager.authenticate(authenticationToken)
    SecurityContextHolder.getContext().setAuthentication(authentication)

    final String role = authentication.getAuthorities().iterator().next().getAuthority()
    return jwtTokenUtil.generateToken(loginUserDto, role)
  }
}

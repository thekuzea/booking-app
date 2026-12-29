package com.thekuzea.booking.user.service.impl

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder

import com.thekuzea.booking.config.jwt.JwtTokenUtil
import com.thekuzea.booking.user.model.dto.LoginUserDto
import com.thekuzea.booking.user.model.entity.Profile
import com.thekuzea.booking.user.model.exception.ProfileNotFoundException
import com.thekuzea.booking.user.repository.ProfileRepository

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.never
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

@ExtendWith(MockitoExtension)
class AuthenticationServiceImplTest {

  @Mock
  private ProfileRepository profileRepository

  @Mock
  private AuthenticationManager authenticationManager

  @Mock
  private JwtTokenUtil jwtTokenUtil

  @InjectMocks
  private AuthenticationServiceImpl authenticationService

  @AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext()
  }

  @Test
  @DisplayName("""
    GIVEN: An existing profile and valid credentials
    WHEN: Generating a token
    THEN: Authenticate and set the security context
    AND: Return the token
    """)
  void generateTokenAuthenticatesUserSetsSecurityContextAndReturnsToken() {
    final LoginUserDto request = new LoginUserDto(username: "user-1", password: "secret")
    final Authentication authentication = new UsernamePasswordAuthenticationToken(
        "user-1", "secret", [new SimpleGrantedAuthority("ROLE_USER")])
    when(profileRepository.findById("user-1")).thenReturn(Optional.of(new Profile()))
    when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken))).thenReturn(authentication)
    when(jwtTokenUtil.generateToken(request, "ROLE_USER")).thenReturn("jwt-token")

    final String result = authenticationService.generateToken(request)

    assertEquals("jwt-token", result)
    assertSame(authentication, SecurityContextHolder.getContext().getAuthentication())
    verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken))
    verify(jwtTokenUtil).generateToken(request, "ROLE_USER")
  }

  @Test
  @DisplayName("""
    GIVEN: A profile that does not exist
    WHEN: Generating a token
    THEN: Throw a profile-not-found exception
    AND: Do not authenticate
    """)
  void generateTokenRejectsUnknownProfileBeforeAuthentication() {
    final LoginUserDto request = new LoginUserDto(username: "missing-user", password: "secret")
    when(profileRepository.findById("missing-user")).thenReturn(Optional.empty())

    assertThrows(ProfileNotFoundException, { authenticationService.generateToken(request) })

    verify(authenticationManager, never()).authenticate(any(UsernamePasswordAuthenticationToken))
    verify(jwtTokenUtil, never()).generateToken(request, "ROLE_USER")
  }
}

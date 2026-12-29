package com.thekuzea.booking.user.service.impl

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.data.domain.PageRequest

import com.thekuzea.booking.user.model.constant.DefaultProfileConstants
import com.thekuzea.booking.user.model.dto.RegistrationProfileDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.user.model.dto.ProfileSummaryDto
import com.thekuzea.booking.user.model.entity.Profile
import com.thekuzea.booking.user.model.exception.PasswordMismatchException
import com.thekuzea.booking.user.model.exception.ProfileAlreadyExistsException
import com.thekuzea.booking.user.model.mapper.ProfileMapper

import com.thekuzea.booking.user.repository.ProfileRepository

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.never
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

@ExtendWith(MockitoExtension)
class ProfileServiceImplTest {

  @Mock
  private ProfileRepository profileRepository

  @Mock
  private ProfileMapper profileMapper

  @Mock
  private BCryptPasswordEncoder bCryptPasswordEncoder

  @InjectMocks
  private ProfileServiceImpl profileService

  @AfterEach
  void clearAuthentication() {
    SecurityContextHolder.clearContext()
  }

  @Test
  @DisplayName("""
    GIVEN: A new profile with matching passwords
    WHEN: Registering
    THEN: Hash the password and assign the default role
    AND: Return the response
    """)
  void registerHashesPasswordAssignsDefaultRoleAndReturnsResponse() {
    final RegistrationProfileDto request = registrationRequest()
    final Profile profile = new Profile(username: "user-1", password: "plain")
    final Profile savedProfile = new Profile(username: "user-1", password: "encoded")
    final RegistrationProfileResponseDto response = new RegistrationProfileResponseDto(username: "user-1")
    when(profileRepository.findById("user-1")).thenReturn(Optional.empty())
    when(profileMapper.toProfileEntity(request)).thenReturn(profile)
    when(bCryptPasswordEncoder.encode("plain")).thenReturn("encoded")
    when(profileRepository.save(profile)).thenReturn(savedProfile)
    when(profileMapper.toRegistrationProfileResponse(savedProfile)).thenReturn(response)

    final RegistrationProfileResponseDto result = profileService.register(request)

    assertSame(response, result)
    assertEquals("encoded", profile.getPassword())
    assertEquals(DefaultProfileConstants.DEFAULT_PROFILE_ROLE, profile.getRole())
    verify(profileRepository).save(profile)
  }

  @Test
  @DisplayName("""
    GIVEN: A username that already exists
    WHEN: Registering
    THEN: Throw a profile-already-exists exception
    AND: Do not save the profile
    """)
  void registerRejectsExistingUsername() {
    final RegistrationProfileDto request = registrationRequest()
    when(profileRepository.findById("user-1")).thenReturn(Optional.of(new Profile(username: "user-1")))

    assertThrows(ProfileAlreadyExistsException, { profileService.register(request) })

    verify(profileMapper, never()).toProfileEntity(any(RegistrationProfileDto))
    verify(profileRepository, never()).save(any(Profile))
  }

  @Test
  @DisplayName("""
    GIVEN: Non-matching registration passwords
    WHEN: Registering
    THEN: Throw a password-mismatch exception
    AND: Do not save the profile
    """)
  void registerRejectsMismatchedPasswords() {
    final RegistrationProfileDto request = registrationRequest("different")
    when(profileRepository.findById("user-1")).thenReturn(Optional.empty())

    assertThrows(PasswordMismatchException, { profileService.register(request) })

    verify(profileMapper, never()).toProfileEntity(any(RegistrationProfileDto))
    verify(profileRepository, never()).save(any(Profile))
  }

  @Test
  void searchReturnsOnlyProfileSummariesForTheQuery() {
    final Profile profile = new Profile(username: "traveler", firstName: "Ada", lastName: "Lovelace", role: "ROLE_USER")
    final ProfileSummaryDto summary = new ProfileSummaryDto(username: "traveler", role: "ROLE_USER")
    when(profileRepository
        .findByUsernameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            "ada", "ada", "ada", PageRequest.of(0, 20))).thenReturn([profile])
    when(profileMapper.toProfileSummary(profile)).thenReturn(summary)

    final List<ProfileSummaryDto> results = profileService.search(" ada ")

    assertEquals(1, results.size())
    assertEquals("traveler", results.get(0).getUsername())
    assertEquals("ROLE_USER", results.get(0).getRole())
  }

  @Test
  void searchReturnsEmptyForBlankQuery() {
    assertTrue(profileService.search("  ").isEmpty())
    verify(profileRepository, never())
        .findByUsernameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            any(String), any(String), any(String), any(PageRequest))
  }

  @Test
  void promoteToAdminUpdatesRoleAndRejectsSelfPromotion() {
    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
        "admin", "unused", [new SimpleGrantedAuthority("ROLE_ADMIN")]))
    final Profile user = new Profile(username: "traveler", role: "ROLE_USER")
    final ProfileSummaryDto summary = new ProfileSummaryDto(username: "traveler", role: "ROLE_ADMIN")
    when(profileRepository.findById("traveler")).thenReturn(Optional.of(user))
    when(profileRepository.save(user)).thenReturn(user)
    when(profileMapper.toProfileSummary(user)).thenReturn(summary)

    final ProfileSummaryDto result = profileService.promoteToAdmin("traveler")

    assertEquals("ROLE_ADMIN", result.getRole())
    verify(profileRepository).save(user)
    assertThrows(AccessDeniedException, { profileService.promoteToAdmin("admin") })
    verify(profileRepository, never()).findById("admin")
  }

  @Test
  void removeAdminRightsRestoresDefaultRole() {
    final Profile profile = new Profile(username: "traveler", role: "ROLE_ADMIN")
    final ProfileSummaryDto summary = new ProfileSummaryDto(username: "traveler", role: "ROLE_USER")
    when(profileRepository.findById("traveler")).thenReturn(Optional.of(profile))
    when(profileRepository.save(profile)).thenReturn(profile)
    when(profileMapper.toProfileSummary(profile)).thenReturn(summary)

    final ProfileSummaryDto result = profileService.removeAdminRights("traveler")

    assertEquals(DefaultProfileConstants.DEFAULT_PROFILE_ROLE, result.getRole())
    verify(profileRepository).save(profile)
  }

  private static RegistrationProfileDto registrationRequest(final String confirmation = "plain") {
    return new RegistrationProfileDto(
        username: "user-1", firstName: "Ada", lastName: "Lovelace", email: "ada@example.com",
        password: "plain", confirmPassword: confirmation, phoneNumber: "+12345678901")
  }
}

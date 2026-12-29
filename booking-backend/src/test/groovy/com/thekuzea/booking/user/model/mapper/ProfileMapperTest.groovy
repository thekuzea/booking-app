package com.thekuzea.booking.user.model.mapper

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Test
import org.modelmapper.ModelMapper
import org.mockito.InjectMocks
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension

import com.thekuzea.booking.user.model.constant.DefaultProfileConstants
import com.thekuzea.booking.user.model.dto.ProfileSummaryDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.user.model.entity.Profile

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.Mockito.doAnswer
import static org.mockito.Mockito.verify

@CompileStatic
@ExtendWith(MockitoExtension)
class ProfileMapperTest {

  @Spy
  private ModelMapper modelMapper = new ModelMapper()

  @InjectMocks
  private ProfileMapper profileMapper

  @Test
  @DisplayName("""
    GIVEN: A registration profile DTO
    WHEN: Mapping it to an entity
    THEN: Preserve the registration fields
    AND: Map the password
    """)
  void toProfileEntityMapsRegistrationFields() {
    final RegistrationProfileDto dto = new RegistrationProfileDto(
        username: "user-1", firstName: "Ada", lastName: "Lovelace", email: "ada@example.com",
        password: "secret", confirmPassword: "secret", phoneNumber: "+12345678901")

    final Profile result = profileMapper.toProfileEntity(dto)

    assertEquals("user-1", result.getUsername())
    assertEquals("Ada", result.getFirstName())
    assertEquals("Lovelace", result.getLastName())
    assertEquals("ada@example.com", result.getEmail())
    assertEquals("secret", result.getPassword())
    assertEquals("+12345678901", result.getPhoneNumber())
  }

  @Test
  @DisplayName("""
    GIVEN: A profile entity
    WHEN: Mapping it to a registration response
    THEN: Preserve public profile fields
    AND: Include the role
    """)
  void toRegistrationProfileResponseMapsPublicProfileFields() {
    final Profile entity = new Profile(
        username: "user-1", firstName: "Ada", lastName: "Lovelace", email: "ada@example.com",
        password: "secret", phoneNumber: "+12345678901", role: "ROLE_USER")

    final RegistrationProfileResponseDto result = profileMapper.toRegistrationProfileResponse(entity)

    assertEquals("user-1", result.getUsername())
    assertEquals("Ada", result.getFirstName())
    assertEquals("Lovelace", result.getLastName())
    assertEquals("ada@example.com", result.getEmail())
    assertEquals("+12345678901", result.getPhoneNumber())
    assertEquals("ROLE_USER", result.getRole())
  }

  @Test
  @DisplayName("""
    GIVEN: A profile with a role
    WHEN: Mapping it to a summary
    THEN: Preserve its public profile fields
    AND: Preserve its role
    """)
  void toProfileSummaryMapsProfileFields() {
    final Profile profile = new Profile(
        username: "traveler", firstName: "Ada", lastName: "Lovelace", role: "ROLE_ADMIN")
    mapProfileFields()

    final result = profileMapper.toProfileSummary(profile)

    assertEquals("traveler", result.getUsername())
    assertEquals("Ada", result.getFirstName())
    assertEquals("Lovelace", result.getLastName())
    assertEquals("ROLE_ADMIN", result.getRole())
    verify(modelMapper).map(eq(profile), any(ProfileSummaryDto))
  }

  @Test
  @DisplayName("""
    GIVEN: A profile without a role
    WHEN: Mapping it to a summary
    THEN: Use the default profile role
    """)
  void toProfileSummaryUsesDefaultRoleWhenRoleIsMissing() {
    final Profile profile = new Profile(username: "traveler", role: null)
    mapProfileFields()

    final result = profileMapper.toProfileSummary(profile)

    assertEquals(DefaultProfileConstants.DEFAULT_PROFILE_ROLE, result.getRole())
    verify(modelMapper).map(eq(profile), any(ProfileSummaryDto))
  }

  private void mapProfileFields() {
    doAnswer({ invocation ->
      final Profile profile = invocation.getArgument(0)
      final ProfileSummaryDto summary = invocation.getArgument(1)
      summary.setUsername(profile.getUsername())
      summary.setFirstName(profile.getFirstName())
      summary.setLastName(profile.getLastName())
      return null
    }).when(modelMapper).map(any(Profile), any(ProfileSummaryDto))
  }
}

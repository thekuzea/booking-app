package com.thekuzea.booking.model.mapper

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Test
import org.modelmapper.ModelMapper
import org.mockito.InjectMocks
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension

import com.thekuzea.booking.model.dto.RegistrationProfileDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.model.entity.Profile

import static org.junit.jupiter.api.Assertions.assertEquals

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
}

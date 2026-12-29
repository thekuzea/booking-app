package com.thekuzea.booking.user.service.impl

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UsernameNotFoundException

import com.thekuzea.booking.user.model.constant.DefaultProfileConstants
import com.thekuzea.booking.user.model.entity.Profile
import com.thekuzea.booking.user.repository.ProfileRepository

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.mockito.Mockito.when

@ExtendWith(MockitoExtension)
class UserDetailsServiceImplTest {

  @Mock
  private ProfileRepository profileRepository

  @InjectMocks
  private UserDetailsServiceImpl userDetailsService

  @Test
  @DisplayName("""
    GIVEN: An existing profile
    WHEN: Loading user details by username
    THEN: Return the profile credentials
    AND: Include the default role
    """)
  void loadUserByUsernameReturnsUserDetailsFromProfile() {
    when(profileRepository.findById("user-1")).thenReturn(Optional.of(
        new Profile(username: "user-1", password: "encoded-password")))

    final UserDetails result = userDetailsService.loadUserByUsername("user-1")

    assertEquals("user-1", result.getUsername())
    assertEquals("encoded-password", result.getPassword())
    assertEquals([DefaultProfileConstants.DEFAULT_PROFILE_ROLE],
        result.getAuthorities().collect { it.getAuthority() })
  }

  @Test
  @DisplayName("""
    GIVEN: A username with no matching profile
    WHEN: Loading user details
    THEN: Throw a username-not-found exception
    AND: Reject the unknown username
    """)
  void loadUserByUsernameThrowsWhenProfileDoesNotExist() {
    when(profileRepository.findById("missing-user")).thenReturn(Optional.empty())

    assertThrows(UsernameNotFoundException, {
      userDetailsService.loadUserByUsername("missing-user")
    })
  }

  @Test
  void loadUserByUsernameUsesPersistedAdminRole() {
    when(profileRepository.findById("admin")).thenReturn(Optional.of(
        new Profile(username: "admin", password: "encoded-password", role: "ROLE_ADMIN")))

    final UserDetails result = userDetailsService.loadUserByUsername("admin")

    assertEquals(["ROLE_ADMIN"], result.getAuthorities().collect { it.getAuthority() })
  }
}

package com.thekuzea.booking.user.controller

import groovy.transform.TupleConstructor
import io.github.resilience4j.ratelimiter.annotation.RateLimiter
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.user.model.dto.RegistrationProfileDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.user.model.dto.ProfileSummaryDto
import com.thekuzea.booking.user.service.ProfileService

@RestController
@RequestMapping("/profiles")
@RateLimiter(name = "profile-ratelimiter")
@TupleConstructor(includeFields = true, defaults = false)
class ProfileController {

  private final ProfileService profileService

  @PostMapping("/registration")
  ResponseEntity<RegistrationProfileResponseDto> addProfile(@RequestBody @Validated final RegistrationProfileDto registrationProfileDto) {
    RegistrationProfileResponseDto registeredProfile = profileService.register(registrationProfileDto)
    return ResponseEntity.status(HttpStatus.CREATED).body(registeredProfile)
  }

  @GetMapping("/search")
  @PreAuthorize("hasRole('ADMIN')")
  ResponseEntity<List<ProfileSummaryDto>> searchProfiles(@RequestParam("query") final String query) {
    return ResponseEntity.ok(profileService.search(query))
  }

  @PutMapping("/{username}/admin")
  @PreAuthorize("hasRole('ADMIN')")
  ResponseEntity<ProfileSummaryDto> promoteToAdmin(@PathVariable("username") final String username) {
    return ResponseEntity.ok(profileService.promoteToAdmin(username))
  }

  @DeleteMapping("/{username}/admin")
  @PreAuthorize("hasRole('ADMIN')")
  ResponseEntity<ProfileSummaryDto> removeAdminRights(@PathVariable("username") final String username) {
    return ResponseEntity.ok(profileService.removeAdminRights(username))
  }
}

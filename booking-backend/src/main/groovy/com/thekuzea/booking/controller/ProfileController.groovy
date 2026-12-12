package com.thekuzea.booking.controller

import groovy.transform.TupleConstructor
import io.github.resilience4j.ratelimiter.annotation.RateLimiter
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.model.dto.RegistrationProfileDto
import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.service.ProfileService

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
}

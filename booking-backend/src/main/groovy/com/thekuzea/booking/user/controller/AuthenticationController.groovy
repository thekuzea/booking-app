package com.thekuzea.booking.user.controller

import groovy.transform.TupleConstructor
import io.github.resilience4j.ratelimiter.annotation.RateLimiter
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.user.model.dto.AuthTokenDto
import com.thekuzea.booking.user.model.dto.LoginUserDto
import com.thekuzea.booking.user.service.AuthenticationService

@RestController
@RequestMapping("/tokens")
@RateLimiter(name = "authentication-ratelimiter")
@TupleConstructor(includeFields = true, defaults = false)
class AuthenticationController {

  private final AuthenticationService authenticationService

  @PostMapping(value = "/generate-token")
  ResponseEntity<AuthTokenDto> generateToken(@RequestBody final LoginUserDto loginUserDto) {
    String token = authenticationService.generateToken(loginUserDto)
    return ResponseEntity.ok(new AuthTokenDto(token))
  }
}

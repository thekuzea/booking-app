package com.thekuzea.booking.location.controller

import groovy.transform.TupleConstructor
import io.github.resilience4j.ratelimiter.annotation.RateLimiter
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.location.model.dto.LocationResponseDto
import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.location.service.LocationService

@RestController
@RequestMapping("/locations")
@RateLimiter(name = "default-ratelimiter")
@TupleConstructor(includeFields = true, defaults = false)
class LocationController {

  private final LocationService locationService

  @GetMapping
  ResponseEntity<PageableResponseDto<LocationResponseDto>> getAll(
      @RequestParam(name = "offset", required = false, defaultValue = "0") final int offset,
      @RequestParam(name = "size", required = false, defaultValue = "25") final int size,
      @RequestParam(name = "sortField", required = false, defaultValue = "city") final String sortField,
      @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") final String sortOrder
  ) {
    final PageableResponseDto<LocationResponseDto> page =
        locationService.getAll(offset, size, sortField, sortOrder)
    return ResponseEntity.status(HttpStatus.OK).body(page)
  }
}

package com.thekuzea.booking.plane.controller

import groovy.transform.TupleConstructor
import io.github.resilience4j.ratelimiter.annotation.RateLimiter
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.plane.model.dto.PlaneDto
import com.thekuzea.booking.plane.model.dto.PlaneResponseDto
import com.thekuzea.booking.plane.service.PlaneService

@RestController
@RequestMapping("/planes")
@RateLimiter(name = "default-ratelimiter")
@TupleConstructor(includeFields = true, defaults = false)
class PlaneController {

  private final PlaneService planeService

  @GetMapping
  ResponseEntity<PageableResponseDto<PlaneResponseDto>> getAll(
      @RequestParam(name = "offset", required = false, defaultValue = "0") final int offset,
      @RequestParam(name = "size", required = false, defaultValue = "25") final int size
  ) {
    final PageableResponseDto<PlaneResponseDto> page = planeService.getAll(offset, size)
    return ResponseEntity.status(HttpStatus.OK).body(page)
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  ResponseEntity<PlaneResponseDto> addPlane(@RequestBody final PlaneDto planeDto) {
    final PlaneResponseDto savedPlane = planeService.save(planeDto)
    return ResponseEntity.status(HttpStatus.CREATED).body(savedPlane)
  }
}

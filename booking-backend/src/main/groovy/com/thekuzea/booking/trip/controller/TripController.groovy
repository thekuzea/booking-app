package com.thekuzea.booking.trip.controller

import groovy.transform.TupleConstructor
import io.github.resilience4j.ratelimiter.annotation.RateLimiter
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.trip.model.dto.TripBookProfileDto
import com.thekuzea.booking.trip.model.dto.TripDto
import com.thekuzea.booking.trip.model.dto.TripResponseDto
import com.thekuzea.booking.trip.model.dto.TripSearchDto
import com.thekuzea.booking.trip.service.TripService

@RestController
@RequestMapping("/trips")
@RateLimiter(name = "default-ratelimiter")
@TupleConstructor(includeFields = true, defaults = false)
class TripController {

  private final TripService tripService

  @GetMapping
  ResponseEntity<PageableResponseDto<TripResponseDto>> getAll(
      @RequestParam(name = "offset", required = false, defaultValue = "0") final int offset,
      @RequestParam(name = "size", required = false, defaultValue = "25") final int size
  ) {
    final PageableResponseDto<TripResponseDto> page = tripService.getAll(offset, size)
    return ResponseEntity.status(HttpStatus.OK).body(page)
  }

  @PostMapping("/specified")
  ResponseEntity<PageableResponseDto<TripResponseDto>> getSpecifiedTrip(
      @RequestBody @Validated final TripSearchDto trip,
      @RequestParam(name = "offset", required = false, defaultValue = "0") final int offset,
      @RequestParam(name = "size", required = false, defaultValue = "25") final int size
  ) {
    final PageableResponseDto<TripResponseDto> specifiedTrips = tripService.getSpecifiedTrip(trip, offset, size)
    return ResponseEntity.status(HttpStatus.OK).body(specifiedTrips)
  }

  @PostMapping("/overlap")
  @PreAuthorize("hasRole('ADMIN')")
  ResponseEntity<Boolean> hasOverlappingTrip(@RequestBody @Validated final TripDto trip) {
    final boolean hasOverlappingTrip = tripService.hasOverlappingTrip(trip)
    return ResponseEntity.status(HttpStatus.OK).body(hasOverlappingTrip)
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  ResponseEntity<TripResponseDto> addTrip(@RequestBody @Validated final TripDto trip) {
    final TripResponseDto savedTrip = tripService.save(trip)
    return ResponseEntity.status(HttpStatus.CREATED).body(savedTrip)
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  ResponseEntity<TripResponseDto> updateTrip(@PathVariable("id") final String id, @RequestBody @Validated final TripDto trip) {
    final TripResponseDto updatedTrip = tripService.update(id, trip)
    return ResponseEntity.status(HttpStatus.ACCEPTED).body(updatedTrip)
  }

  @PostMapping("/book-for-profile")
  ResponseEntity<Void> bookForProfile(@RequestBody @Validated final TripBookProfileDto booking) {
    tripService.bookForProfile(booking)
    return ResponseEntity.status(HttpStatus.ACCEPTED).build()
  }
}

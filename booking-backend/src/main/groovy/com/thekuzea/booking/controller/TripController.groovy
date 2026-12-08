package com.thekuzea.booking.controller

import groovy.transform.TupleConstructor
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.enums.TripType
import com.thekuzea.booking.service.TripService

@RestController
@RequestMapping("/trips")
@TupleConstructor(includeFields = true, defaults = false)
class TripController {

  private final TripService tripService

  @GetMapping
  List<TripResponseDto> getAll() {
    return tripService.getAll()
  }

  @PostMapping("/specified")
  ResponseEntity<Map<TripType, List<TripResponseDto>>> getSpecifiedTrip(@RequestBody final TripDto trip) {
    final Map<TripType, List<TripResponseDto>> specifiedTrips = tripService.getSpecifiedTrip(trip)
    return new ResponseEntity<Map<TripType, List<TripResponseDto>>>(specifiedTrips, HttpStatus.OK)
  }

  @PostMapping
  ResponseEntity<TripResponseDto> addTrip(@RequestBody final TripDto trip) {
    final TripResponseDto savedTrip = tripService.save(trip)
    return ResponseEntity.status(HttpStatus.CREATED).body(savedTrip)
  }

  @PutMapping("/{id}")
  ResponseEntity<?> updateTrip(@PathVariable("id") final String id, @RequestBody final TripDto trip) {
    final TripResponseDto currentTrip = tripService.update(id, trip)

    if (currentTrip == null) {
      return new ResponseEntity(new String("Unable to update trip with id: " + id + ". It's not found."),
          HttpStatus.NOT_FOUND)
    }

    return new ResponseEntity<TripResponseDto>(currentTrip, HttpStatus.OK)
  }
}

package com.thekuzea.booking.controller

import groovy.transform.TupleConstructor
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.service.TripService

@RestController
@RequestMapping("/trips")
@TupleConstructor(includeFields = true, defaults = false)
class TripController {

  private final TripService tripService

  @GetMapping("/{id}")
  Trip getOne(@PathVariable("id") final String id) {
    return tripService.getById(id)
  }

  @GetMapping
  List<Trip> getAll() {
    return tripService.getAll()
  }

  @PostMapping("/specified")
  ResponseEntity<?> getSpecifiedTrip(@RequestBody final Trip trip) {
    if (trip.isOneway) {
      final List<Trip> foundTrips = tripService.getSpecifiedOneway(trip)
      if (foundTrips != null) {
        return new ResponseEntity<List<Trip>>(foundTrips, HttpStatus.OK)
      }
    } else {
      final List<List<Trip>> tripsWithReturn = tripService.getSpecifiedWithReturn(trip)
      if (tripsWithReturn != null) {
        return new ResponseEntity<List<List<Trip>>>(tripsWithReturn, HttpStatus.OK)
      }
    }

    return new ResponseEntity<>(new String("Unable to find trips by this data."), HttpStatus.CONFLICT)
  }

  @PostMapping
  ResponseEntity<?> addTrip(@RequestBody final Trip trip) {
    if (tripService.save(trip) != null) {
      return new ResponseEntity<>(HttpStatus.CREATED)
    }

    return new ResponseEntity<>(new String("Unable to save trip. It already exists."), HttpStatus.CONFLICT)
  }

  @PutMapping("/{id}")
  ResponseEntity<?> updateTrip(@PathVariable("id") final String id, @RequestBody final Trip trip) {
    final Trip currentTrip = tripService.update(id, trip)

    if (currentTrip == null) {
      return new ResponseEntity(new String("Unable to update trip with id: " + id + ". It's not found."),
          HttpStatus.NOT_FOUND)
    }

    return new ResponseEntity<Trip>(currentTrip, HttpStatus.OK)
  }

  @DeleteMapping("/{id}")
  ResponseEntity<?> deleteTrip(@PathVariable("id") final String id) {
    final Trip deletedTrip = tripService.delete(id)

    if (deletedTrip == null) {
      return new ResponseEntity(new String("Unable to delete trip with id " + id + ". It's not found."),
          HttpStatus.NOT_FOUND)
    }

    return new ResponseEntity<>(HttpStatus.OK)
  }
}

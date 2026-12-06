package com.thekuzea.booking.controller

import groovy.transform.TupleConstructor
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.service.PlaneService

@RestController
@RequestMapping("/planes")
@TupleConstructor(includeFields = true, defaults = false)
class PlaneController {

  private final PlaneService planeService

  @GetMapping
  List<Plane> getAll() {
    return planeService.getAll()
  }

  @PostMapping
  ResponseEntity<?> addPlane(@RequestBody final Plane plane) {
    if (planeService.save(plane) != null) {
      return new ResponseEntity<>(HttpStatus.CREATED)
    }

    return new ResponseEntity<>(new String("Unable to save plane. It already exists."), HttpStatus.CONFLICT)
  }
}

package com.thekuzea.booking.controller

import groovy.transform.TupleConstructor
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

import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.service.PlaneService

@RestController
@RequestMapping("/planes")
@TupleConstructor(includeFields = true, defaults = false)
class PlaneController {

  private final PlaneService planeService

  @GetMapping("/{id}")
  Plane getById(@PathVariable("id") final String id) {
    return planeService.getById(id)
  }

  @GetMapping("/{name}")
  Plane getByName(@PathVariable("name") final String name) {
    return planeService.getByName(name)
  }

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

  @PutMapping("/{id}")
  ResponseEntity<?> updatePlane(@PathVariable("id") final String id, @RequestBody final Plane plane) {
    Plane currentPlane = planeService.update(id, plane)

    if (currentPlane == null) {
      return new ResponseEntity(new String("Unable to update plane with id: " + id + ". It's not found."),
          HttpStatus.NOT_FOUND)
    }

    return new ResponseEntity<Plane>(currentPlane, HttpStatus.OK)
  }

  @DeleteMapping("/{id}")
  ResponseEntity<?> deletePlane(@PathVariable("id") final String id) {
    Plane deletedPlane = planeService.delete(id)

    if (deletedPlane == null) {
      return new ResponseEntity(new String("Unable to delete plane with id " + id + ". It's not found."),
          HttpStatus.NOT_FOUND)
    }

    return new ResponseEntity<>(HttpStatus.OK)
  }
}

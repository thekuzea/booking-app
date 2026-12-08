package com.thekuzea.booking.controller

import groovy.transform.TupleConstructor
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import com.thekuzea.booking.service.PlaneService

@RestController
@RequestMapping("/planes")
@TupleConstructor(includeFields = true, defaults = false)
class PlaneController {

  private final PlaneService planeService

  @GetMapping
  List<PlaneResponseDto> getAll() {
    return planeService.getAll()
  }

  @PostMapping
  ResponseEntity<PlaneResponseDto> addPlane(@RequestBody final PlaneDto planeDto) {
    final PlaneResponseDto savedPlane = planeService.save(planeDto)
    return ResponseEntity.status(HttpStatus.CREATED).body(savedPlane)
  }
}

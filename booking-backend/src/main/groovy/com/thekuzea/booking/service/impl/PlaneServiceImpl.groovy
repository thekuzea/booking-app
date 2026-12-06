package com.thekuzea.booking.service.impl

import groovy.transform.TupleConstructor
import org.springframework.stereotype.Service

import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.repository.PlaneRepository
import com.thekuzea.booking.service.PlaneService

@Service
@TupleConstructor(includeFields = true, defaults = false)
class PlaneServiceImpl implements PlaneService {

  private final PlaneRepository planeRepository

  @Override
  List<Plane> getAll() {
    return planeRepository.findAll()
  }

  @Override
  Plane save(final Plane plane) {
    final List<Plane> tempPlaneList = planeRepository.findAll()

    for (def it in tempPlaneList) {
      if (it == plane) {
        return null
      }
    }

    planeRepository.save(plane)
    return plane
  }
}

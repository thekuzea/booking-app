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
  Plane getById(final String id) {
    return planeRepository.findById(id).get()
  }

  @Override
  Plane getByName(final String name) {
    return planeRepository.findByName(name)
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

  @Override
  Plane update(final String id, final Plane plane) {
    Plane currentPlane

    try {
      currentPlane = planeRepository.findById(id).get()
    } catch (NoSuchElementException ignored) {
      return null
    }

    if (currentPlane != null) {
      if (plane.name != null) {
        currentPlane.name = plane.name
      }
      if (plane.trips != null) {
        currentPlane.trips = plane.trips
      }

      planeRepository.save(currentPlane)
      return currentPlane
    }
  }

  @Override
  Plane delete(final String id) {
    Optional<Plane> plane = planeRepository.findById(id)

    if (!plane.isPresent()) {
      planeRepository.delete(plane.get())

      return plane.get()
    }

    return null
  }
}

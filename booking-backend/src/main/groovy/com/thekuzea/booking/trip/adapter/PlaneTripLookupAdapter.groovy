package com.thekuzea.booking.trip.adapter

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.springframework.stereotype.Component

import com.thekuzea.booking.plane.repository.PlaneRepository
import com.thekuzea.booking.trip.model.value.TripPlaneDetails
import com.thekuzea.booking.trip.service.port.TripPlaneLookup

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class PlaneTripLookupAdapter implements TripPlaneLookup {

  private final PlaneRepository planeRepository

  @Override
  Optional<TripPlaneDetails> findById(final String id) {
    return planeRepository.findById(id)
        .map { plane -> new TripPlaneDetails(
            plane.getId(), plane.getName(), plane.getNumberOfRows(), plane.getNumberOfColumns()) }
  }
}

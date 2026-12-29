package com.thekuzea.booking.trip.service.port

import com.thekuzea.booking.trip.model.value.TripPlaneDetails

interface TripPlaneLookup {

  Optional<TripPlaneDetails> findById(String id)
}

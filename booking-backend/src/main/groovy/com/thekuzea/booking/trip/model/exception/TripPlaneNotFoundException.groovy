package com.thekuzea.booking.trip.model.exception

class TripPlaneNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Plane with ID '%s' doesn't exist"

  TripPlaneNotFoundException(final String id) {
    super(MESSAGE_TEMPLATE.formatted(id))
  }
}

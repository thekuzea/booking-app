package com.thekuzea.booking.trip.model.exception

class TripPlaneNotAssignedException extends RuntimeException {

  private static final String MESSAGE = "Plane not assigned to trip"

  TripPlaneNotAssignedException() {
    super(MESSAGE)
  }
}

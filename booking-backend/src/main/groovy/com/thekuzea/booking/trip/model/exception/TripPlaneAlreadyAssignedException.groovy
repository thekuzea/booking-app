package com.thekuzea.booking.trip.model.exception

class TripPlaneAlreadyAssignedException extends RuntimeException {

  private static final String MESSAGE = "Plane is already assigned to another trip during the requested time"

  TripPlaneAlreadyAssignedException() {
    super(MESSAGE)
  }
}

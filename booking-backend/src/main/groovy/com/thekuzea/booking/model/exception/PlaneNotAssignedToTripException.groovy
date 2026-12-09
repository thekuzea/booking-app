package com.thekuzea.booking.model.exception

class PlaneNotAssignedToTripException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Plane not assigned to trip"

  PlaneNotAssignedToTripException() {
    super(MESSAGE_TEMPLATE)
  }
}

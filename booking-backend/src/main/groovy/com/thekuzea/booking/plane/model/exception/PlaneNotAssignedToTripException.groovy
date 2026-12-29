package com.thekuzea.booking.plane.model.exception
import com.thekuzea.booking.plane.model.entity.Plane

class PlaneNotAssignedToTripException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Plane not assigned to trip"

  PlaneNotAssignedToTripException() {
    super(MESSAGE_TEMPLATE)
  }
}

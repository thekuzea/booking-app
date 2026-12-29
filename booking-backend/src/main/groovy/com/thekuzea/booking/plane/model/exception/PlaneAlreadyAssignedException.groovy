package com.thekuzea.booking.plane.model.exception
import com.thekuzea.booking.plane.model.entity.Plane

class PlaneAlreadyAssignedException extends RuntimeException {

  private static final String MESSAGE = "Plane is already assigned to another trip during the requested time"

  PlaneAlreadyAssignedException() {
    super(MESSAGE)
  }
}

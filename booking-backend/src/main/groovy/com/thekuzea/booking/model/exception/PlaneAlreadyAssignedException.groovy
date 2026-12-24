package com.thekuzea.booking.model.exception

class PlaneAlreadyAssignedException extends RuntimeException {

  private static final String MESSAGE = "Plane is already assigned to another trip during the requested time"

  PlaneAlreadyAssignedException() {
    super(MESSAGE)
  }
}

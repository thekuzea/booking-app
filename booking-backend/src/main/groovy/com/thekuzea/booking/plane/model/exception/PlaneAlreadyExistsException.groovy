package com.thekuzea.booking.plane.model.exception
import com.thekuzea.booking.plane.model.entity.Plane

class PlaneAlreadyExistsException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Plane with name '%s' already exists"

  PlaneAlreadyExistsException(final String name) {
    super(MESSAGE_TEMPLATE.formatted(name))
  }
}

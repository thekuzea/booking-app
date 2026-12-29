package com.thekuzea.booking.plane.model.exception
import com.thekuzea.booking.plane.model.entity.Plane

class PlaneNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Plane with ID '%s' doesn't exist"

  PlaneNotFoundException(final String id) {
    super(MESSAGE_TEMPLATE.formatted(id))
  }
}

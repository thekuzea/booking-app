package com.thekuzea.booking.trip.model.exception
import com.thekuzea.booking.trip.model.entity.Trip

class TripNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Trip with provided specification doesn't exist"

  private static final String MESSAGE_TEMPLATE_BY_ID = "Trip with provided ID '%s' doesn't exist"

  TripNotFoundException() {
    super(MESSAGE_TEMPLATE)
  }

  TripNotFoundException(final String id) {
    super(MESSAGE_TEMPLATE_BY_ID.formatted(id))
  }
}

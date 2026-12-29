package com.thekuzea.booking.trip.model.exception

class TripProfileNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Profile with username '%s' doesn't exist"

  TripProfileNotFoundException(final String username) {
    super(MESSAGE_TEMPLATE.formatted(username))
  }
}

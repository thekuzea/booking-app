package com.thekuzea.booking.trip.model.exception

class TripLocationNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Location with provided country '%s' and city '%s' doesn't exist"

  TripLocationNotFoundException(final String country, final String city) {
    super(MESSAGE_TEMPLATE.formatted(country, city))
  }
}

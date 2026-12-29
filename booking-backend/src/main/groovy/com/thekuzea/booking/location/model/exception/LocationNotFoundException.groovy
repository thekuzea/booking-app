package com.thekuzea.booking.location.model.exception

class LocationNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE_BY_COUNTRY_CITY = "Location with provided country '%s' and city '%s' doesn't exist"

  LocationNotFoundException(final String country, final String city) {
    super(MESSAGE_TEMPLATE_BY_COUNTRY_CITY.formatted(country, city))
  }
}

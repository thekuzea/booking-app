package com.thekuzea.booking.model.exception

class TripNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Trip with provided specification doesn't exist"

  TripNotFoundException() {
    super(MESSAGE_TEMPLATE)
  }
}

package com.thekuzea.booking.model.exception

class TripAlreadyExistsException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Trip with provided specification already exists"

  TripAlreadyExistsException() {
    super(MESSAGE_TEMPLATE)
  }
}

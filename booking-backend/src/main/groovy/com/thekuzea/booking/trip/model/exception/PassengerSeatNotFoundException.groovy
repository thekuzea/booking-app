package com.thekuzea.booking.trip.model.exception

class PassengerSeatNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Seat %s%d doesn't exist for the trip"

  PassengerSeatNotFoundException(final String column, final int row) {
    super(MESSAGE_TEMPLATE.formatted(column, row))
  }
}

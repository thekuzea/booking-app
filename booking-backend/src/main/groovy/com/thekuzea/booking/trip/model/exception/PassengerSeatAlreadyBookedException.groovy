package com.thekuzea.booking.trip.model.exception

class PassengerSeatAlreadyBookedException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Seat %s%d is already booked"

  PassengerSeatAlreadyBookedException(final String column, final int row) {
    super(MESSAGE_TEMPLATE.formatted(column, row))
  }
}

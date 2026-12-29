package com.thekuzea.booking.trip.model.exception
import com.thekuzea.booking.trip.model.entity.Trip

class TripAlreadyExistsException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Trip with provided specification already exists"

  TripAlreadyExistsException() {
    super(MESSAGE_TEMPLATE)
  }
}

package com.thekuzea.booking.controller.advice

import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

import com.thekuzea.booking.model.exception.PlaneAlreadyExistsException

import static org.junit.jupiter.api.Assertions.assertEquals

class BookingAppExceptionHandlerTest {

  @Test
  void handlesExistingPlaneAsConflict() {
    final BookingAppExceptionHandler exceptionHandler = new BookingAppExceptionHandler()

    final def response = exceptionHandler.handlePlaneAlreadyExistsException(
        new PlaneAlreadyExistsException("Airbus A320")
    )

    assertEquals(HttpStatus.CONFLICT, response.getStatusCode())
    assertEquals("PLANE_ALREADY_EXISTS", response.getBody().getDescription())
  }
}

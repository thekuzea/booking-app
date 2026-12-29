package com.thekuzea.booking.controller.advice

import io.github.resilience4j.ratelimiter.RequestNotPermitted
import io.github.resilience4j.ratelimiter.RateLimiterConfig
import io.github.resilience4j.ratelimiter.RateLimiter
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.validation.BindingResult
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException

import com.thekuzea.booking.model.dto.ErrorDto
import com.thekuzea.booking.model.dto.ErrorsDto
import com.thekuzea.booking.trip.model.exception.PassengerSeatAlreadyBookedException
import com.thekuzea.booking.trip.model.exception.PassengerSeatNotFoundException
import com.thekuzea.booking.trip.model.exception.TripPlaneAlreadyAssignedException
import com.thekuzea.booking.trip.model.exception.TripPlaneNotAssignedException
import com.thekuzea.booking.trip.model.exception.TripPlaneNotFoundException
import com.thekuzea.booking.trip.model.exception.TripProfileNotFoundException
import com.thekuzea.booking.user.model.exception.PasswordMismatchException
import com.thekuzea.booking.plane.model.exception.PlaneAlreadyExistsException
import com.thekuzea.booking.plane.model.exception.PlaneNotFoundException
import com.thekuzea.booking.user.model.exception.ProfileAlreadyExistsException
import com.thekuzea.booking.trip.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.trip.model.exception.TripNotFoundException

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

class BookingAppExceptionHandlerTest {

  private final BookingAppExceptionHandler exceptionHandler = new BookingAppExceptionHandler()

  @Test
  @DisplayName("""
    GIVEN: A rate-limited request
    WHEN: Handling the rejection
    THEN: Return too many requests
    AND: Report the corresponding error
    """)
  void handlesRateLimitedRequestsAsTooManyRequests() {
    final RateLimiter rateLimiter = RateLimiter.of("test", RateLimiterConfig.custom()
        .limitForPeriod(1)
        .limitRefreshPeriod(java.time.Duration.ofSeconds(1))
        .timeoutDuration(java.time.Duration.ZERO)
        .build())

    rateLimiter.acquirePermission()

    final ResponseEntity<ErrorDto> response = exceptionHandler.handleRequestNotPermitted(
        RequestNotPermitted.createRequestNotPermitted(rateLimiter)
    )

    assertErrorResponse(response, HttpStatus.TOO_MANY_REQUESTS, "TOO_MANY_REQUESTS")
  }

  @Test
  @DisplayName("""
    GIVEN: A plane that already exists
    WHEN: Handling the exception
    THEN: Return conflict
    AND: Report the existing-plane error
    """)
  void handlesExistingPlaneAsConflict() {
    final ResponseEntity<ErrorDto> response = exceptionHandler.handlePlaneAlreadyExistsException(
        new PlaneAlreadyExistsException("Airbus A320")
    )

    assertErrorResponse(response, HttpStatus.CONFLICT, "PLANE_ALREADY_EXISTS")
  }

  @Test
  @DisplayName("""
    GIVEN: A request with multiple field validation errors
    WHEN: Handling the exception
    THEN: Return bad request
    AND: Include each field error
    """)
  void handlesValidationErrorsAsBadRequestWithFieldErrors() {
    final BindingResult bindingResult = mock(BindingResult)
    when(bindingResult.getFieldErrors()).thenReturn([
        new FieldError("profile", "username", "must not be blank"),
        new FieldError("profile", "email", "must be a valid email")
    ])

    final MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException)
    when(exception.getBindingResult()).thenReturn(bindingResult)

    final ResponseEntity<ErrorsDto> response =
        exceptionHandler.handleMethodArgumentNotValidException(exception)

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode())
    assertEquals(2, response.getBody().getErrors().size())
    assertErrorDto(response.getBody().getErrors()[0], "username", "must not be blank")
    assertErrorDto(response.getBody().getErrors()[1], "email", "must be a valid email")
  }

  @Test
  @DisplayName("""
    GIVEN: An unexpected exception
    WHEN: Handling the exception
    THEN: Return internal server error
    AND: Report the generic error
    """)
  void handlesUnexpectedExceptionAsInternalServerError() {
    final ResponseEntity<ErrorDto> response =
        exceptionHandler.handleException(new Exception("Unexpected failure"))

    assertErrorResponse(response, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR")
  }

  @Test
  @DisplayName("""
    GIVEN: A profile that already exists
    WHEN: Handling the exception
    THEN: Return conflict
    AND: Report the existing-profile error
    """)
  void handlesExistingProfileAsConflict() {
    final ResponseEntity<ErrorDto> response = exceptionHandler.handleProfileAlreadyExistsException(
        new ProfileAlreadyExistsException("alex")
    )

    assertErrorResponse(response, HttpStatus.CONFLICT, "PROFILE_ALREADY_EXISTS")
  }

  @Test
  @DisplayName("""
    GIVEN: A password mismatch
    WHEN: Handling the exception
    THEN: Return bad request
    AND: Report the password-mismatch error
    """)
  void handlesPasswordMismatchAsBadRequest() {
    final ResponseEntity<ErrorDto> response =
        exceptionHandler.handlePasswordMismatchException(new PasswordMismatchException())

    assertErrorResponse(response, HttpStatus.BAD_REQUEST, "PASSWORD_MISMATCH")
  }

  @Test
  @DisplayName("""
    GIVEN: Invalid authentication credentials
    WHEN: Handling the exception
    THEN: Return unauthorized
    AND: Report the authentication-failure error
    """)
  void handlesAuthenticationFailureAsUnauthorized() {
    final ResponseEntity<ErrorDto> response = exceptionHandler.handleAuthenticationException(
        new BadCredentialsException("Bad credentials")
    )

    assertErrorResponse(response, HttpStatus.UNAUTHORIZED, "AUTHENTICATION_FAILURE")
  }

  @Test
  @DisplayName("""
    GIVEN: A requested trip does not exist
    WHEN: Handling the exception
    THEN: Return not found
    AND: Report the missing-trip error
    """)
  void handlesMissingTripAsNotFound() {
    final ResponseEntity<ErrorDto> response =
        exceptionHandler.handleTripNotFoundException(new TripNotFoundException())

    assertErrorResponse(response, HttpStatus.NOT_FOUND, "TRIP_NOT_FOUND")
  }

  @Test
  @DisplayName("""
    GIVEN: A requested passenger seat does not exist
    WHEN: Handling the exception
    THEN: Return not found
    AND: Report the missing-seat error
    """)
  void handlesMissingPassengerSeatAsNotFound() {
    final ResponseEntity<ErrorDto> response = exceptionHandler.handlePassengerSeatNotFoundException(
        new PassengerSeatNotFoundException("A", 12)
    )

    assertErrorResponse(response, HttpStatus.NOT_FOUND, "PASSENGER_SEAT_NOT_FOUND")
  }

  @Test
  @DisplayName("""
    GIVEN: A passenger seat is already booked
    WHEN: Handling the exception
    THEN: Return conflict
    AND: Report the booked-seat error
    """)
  void handlesBookedPassengerSeatAsConflict() {
    final ResponseEntity<ErrorDto> response = exceptionHandler.handlePassengerSeatAlreadyBookedException(
        new PassengerSeatAlreadyBookedException("A", 12)
    )

    assertErrorResponse(response, HttpStatus.CONFLICT, "PASSENGER_SEAT_ALREADY_BOOKED")
  }

  @Test
  @DisplayName("""
    GIVEN: A trip that already exists
    WHEN: Handling the exception
    THEN: Return conflict
    AND: Report the existing-trip error
    """)
  void handlesExistingTripAsConflict() {
    final ResponseEntity<ErrorDto> response =
        exceptionHandler.handleTripAlreadyExistsException(new TripAlreadyExistsException())

    assertErrorResponse(response, HttpStatus.CONFLICT, "TRIP_ALREADY_EXISTS")
  }

  @Test
  @DisplayName("""
    GIVEN: A plane is not assigned to a trip
    WHEN: Handling the exception
    THEN: Return bad request
    AND: Report the unassigned-plane error
    """)
  void handlesUnassignedPlaneAsBadRequest() {
    final ResponseEntity<ErrorDto> response = exceptionHandler.handlePlaneNotAssignedToTripException(
        new TripPlaneNotAssignedException()
    )

    assertErrorResponse(response, HttpStatus.BAD_REQUEST, "PLANE_NOT_ASSIGNED_TO_TRIP")
  }

  @Test
  @DisplayName("""
    GIVEN: A requested plane does not exist
    WHEN: Handling the exception
    THEN: Return not found
    AND: Report the missing-plane error
    """)
  void handlesMissingPlaneAsNotFound() {
    final ResponseEntity<ErrorDto> response =
        exceptionHandler.handlePlaneNotFoundException(new PlaneNotFoundException("plane-1"))

    assertErrorResponse(response, HttpStatus.NOT_FOUND, "PLANE_NOT_FOUND")
  }

  @Test
  void handlesTripPlaneConflictAsConflict() {
    final ResponseEntity<ErrorDto> response =
        exceptionHandler.handlePlaneAlreadyAssignedException(new TripPlaneAlreadyAssignedException())

    assertErrorResponse(response, HttpStatus.CONFLICT, "PLANE_ALREADY_ASSIGNED")
  }

  @Test
  void handlesMissingTripPlaneAsNotFound() {
    final ResponseEntity<ErrorDto> response =
        exceptionHandler.handleTripPlaneNotFoundException(new TripPlaneNotFoundException("plane-1"))

    assertErrorResponse(response, HttpStatus.NOT_FOUND, "PLANE_NOT_FOUND")
  }

  @Test
  void handlesMissingTripProfileAsNotFound() {
    final ResponseEntity<ErrorDto> response =
        exceptionHandler.handleTripProfileNotFoundException(new TripProfileNotFoundException("profile-1"))

    assertErrorResponse(response, HttpStatus.NOT_FOUND, "PROFILE_NOT_FOUND")
  }

  private static void assertErrorResponse(
      final ResponseEntity<ErrorDto> response,
      final HttpStatus status,
      final String description
  ) {
    assertEquals(status, response.getStatusCode())
    assertErrorDto(response.getBody(), description)
  }

  private static void assertErrorDto(
      final ErrorDto errorDto,
      final String description
  ) {
    assertEquals("BookingApplication", errorDto.getSource())
    assertEquals(description, errorDto.getDescription())
    assertFalse(errorDto.isRecoverable())
  }

  private static void assertErrorDto(
      final ErrorDto errorDto,
      final String description,
      final String details
  ) {
    assertEquals("BookingApplication", errorDto.getSource())
    assertEquals(description, errorDto.getDescription())
    assertEquals(details, errorDto.getDetails())
    assertFalse(errorDto.isRecoverable())
  }
}

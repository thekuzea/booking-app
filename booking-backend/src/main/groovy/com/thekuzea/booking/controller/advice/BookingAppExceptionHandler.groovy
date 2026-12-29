package com.thekuzea.booking.controller.advice

import io.github.resilience4j.ratelimiter.RequestNotPermitted
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.AuthenticationException
import org.springframework.security.access.AccessDeniedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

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
import com.thekuzea.booking.user.model.exception.ProfileNotFoundException
import com.thekuzea.booking.trip.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.trip.model.exception.TripNotFoundException

@ControllerAdvice
class BookingAppExceptionHandler {

  private static final String SOURCE = "BookingApplication"

  @ExceptionHandler(RequestNotPermitted)
  ResponseEntity<ErrorDto> handleRequestNotPermitted(final RequestNotPermitted e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "TOO_MANY_REQUESTS", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(errorDto)
  }

  @ExceptionHandler(MethodArgumentNotValidException)
  ResponseEntity<ErrorsDto> handleMethodArgumentNotValidException(final MethodArgumentNotValidException e) {
    final List<ErrorDto> errors = e.getBindingResult()
        .getFieldErrors()
        .stream()
        .map(fieldError -> new ErrorDto(SOURCE, fieldError.getField(), fieldError.getDefaultMessage(), false))
        .toList()

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorsDto(errors))
  }

  @ExceptionHandler(Exception)
  ResponseEntity<ErrorDto> handleException(final Exception e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "INTERNAL_SERVER_ERROR", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto)
  }

  @ExceptionHandler(ProfileAlreadyExistsException)
  ResponseEntity<ErrorDto> handleProfileAlreadyExistsException(final ProfileAlreadyExistsException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PROFILE_ALREADY_EXISTS", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto)
  }

  @ExceptionHandler(PlaneAlreadyExistsException)
  ResponseEntity<ErrorDto> handlePlaneAlreadyExistsException(final PlaneAlreadyExistsException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PLANE_ALREADY_EXISTS", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto)
  }

  @ExceptionHandler(TripPlaneAlreadyAssignedException)
  ResponseEntity<ErrorDto> handlePlaneAlreadyAssignedException(final TripPlaneAlreadyAssignedException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PLANE_ALREADY_ASSIGNED", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto)
  }

  @ExceptionHandler(PasswordMismatchException)
  ResponseEntity<ErrorDto> handlePasswordMismatchException(final PasswordMismatchException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PASSWORD_MISMATCH", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto)
  }

  @ExceptionHandler(AuthenticationException)
  ResponseEntity<ErrorDto> handleAuthenticationException(final AuthenticationException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "AUTHENTICATION_FAILURE", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDto)
  }

  @ExceptionHandler(AccessDeniedException)
  ResponseEntity<ErrorDto> handleAccessDeniedException(final AccessDeniedException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "ACCESS_DENIED", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorDto)
  }

  @ExceptionHandler(TripNotFoundException)
  ResponseEntity<ErrorDto> handleTripNotFoundException(final TripNotFoundException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "TRIP_NOT_FOUND", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto)
  }

  @ExceptionHandler(ProfileNotFoundException)
  ResponseEntity<ErrorDto> handleProfileNotFoundException(final ProfileNotFoundException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PROFILE_NOT_FOUND", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto)
  }

  @ExceptionHandler(TripProfileNotFoundException)
  ResponseEntity<ErrorDto> handleTripProfileNotFoundException(final TripProfileNotFoundException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PROFILE_NOT_FOUND", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto)
  }

  @ExceptionHandler(PassengerSeatNotFoundException)
  ResponseEntity<ErrorDto> handlePassengerSeatNotFoundException(final PassengerSeatNotFoundException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PASSENGER_SEAT_NOT_FOUND", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto)
  }

  @ExceptionHandler(PassengerSeatAlreadyBookedException)
  ResponseEntity<ErrorDto> handlePassengerSeatAlreadyBookedException(final PassengerSeatAlreadyBookedException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PASSENGER_SEAT_ALREADY_BOOKED", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto)
  }

  @ExceptionHandler(TripAlreadyExistsException)
  ResponseEntity<ErrorDto> handleTripAlreadyExistsException(final TripAlreadyExistsException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "TRIP_ALREADY_EXISTS", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto)
  }

  @ExceptionHandler(TripPlaneNotAssignedException)
  ResponseEntity<ErrorDto> handlePlaneNotAssignedToTripException(final TripPlaneNotAssignedException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PLANE_NOT_ASSIGNED_TO_TRIP", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto)
  }

  @ExceptionHandler(PlaneNotFoundException)
  ResponseEntity<ErrorDto> handlePlaneNotFoundException(final PlaneNotFoundException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PLANE_NOT_FOUND", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto)
  }

  @ExceptionHandler(TripPlaneNotFoundException)
  ResponseEntity<ErrorDto> handleTripPlaneNotFoundException(final TripPlaneNotFoundException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PLANE_NOT_FOUND", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto)
  }
}

package com.thekuzea.booking.controller.advice

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

import com.thekuzea.booking.model.dto.ErrorDto
import com.thekuzea.booking.model.exception.PasswordMismatchException
import com.thekuzea.booking.model.exception.PlaneAlreadyExistsException
import com.thekuzea.booking.model.exception.PlaneNotAssignedToTripException
import com.thekuzea.booking.model.exception.PlaneNotFoundException
import com.thekuzea.booking.model.exception.ProfileAlreadyExistsException
import com.thekuzea.booking.model.exception.TripAlreadyExistsException
import com.thekuzea.booking.model.exception.TripNotFoundException

@ControllerAdvice
class BookingAppExceptionHandler {

  private static final String SOURCE = "BookingApplication"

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

  @ExceptionHandler(TripNotFoundException)
  ResponseEntity<ErrorDto> handleTripNotFoundException(final TripNotFoundException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "TRIP_NOT_FOUND", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto)
  }

  @ExceptionHandler(TripAlreadyExistsException)
  ResponseEntity<ErrorDto> handleTripAlreadyExistsException(final TripAlreadyExistsException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "TRIP_ALREADY_EXISTS", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto)
  }

  @ExceptionHandler(PlaneNotAssignedToTripException)
  ResponseEntity<ErrorDto> handlePlaneNotAssignedToTripException(final PlaneNotAssignedToTripException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PLANE_NOT_ASSIGNED_TO_TRIP", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto)
  }

  @ExceptionHandler(PlaneNotFoundException)
  ResponseEntity<ErrorDto> handlePlaneNotFoundException(final PlaneNotFoundException e) {
    final ErrorDto errorDto = new ErrorDto(SOURCE, "PLANE_NOT_FOUND", e.getMessage(), false)
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto)
  }
}

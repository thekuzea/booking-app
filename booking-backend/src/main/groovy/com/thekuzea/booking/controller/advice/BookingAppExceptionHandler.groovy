package com.thekuzea.booking.controller.advice

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

import com.thekuzea.booking.model.dto.ErrorDto
import com.thekuzea.booking.model.exception.PasswordMismatchException
import com.thekuzea.booking.model.exception.ProfileAlreadyExistsException

@ControllerAdvice
class BookingAppExceptionHandler {

    private static final String SOURCE = "BookingApplication"

    @ExceptionHandler(ProfileAlreadyExistsException.class)
    ResponseEntity<ErrorDto> handleProfileAlreadyExistsException(final ProfileAlreadyExistsException e) {
        final ErrorDto errorDto = new ErrorDto(SOURCE, "PROFILE_ALREADY_EXISTS", e.getMessage(), false)
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto)
    }

    @ExceptionHandler(PasswordMismatchException.class)
    ResponseEntity<ErrorDto> handlePasswordMismatchException(final PasswordMismatchException e) {
        final ErrorDto errorDto = new ErrorDto(SOURCE, "PASSWORD_MISMATCH", e.getMessage(), false)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto)
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErrorDto> handleAuthenticationException(final AuthenticationException e) {
        final ErrorDto errorDto = new ErrorDto(SOURCE, "AUTHENTICATION_FAILURE", e.getMessage(), false)
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDto)
    }
}

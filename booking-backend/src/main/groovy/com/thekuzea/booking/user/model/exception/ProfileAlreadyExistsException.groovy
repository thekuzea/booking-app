package com.thekuzea.booking.user.model.exception
import com.thekuzea.booking.user.model.entity.Profile

class ProfileAlreadyExistsException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Profile with username '%s' already exists"

  ProfileAlreadyExistsException(final String username) {
    super(MESSAGE_TEMPLATE.formatted(username))
  }
}

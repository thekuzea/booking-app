package com.thekuzea.booking.user.model.exception
import com.thekuzea.booking.user.model.entity.Profile

class ProfileNotFoundException extends RuntimeException {

  private static final String MESSAGE_TEMPLATE = "Profile with username '%s' doesn't exist"

  ProfileNotFoundException(final String username) {
    super(MESSAGE_TEMPLATE.formatted(username))
  }
}

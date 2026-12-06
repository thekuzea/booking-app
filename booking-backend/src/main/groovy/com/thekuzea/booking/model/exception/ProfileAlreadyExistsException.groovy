package com.thekuzea.booking.model.exception

class ProfileAlreadyExistsException extends RuntimeException {

    private static final String MESSAGE_TEMPLATE = "Profile with username '%s' already exists"

    ProfileAlreadyExistsException(final String username) {
        super(MESSAGE_TEMPLATE.formatted(username))
    }
}

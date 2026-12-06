package com.thekuzea.booking.model.exception

class ProfileNotFoundException extends RuntimeException {

    private static final String MESSAGE_TEMPLATE = "Profile with username '%s' doesn't exist"

    ProfileNotFoundException(final String username) {
        super(MESSAGE_TEMPLATE.formatted(username))
    }
}

package com.thekuzea.booking.model.exception

class PasswordMismatchException extends RuntimeException {

    private static final String MESSAGE_TEMPLATE = "Passwords don't match"

    PasswordMismatchException() {
        super(MESSAGE_TEMPLATE)
    }
}

package com.thekuzea.booking.model.dto

import groovy.transform.Immutable
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern

@Immutable
class RegistrationProfileDto {

    @NotNull
    String username

    @NotNull
    String firstName

    @NotNull
    String lastName

    @NotNull
    @Email
    String email

    @NotNull
    String password

    @NotNull
    String confirmPassword

    @NotNull
    @Pattern(regexp = "^\\+?[1-9][0-9]{7,14}\$")
    String phoneNumber
}

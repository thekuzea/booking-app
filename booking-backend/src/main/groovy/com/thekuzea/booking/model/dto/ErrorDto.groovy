package com.thekuzea.booking.model.dto

import groovy.transform.Immutable

@Immutable
class ErrorDto {

    String source

    String description

    String details

    boolean recoverable
}

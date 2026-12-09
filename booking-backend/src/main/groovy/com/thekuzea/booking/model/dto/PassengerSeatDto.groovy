package com.thekuzea.booking.model.dto

import groovy.transform.EqualsAndHashCode

@EqualsAndHashCode(useGetters = false)
class PassengerSeatDto {

  char column

  int row

  boolean isAvailable

  String assignedProfileUsername
}

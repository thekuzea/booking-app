package com.thekuzea.booking.model.entity

import groovy.transform.EqualsAndHashCode
import groovy.transform.builder.Builder

@Builder
@EqualsAndHashCode
class PassengerSeat {

  char column

  int row

  boolean isAvailable

  String assignedProfileUsername
}

package com.thekuzea.booking.model.entity

import groovy.transform.EqualsAndHashCode

@EqualsAndHashCode
class PassengerSeat {

  char column

  int row

  boolean isAvailable

  String assignedProfileUsername
}

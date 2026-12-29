package com.thekuzea.booking.trip.model.value

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor

@TupleConstructor
@CompileStatic
class TripPlaneDetails {

  String id

  String name

  int numberOfRows

  int numberOfColumns
}

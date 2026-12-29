package com.thekuzea.booking.plane.model.entity

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "planes")
class Plane {

  @Id
  String id

  String name

  int seatsNumber

  int numberOfRows

  int numberOfColumns
}

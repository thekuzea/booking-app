package com.thekuzea.booking.location.model.entity

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "locations")
class Location {

  @Id
  String id

  String country

  String city

  String timezone
}

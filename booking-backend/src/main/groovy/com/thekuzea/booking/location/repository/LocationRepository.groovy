package com.thekuzea.booking.location.repository

import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

import com.thekuzea.booking.location.model.entity.Location

@Repository
interface LocationRepository extends MongoRepository<Location, String> {

  Optional<Location> findByCountryAndCity(String country, String city)
}

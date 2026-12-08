package com.thekuzea.booking.repository

import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

import com.thekuzea.booking.model.entity.Plane

@Repository
interface PlaneRepository extends MongoRepository<Plane, String> {

  Optional<Plane> findByName(String name)
}

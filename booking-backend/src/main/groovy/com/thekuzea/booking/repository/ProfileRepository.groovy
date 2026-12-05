package com.thekuzea.booking.repository

import com.thekuzea.booking.model.entity.Profile
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ProfileRepository extends MongoRepository<Profile, String> {

}

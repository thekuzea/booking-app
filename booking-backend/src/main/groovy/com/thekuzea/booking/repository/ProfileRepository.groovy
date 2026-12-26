package com.thekuzea.booking.repository

import com.thekuzea.booking.model.entity.Profile
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ProfileRepository extends MongoRepository<Profile, String> {

  List<Profile> findByUsernameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
      String username, String firstName, String lastName, Pageable pageable)
}

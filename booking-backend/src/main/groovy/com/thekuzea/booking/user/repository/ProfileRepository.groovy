package com.thekuzea.booking.user.repository

import com.thekuzea.booking.user.model.entity.Profile
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ProfileRepository extends MongoRepository<Profile, String> {

  List<Profile> findByUsernameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
      String username, String firstName, String lastName, Pageable pageable)
}

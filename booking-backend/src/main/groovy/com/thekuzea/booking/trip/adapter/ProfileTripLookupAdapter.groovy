package com.thekuzea.booking.trip.adapter

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.springframework.stereotype.Component

import com.thekuzea.booking.trip.service.port.TripProfileLookup
import com.thekuzea.booking.user.repository.ProfileRepository

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class ProfileTripLookupAdapter implements TripProfileLookup {

  private final ProfileRepository profileRepository

  @Override
  boolean existsByUsername(final String username) {
    return profileRepository.existsById(username)
  }
}

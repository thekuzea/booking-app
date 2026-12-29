package com.thekuzea.booking.trip.adapter

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.springframework.stereotype.Component

import com.thekuzea.booking.location.repository.LocationRepository
import com.thekuzea.booking.trip.service.port.TripLocationTimezoneLookup

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class LocationTripTimezoneLookupAdapter implements TripLocationTimezoneLookup {

  private final LocationRepository locationRepository

  @Override
  Optional<String> findTimezone(final String country, final String city) {
    return locationRepository.findByCountryAndCity(country, city)
        .map { location -> location.getTimezone() }
  }
}

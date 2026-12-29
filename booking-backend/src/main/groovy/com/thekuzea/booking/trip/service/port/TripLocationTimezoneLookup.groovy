package com.thekuzea.booking.trip.service.port

interface TripLocationTimezoneLookup {

  Optional<String> findTimezone(String country, String city)
}

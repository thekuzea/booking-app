package com.thekuzea.booking.trip.adapter

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension

import com.thekuzea.booking.location.model.entity.Location
import com.thekuzea.booking.location.repository.LocationRepository
import com.thekuzea.booking.plane.model.entity.Plane
import com.thekuzea.booking.plane.repository.PlaneRepository
import com.thekuzea.booking.trip.model.value.TripPlaneDetails
import com.thekuzea.booking.user.repository.ProfileRepository

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.Mockito.when

@CompileStatic
@ExtendWith(MockitoExtension)
class TripLookupAdapterTest {

  @Mock
  private PlaneRepository planeRepository

  @Mock
  private LocationRepository locationRepository

  @Mock
  private ProfileRepository profileRepository

  @InjectMocks
  private PlaneTripLookupAdapter planeTripLookupAdapter

  @InjectMocks
  private LocationTripTimezoneLookupAdapter locationTripTimezoneLookupAdapter

  @InjectMocks
  private ProfileTripLookupAdapter profileTripLookupAdapter

  @Test
  void planeAdapterReturnsTripOwnedPlaneDetails() {
    when(planeRepository.findById("plane-1")).thenReturn(Optional.of(
        new Plane(id: "plane-1", name: "Airbus A320", numberOfRows: 2, numberOfColumns: 3)))

    final TripPlaneDetails details = planeTripLookupAdapter.findById("plane-1").get()

    assertEquals("plane-1", details.getId())
    assertEquals("Airbus A320", details.getName())
    assertEquals(2, details.getNumberOfRows())
    assertEquals(3, details.getNumberOfColumns())
  }

  @Test
  void locationAdapterReturnsTimezoneWithoutLeakingLocationEntity() {
    when(locationRepository.findByCountryAndCity("Country A", "A"))
        .thenReturn(Optional.of(new Location(timezone: "Europe/Paris")))

    assertEquals(Optional.of("Europe/Paris"),
        locationTripTimezoneLookupAdapter.findTimezone("Country A", "A"))
  }

  @Test
  void profileAdapterChecksProfileExistence() {
    when(profileRepository.existsById("profile-1")).thenReturn(true)

    assertTrue(profileTripLookupAdapter.existsByUsername("profile-1"))
  }
}

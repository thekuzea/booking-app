package com.thekuzea.booking.controller

import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.entity.Trip
import com.thekuzea.booking.model.enums.TripType
import com.thekuzea.booking.service.TripService

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertSame
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

class TripControllerTest {

  @Test
  void getSpecifiedTripReturnsServiceResult() {
    final TripService tripService = mock(TripService)
    final Trip trip = new Trip(isOneway: true)
    final TripResponseDto tripResponse = new TripResponseDto(placeOfDeparture: "A")
    final Map<TripType, List<?>> specifiedTrips = [(TripType.ONEWAY): [tripResponse]]
    when(tripService.getSpecifiedTrip(trip)).thenReturn(specifiedTrips)
    final TripController tripController = new TripController(tripService)

    final def response = tripController.getSpecifiedTrip(trip)

    assertEquals(HttpStatus.OK, response.getStatusCode())
    assertSame(specifiedTrips, response.getBody())
  }
}

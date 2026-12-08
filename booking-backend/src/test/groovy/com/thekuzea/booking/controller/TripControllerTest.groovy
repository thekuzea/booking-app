package com.thekuzea.booking.controller

import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.dto.TripDto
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
    final TripDto trip = new TripDto(isOneway: true)
    final TripResponseDto tripResponse = new TripResponseDto(placeOfDeparture: "A")
    final Map<TripType, List<TripResponseDto>> specifiedTrips = [(TripType.ONEWAY): [tripResponse]]
    when(tripService.getSpecifiedTrip(trip)).thenReturn(specifiedTrips)
    final TripController tripController = new TripController(tripService)

    final def response = tripController.getSpecifiedTrip(trip)

    assertEquals(HttpStatus.OK, response.getStatusCode())
    assertSame(specifiedTrips, response.getBody())
  }

  @Test
  void addTripReturnsCreatedResponseWithSavedTrip() {
    final TripService tripService = mock(TripService)
    final TripDto trip = new TripDto(placeOfDeparture: "A")
    final TripResponseDto savedTrip = new TripResponseDto(id: "trip-1", placeOfDeparture: "A")
    when(tripService.save(trip)).thenReturn(savedTrip)
    final TripController tripController = new TripController(tripService)

    final def response = tripController.addTrip(trip)

    assertEquals(HttpStatus.CREATED, response.getStatusCode())
    assertSame(savedTrip, response.getBody())
  }

  @Test
  void updateTripReturnsAcceptedResponseWithUpdatedTrip() {
    final TripService tripService = mock(TripService)
    final TripDto trip = new TripDto(placeOfArrival: "C")
    final TripResponseDto updatedTrip = new TripResponseDto(id: "trip-1", placeOfArrival: "C")
    when(tripService.update("trip-1", trip)).thenReturn(updatedTrip)
    final TripController tripController = new TripController(tripService)

    final def response = tripController.updateTrip("trip-1", trip)

    assertEquals(HttpStatus.ACCEPTED, response.getStatusCode())
    assertSame(updatedTrip, response.getBody())
  }
}

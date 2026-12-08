package com.thekuzea.booking.controller

import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import com.thekuzea.booking.service.PlaneService

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertSame
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

class PlaneControllerTest {

  @Test
  void addPlaneReturnsCreatedResponseWithPlaneDto() {
    final PlaneService planeService = mock(PlaneService)
    final PlaneDto requestDto = new PlaneDto(name: "Airbus A320")
    final PlaneResponseDto savedDto = new PlaneResponseDto(id: "plane-1", name: "Airbus A320")
    when(planeService.save(requestDto)).thenReturn(savedDto)
    final PlaneController planeController = new PlaneController(planeService)

    final def response = planeController.addPlane(requestDto)

    assertEquals(HttpStatus.CREATED, response.getStatusCode())
    assertSame(savedDto, response.getBody())
  }
}

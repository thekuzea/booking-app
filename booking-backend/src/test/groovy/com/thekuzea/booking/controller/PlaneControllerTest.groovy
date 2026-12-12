package com.thekuzea.booking.controller

import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import com.thekuzea.booking.service.PlaneService

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertSame
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

class PlaneControllerTest {

  @Test
  void getAllReturnsPageFromServiceUsingOffsetAndSize() {
    final PlaneService planeService = mock(PlaneService)
    final PageableResponseDto<PlaneResponseDto> page = new PageableResponseDto<>(
        offset: 1, size: 5, totalItems: 0, content: [])
    when(planeService.getAll(1, 5)).thenReturn(page)
    final PlaneController planeController = new PlaneController(planeService)

    final def response = planeController.getAll(1, 5)

    assertEquals(HttpStatus.OK, response.getStatusCode())
    assertSame(page, response.getBody())
    verify(planeService).getAll(1, 5)
  }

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

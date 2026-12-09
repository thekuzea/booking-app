package com.thekuzea.booking.service.impl

import groovy.transform.CompileStatic
import org.modelmapper.ModelMapper
import org.junit.jupiter.api.Test

import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.model.exception.PlaneAlreadyExistsException
import com.thekuzea.booking.model.mapper.PlaneMapper
import com.thekuzea.booking.repository.PlaneRepository

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

@CompileStatic
class PlaneServiceImplTest {

  @Test
  void getAllReturnsPlaneDtos() {
    final PlaneRepository planeRepository = mock(PlaneRepository)
    final PlaneMapper planeMapper = new PlaneMapper(new ModelMapper())
    when(planeRepository.findAll()).thenReturn([new Plane(id: "plane-1", name: "Airbus A320")])
    final PlaneServiceImpl planeService = new PlaneServiceImpl(planeRepository, planeMapper)

    final List<PlaneResponseDto> planes = planeService.getAll()

    assertEquals(1, planes.size())
    assertEquals("plane-1", planes.get(0).getId())
    assertEquals("Airbus A320", planes.get(0).getName())
  }

  @Test
  void saveReturnsDtoMappedFromSavedPlane() {
    final PlaneRepository planeRepository = mock(PlaneRepository)
    final PlaneMapper planeMapper = new PlaneMapper(new ModelMapper())
    final Plane savedPlane = new Plane(id: "plane-1", name: "Airbus A320")
    when(planeRepository.findByName("Airbus A320")).thenReturn(Optional.empty())
    when(planeRepository.save(any(Plane))).thenReturn(savedPlane)
    final PlaneServiceImpl planeService = new PlaneServiceImpl(planeRepository, planeMapper)

    final PlaneResponseDto planeDto = planeService.save(new PlaneDto(name: "Airbus A320"))

    assertEquals("plane-1", planeDto.getId())
    assertEquals("Airbus A320", planeDto.getName())
  }

  @Test
  void saveThrowsWhenPlaneNameAlreadyExists() {
    final PlaneRepository planeRepository = mock(PlaneRepository)
    when(planeRepository.findByName("Airbus A320")).thenReturn(
        Optional.of(new Plane(id: "plane-1", name: "Airbus A320"))
    )
    final PlaneServiceImpl planeService = new PlaneServiceImpl(planeRepository, new PlaneMapper(new ModelMapper()))

    assertThrows(PlaneAlreadyExistsException, {
      planeService.save(new PlaneDto(name: "Airbus A320"))
    })
  }
}

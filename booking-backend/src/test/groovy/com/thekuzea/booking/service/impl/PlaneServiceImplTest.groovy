package com.thekuzea.booking.service.impl

import groovy.transform.CompileStatic
import org.modelmapper.ModelMapper
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.model.exception.PlaneAlreadyExistsException
import com.thekuzea.booking.model.mapper.PageableResponseMapper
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
    final def pageable = PageRequest.of(2, 1)
    when(planeRepository.findAll(pageable)).thenReturn(
        new PageImpl([new Plane(id: "plane-1", name: "Airbus A320")], pageable, 3)
    )
    final PlaneServiceImpl planeService = new PlaneServiceImpl(
        planeRepository, planeMapper, new PageableResponseMapper())

    final def planes = planeService.getAll(2, 1)

    assertEquals(1, planes.getContent().size())
    assertEquals(2, planes.getOffset())
    assertEquals(1, planes.getSize())
    assertEquals(3, planes.getTotalItems())
    assertEquals("plane-1", planes.getContent().get(0).getId())
    assertEquals("Airbus A320", planes.getContent().get(0).getName())
  }

  @Test
  void saveReturnsDtoMappedFromSavedPlane() {
    final PlaneRepository planeRepository = mock(PlaneRepository)
    final PlaneMapper planeMapper = new PlaneMapper(new ModelMapper())
    final Plane savedPlane = new Plane(id: "plane-1", name: "Airbus A320")
    when(planeRepository.findByName("Airbus A320")).thenReturn(Optional.empty())
    when(planeRepository.save(any(Plane))).thenReturn(savedPlane)
    final PlaneServiceImpl planeService = new PlaneServiceImpl(
        planeRepository, planeMapper, new PageableResponseMapper())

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
    final PlaneServiceImpl planeService = new PlaneServiceImpl(
        planeRepository, new PlaneMapper(new ModelMapper()), new PageableResponseMapper())

    assertThrows(PlaneAlreadyExistsException, {
      planeService.save(new PlaneDto(name: "Airbus A320"))
    })
  }
}

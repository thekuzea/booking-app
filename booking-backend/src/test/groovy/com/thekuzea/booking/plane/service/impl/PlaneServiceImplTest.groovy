package com.thekuzea.booking.plane.service.impl

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

import com.thekuzea.booking.plane.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.plane.model.dto.PlaneResponseDto
import com.thekuzea.booking.plane.model.entity.Plane
import com.thekuzea.booking.plane.model.exception.PlaneAlreadyExistsException
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.plane.model.mapper.PlaneMapper
import com.thekuzea.booking.plane.repository.PlaneRepository

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

@CompileStatic
@ExtendWith(MockitoExtension)
class PlaneServiceImplTest {

  @Mock
  private PlaneRepository planeRepository

  @Mock
  private PlaneMapper planeMapper

  @Mock
  private PageableResponseMapper pageableResponseMapper

  @InjectMocks
  private PlaneServiceImpl planeService

  @Test
  @DisplayName("""
    GIVEN: A page containing planes
    WHEN: Retrieving all planes
    THEN: Return mapped plane data
    AND: Use the requested page
    """)
  void getAllReturnsPlaneDtos() {
    final PageRequest pageable = PageRequest.of(2, 1)
    final Plane plane = new Plane(id: "plane-1", name: "Airbus A320")
    final PlaneResponseDto planeDto = new PlaneResponseDto(id: "plane-1", name: "Airbus A320")
    final PageableResponseDto<PlaneResponseDto> response =
        new PageableResponseDto<PlaneResponseDto>(
            offset: 2, size: 1, totalItems: 3, content: [planeDto])
    when(planeRepository.findAll(pageable)).thenReturn(new PageImpl<Plane>([plane], pageable, 3))
    when(planeMapper.toPlaneResponseDto(plane)).thenReturn(planeDto)
    when(pageableResponseMapper.toPageableResponseDto(any())).thenReturn(response)

    final PageableResponseDto<PlaneResponseDto> planes = planeService.getAll(2, 1)

    assertEquals(1, planes.getContent().size())
    assertEquals(2, planes.getOffset())
    assertEquals(1, planes.getSize())
    assertEquals(3, planes.getTotalItems())
    assertEquals("plane-1", planes.getContent().get(0).getId())
    assertEquals("Airbus A320", planes.getContent().get(0).getName())
    verify(planeRepository).findAll(pageable)
    verify(planeMapper).toPlaneResponseDto(plane)
  }

  @Test
  @DisplayName("""
    GIVEN: A new plane
    WHEN: Saving it
    THEN: Return a response for the saved plane
    AND: Include the plane identifier and name
    """)
  void saveReturnsDtoMappedFromSavedPlane() {
    final PlaneDto request = new PlaneDto(name: "Airbus A320")
    final Plane plane = new Plane(name: "Airbus A320")
    final Plane savedPlane = new Plane(id: "plane-1", name: "Airbus A320")
    final PlaneResponseDto response = new PlaneResponseDto(id: "plane-1", name: "Airbus A320")
    when(planeMapper.toPlaneEntity(request)).thenReturn(plane)
    when(planeRepository.findByName("Airbus A320")).thenReturn(Optional.empty())
    when(planeRepository.save(any(Plane))).thenReturn(savedPlane)
    when(planeMapper.toPlaneResponseDto(savedPlane)).thenReturn(response)

    final PlaneResponseDto planeDto = planeService.save(request)

    assertEquals("plane-1", planeDto.getId())
    assertEquals("Airbus A320", planeDto.getName())
  }

  @Test
  @DisplayName("""
    GIVEN: A plane name that already exists
    WHEN: Saving the plane
    THEN: Throw a plane-already-exists exception
    AND: Reject the duplicate
    """)
  void saveThrowsWhenPlaneNameAlreadyExists() {
    final PlaneDto request = new PlaneDto(name: "Airbus A320")
    when(planeMapper.toPlaneEntity(request)).thenReturn(new Plane(name: "Airbus A320"))
    when(planeRepository.findByName("Airbus A320")).thenReturn(
        Optional.of(new Plane(id: "plane-1", name: "Airbus A320"))
    )

    assertThrows(PlaneAlreadyExistsException, {
      planeService.save(request)
    })
  }
}

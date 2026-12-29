package com.thekuzea.booking.plane.model.mapper

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.modelmapper.ModelMapper
import org.mockito.InjectMocks
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension

import com.thekuzea.booking.plane.model.dto.PlaneDto
import com.thekuzea.booking.plane.model.dto.PlaneResponseDto
import com.thekuzea.booking.plane.model.entity.Plane

import static org.junit.jupiter.api.Assertions.assertEquals

@CompileStatic
@ExtendWith(MockitoExtension)
class PlaneMapperTest {

  @Spy
  private ModelMapper modelMapper = new ModelMapper()

  @InjectMocks
  private PlaneMapper planeMapper

  @Test
  @DisplayName("""
    GIVEN: A plane DTO
    WHEN: Mapping it to an entity
    THEN: Preserve its name
    AND: Preserve its dimensions
    """)
  void toPlaneEntityMapsPlaneFields() {
    final PlaneDto dto = new PlaneDto(name: "Airbus A320", numberOfRows: 20, numberOfColumns: 6)

    final Plane result = planeMapper.toPlaneEntity(dto)

    assertEquals("Airbus A320", result.getName())
    assertEquals(20, result.getNumberOfRows())
    assertEquals(6, result.getNumberOfColumns())
  }

  @Test
  @DisplayName("""
    GIVEN: A plane entity
    WHEN: Mapping it to a response DTO
    THEN: Preserve its identifier
    AND: Preserve its name and dimensions
    """)
  void toPlaneResponseDtoMapsPlaneFields() {
    final Plane entity = new Plane(
        id: "plane-1", name: "Airbus A320", numberOfRows: 20, numberOfColumns: 6)

    final PlaneResponseDto result = planeMapper.toPlaneResponseDto(entity)

    assertEquals("plane-1", result.getId())
    assertEquals("Airbus A320", result.getName())
    assertEquals(20, result.getNumberOfRows())
    assertEquals(6, result.getNumberOfColumns())
  }
}

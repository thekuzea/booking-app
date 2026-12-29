package com.thekuzea.booking.trip.model.mapper

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.modelmapper.ModelMapper
import org.mockito.InjectMocks
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension

import com.thekuzea.booking.trip.model.dto.PassengerSeatDto
import com.thekuzea.booking.trip.model.entity.PassengerSeat

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

@CompileStatic
@ExtendWith(MockitoExtension)
class PassengerSeatMapperTest {

  @Spy
  private ModelMapper modelMapper = new ModelMapper()

  @InjectMocks
  private PassengerSeatMapper passengerSeatMapper

  @Test
  @DisplayName("""
    GIVEN: A passenger seat entity
    WHEN: Mapping it to a DTO
    THEN: Preserve its seat fields
    AND: Preserve assignment details
    """)
  void toPassengerSeatDtoMapsSeatFields() {
    final PassengerSeat entity = new PassengerSeat(
        column: 'B' as char, row: 3, isAvailable: true, assignedProfileUsername: "profile-1")

    final PassengerSeatDto result = passengerSeatMapper.toPassengerSeatDto(entity)

    assertEquals('B' as char, result.getColumn())
    assertEquals(3, result.getRow())
    assertTrue(result.getIsAvailable())
    assertEquals("profile-1", result.getAssignedProfileUsername())
  }
}

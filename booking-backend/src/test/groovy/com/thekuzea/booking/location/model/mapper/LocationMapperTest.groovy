package com.thekuzea.booking.location.model.mapper

import groovy.transform.CompileStatic
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.modelmapper.ModelMapper
import org.mockito.InjectMocks
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension

import com.thekuzea.booking.location.model.dto.LocationResponseDto
import com.thekuzea.booking.location.model.entity.Location

import static org.junit.jupiter.api.Assertions.assertEquals

@CompileStatic
@ExtendWith(MockitoExtension)
class LocationMapperTest {

  @Spy
  private ModelMapper modelMapper = new ModelMapper()

  @InjectMocks
  private LocationMapper locationMapper

  @Test
  @DisplayName("""
    GIVEN: A location entity
    WHEN: Mapping it to a response DTO
    THEN: Preserve its identifier
    AND: Preserve its country, city, and timezone
    """)
  void toLocationResponseDtoMapsLocationFields() {
    final Location entity = new Location(
        id: "location-1", country: "United Kingdom", city: "London", timezone: "Europe/London")

    final LocationResponseDto result = locationMapper.toLocationResponseDto(entity)

    assertEquals("location-1", result.getId())
    assertEquals("United Kingdom", result.getCountry())
    assertEquals("London", result.getCity())
    assertEquals("Europe/London", result.getTimezone())
  }
}

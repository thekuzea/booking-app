package com.thekuzea.booking.location.service.impl

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort

import com.thekuzea.booking.location.model.dto.LocationResponseDto
import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.location.model.entity.Location
import com.thekuzea.booking.location.model.mapper.LocationMapper
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.location.repository.LocationRepository

import static org.junit.jupiter.api.Assertions.assertSame
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

@ExtendWith(MockitoExtension)
class LocationServiceImplTest {

  @Mock
  private LocationRepository locationRepository

  @Mock
  private LocationMapper locationMapper

  @Mock
  private PageableResponseMapper pageableResponseMapper

  @InjectMocks
  private LocationServiceImpl locationService

  @Test
  @DisplayName("""
    GIVEN: A page containing locations
    WHEN: Retrieving all locations
    THEN: Return the pageable response
    AND: Map each location
    """)
  void getAllMapsLocationsAndReturnsPageableResponse() {
    final PageRequest pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "city"))
    final Location location = new Location(id: "location-1", city: "London")
    final LocationResponseDto locationDto = new LocationResponseDto(id: "location-1", city: "London")
    final PageableResponseDto<LocationResponseDto> response =
        new PageableResponseDto<LocationResponseDto>(content: [locationDto])
    when(locationRepository.findAll(pageable)).thenReturn(new PageImpl<Location>([location], pageable, 1))
    when(locationMapper.toLocationResponseDto(location)).thenReturn(locationDto)
    when(pageableResponseMapper.toPageableResponseDto(any())).thenReturn(response)

    final PageableResponseDto<LocationResponseDto> result = locationService.getAll(1, 2, "city", "asc")

    assertSame(response, result)
    verify(locationRepository).findAll(pageable)
    verify(locationMapper).toLocationResponseDto(location)
    verify(pageableResponseMapper).toPageableResponseDto(any())
  }

  @Test
  @DisplayName("""
    GIVEN: A descending sort order
    WHEN: Retrieving locations
    THEN: Request locations sorted in descending order
    """)
  void getAllSupportsDescendingSortOrder() {
    final PageRequest pageable = PageRequest.of(0, 25, Sort.by(Sort.Direction.DESC, "country"))
    final PageableResponseDto<LocationResponseDto> response =
        new PageableResponseDto<LocationResponseDto>(content: [])
    when(locationRepository.findAll(pageable)).thenReturn(new PageImpl<Location>([], pageable, 0))
    when(pageableResponseMapper.toPageableResponseDto(any())).thenReturn(response)

    final PageableResponseDto<LocationResponseDto> result = locationService.getAll(0, 25, "country", "desc")

    assertSame(response, result)
    verify(locationRepository).findAll(pageable)
  }
}

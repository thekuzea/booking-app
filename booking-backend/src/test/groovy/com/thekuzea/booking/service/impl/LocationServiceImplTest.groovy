package com.thekuzea.booking.service.impl

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

import com.thekuzea.booking.model.dto.LocationResponseDto
import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.model.entity.Location
import com.thekuzea.booking.model.mapper.LocationMapper
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.repository.LocationRepository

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
    final PageRequest pageable = PageRequest.of(1, 2)
    final Location location = new Location(id: "location-1", city: "London")
    final LocationResponseDto locationDto = new LocationResponseDto(id: "location-1", city: "London")
    final PageableResponseDto<LocationResponseDto> response =
        new PageableResponseDto<LocationResponseDto>(content: [locationDto])
    when(locationRepository.findAll(pageable)).thenReturn(new PageImpl<Location>([location], pageable, 1))
    when(locationMapper.toLocationResponseDto(location)).thenReturn(locationDto)
    when(pageableResponseMapper.toPageableResponseDto(any())).thenReturn(response)

    final PageableResponseDto<LocationResponseDto> result = locationService.getAll(1, 2)

    assertSame(response, result)
    verify(locationRepository).findAll(pageable)
    verify(locationMapper).toLocationResponseDto(location)
    verify(pageableResponseMapper).toPageableResponseDto(any())
  }
}

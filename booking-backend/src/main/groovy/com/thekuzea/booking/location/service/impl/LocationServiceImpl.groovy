package com.thekuzea.booking.location.service.impl

import groovy.transform.TupleConstructor
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.location.model.dto.LocationResponseDto
import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.location.model.entity.Location
import com.thekuzea.booking.location.model.mapper.LocationMapper
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.location.repository.LocationRepository
import com.thekuzea.booking.location.service.LocationService

@Service
@Transactional(readOnly = true)
@TupleConstructor(includeFields = true, defaults = false)
class LocationServiceImpl implements LocationService {

  private final LocationRepository locationRepository

  private final LocationMapper locationMapper

  private final PageableResponseMapper pageableResponseMapper

  @Override
  PageableResponseDto<LocationResponseDto> getAll(
      final int offset,
      final int size,
      final String sortField,
      final String sortOrder
  ) {
    final Sort.Direction direction = Sort.Direction.fromString(sortOrder)
    final PageRequest pageable = PageRequest.of(offset, size, Sort.by(direction, sortField))
    final Page<LocationResponseDto> page = locationRepository.findAll(pageable)
        .map { Location location -> locationMapper.toLocationResponseDto(location) }

    return pageableResponseMapper.toPageableResponseDto(page)
  }
}

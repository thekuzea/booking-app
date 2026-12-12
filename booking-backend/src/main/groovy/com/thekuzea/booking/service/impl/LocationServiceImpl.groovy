package com.thekuzea.booking.service.impl

import groovy.transform.TupleConstructor
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.model.dto.LocationResponseDto
import com.thekuzea.booking.model.entity.Location
import com.thekuzea.booking.model.mapper.LocationMapper
import com.thekuzea.booking.repository.LocationRepository
import com.thekuzea.booking.service.LocationService

@Service
@Transactional(readOnly = true)
@TupleConstructor(includeFields = true, defaults = false)
class LocationServiceImpl implements LocationService {

  private final LocationRepository locationRepository

  private final LocationMapper locationMapper

  @Override
  Page<LocationResponseDto> getAll(final int offset, final int size) {
    final PageRequest pageable = PageRequest.of(offset, size)
    return locationRepository.findAll(pageable)
        .map { Location location -> locationMapper.toLocationResponseDto(location) }
  }
}

package com.thekuzea.booking.plane.service.impl

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.plane.model.dto.PlaneDto
import com.thekuzea.booking.plane.model.dto.PlaneResponseDto
import com.thekuzea.booking.plane.model.entity.Plane
import com.thekuzea.booking.plane.model.exception.PlaneAlreadyExistsException
import com.thekuzea.booking.model.mapper.PageableResponseMapper
import com.thekuzea.booking.plane.model.mapper.PlaneMapper
import com.thekuzea.booking.plane.repository.PlaneRepository
import com.thekuzea.booking.plane.service.PlaneService

@Service
@Transactional(readOnly = true)
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class PlaneServiceImpl implements PlaneService {

  private final PlaneRepository planeRepository

  private final PlaneMapper planeMapper

  private final PageableResponseMapper pageableResponseMapper

  @Override
  PageableResponseDto<PlaneResponseDto> getAll(final int offset, final int size) {
    final PageRequest pageable = PageRequest.of(offset, size)
    final Page<PlaneResponseDto> page = planeRepository.findAll(pageable)
        .map { Plane plane -> planeMapper.toPlaneResponseDto(plane) }

    return pageableResponseMapper.toPageableResponseDto(page)
  }

  @Override
  @Transactional
  PlaneResponseDto save(final PlaneDto planeDto) {
    final Plane plane = planeMapper.toPlaneEntity(planeDto)
    if (planeRepository.findByName(plane.getName()).isPresent()) {
      throw new PlaneAlreadyExistsException(plane.getName())
    }

    final Plane savedPlane = planeRepository.save(plane)
    return planeMapper.toPlaneResponseDto(savedPlane)
  }
}

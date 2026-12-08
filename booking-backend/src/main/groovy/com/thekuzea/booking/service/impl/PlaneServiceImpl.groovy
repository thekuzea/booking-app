package com.thekuzea.booking.service.impl

import groovy.transform.TupleConstructor
import groovy.transform.CompileStatic
import org.springframework.stereotype.Service

import com.thekuzea.booking.model.dto.PlaneDto
import com.thekuzea.booking.model.dto.PlaneResponseDto
import com.thekuzea.booking.model.entity.Plane
import com.thekuzea.booking.model.exception.PlaneAlreadyExistsException
import com.thekuzea.booking.model.mapper.PlaneMapper
import com.thekuzea.booking.repository.PlaneRepository
import com.thekuzea.booking.service.PlaneService

@Service
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class PlaneServiceImpl implements PlaneService {

  private final PlaneRepository planeRepository

  private final PlaneMapper planeMapper

  @Override
  List<PlaneResponseDto> getAll() {
    return planeRepository.findAll()
        .collect { Plane plane -> planeMapper.toPlaneResponseDto(plane) }
  }

  @Override
  PlaneResponseDto save(final PlaneDto planeDto) {
    final Plane plane = planeMapper.toPlaneEntity(planeDto)
    if (planeRepository.findByName(plane.getName()).isPresent()) {
      throw new PlaneAlreadyExistsException(plane.getName())
    }

    final Plane savedPlane = planeRepository.save(plane)
    return planeMapper.toPlaneResponseDto(savedPlane)
  }
}

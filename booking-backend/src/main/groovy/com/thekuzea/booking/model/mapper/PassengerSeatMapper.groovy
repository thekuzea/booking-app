package com.thekuzea.booking.model.mapper

import groovy.transform.TupleConstructor
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.model.dto.PassengerSeatDto
import com.thekuzea.booking.model.entity.PassengerSeat

@Component
@TupleConstructor(includeFields = true, defaults = false)
class PassengerSeatMapper {

  private final ModelMapper mapper

  PassengerSeatDto toPassengerSeatDto(final PassengerSeat entity) {
    PassengerSeatDto dto = new PassengerSeatDto()
    mapper.map(entity, dto)
    return dto
  }
}

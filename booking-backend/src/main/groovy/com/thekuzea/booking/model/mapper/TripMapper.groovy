package com.thekuzea.booking.model.mapper

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.entity.PassengerSeat
import com.thekuzea.booking.model.entity.Trip

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class TripMapper {

  private final ModelMapper mapper

  private final PassengerSeatMapper passengerSeatMapper

  Trip toTripEntity(final TripDto dto) {
    final Trip entity = new Trip()
    mapper.map(dto, entity)
    return entity
  }

  TripResponseDto toTripResponseDto(final Trip entity) {
    final TripResponseDto dto = new TripResponseDto()
    mapper.map(entity, dto)

    dto.setPassengers(
        entity.getPassengerSeats()
            .collect { PassengerSeat passengerSeat -> passengerSeatMapper.toPassengerSeatDto(passengerSeat) } as Set
    )

    return dto
  }
}

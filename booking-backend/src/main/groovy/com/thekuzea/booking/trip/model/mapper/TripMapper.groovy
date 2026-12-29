package com.thekuzea.booking.trip.model.mapper

import java.time.ZoneId
import java.time.ZonedDateTime

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.trip.model.dto.TripDto
import com.thekuzea.booking.trip.model.dto.TripPlaneResponseDto
import com.thekuzea.booking.trip.model.dto.TripResponseDto
import com.thekuzea.booking.trip.model.entity.PassengerSeat
import com.thekuzea.booking.trip.model.entity.Trip
import com.thekuzea.booking.trip.model.value.TripPlaneDetails

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class TripMapper {

  private final ModelMapper mapper

  private final PassengerSeatMapper passengerSeatMapper

  Trip toTripEntity(final TripDto dto) {
    final Trip entity = new Trip()
    mapper.map(dto, entity)

    if (dto.getDepartureTimestamp() != null) {
      entity.setDepartureTimestamp(dto.getDepartureTimestamp().toInstant())
    }
    if (dto.getArrivalTimestamp() != null) {
      entity.setArrivalTimestamp(dto.getArrivalTimestamp().toInstant())
    }

    return entity
  }

  TripResponseDto toTripResponseDto(
      final Trip entity,
      final TripPlaneDetails plane,
      final String departureLocationTimezone,
      final String arrivalLocationTimezone
  ) {
    final TripResponseDto dto = new TripResponseDto()
    mapper.map(entity, dto)

    dto.setDepartureTimestamp(ZonedDateTime.ofInstant(entity.getDepartureTimestamp(), ZoneId.of(departureLocationTimezone)))
    dto.setArrivalTimestamp(ZonedDateTime.ofInstant(entity.getArrivalTimestamp(), ZoneId.of(arrivalLocationTimezone)))

    if (plane != null) {
      dto.setPlane(new TripPlaneResponseDto(
          id: plane.getId(),
          name: plane.getName(),
          numberOfRows: plane.getNumberOfRows(),
          numberOfColumns: plane.getNumberOfColumns()
      ))
    }

    dto.setPassengers(
        entity.getPassengerSeats()
            .collect { PassengerSeat passengerSeat -> passengerSeatMapper.toPassengerSeatDto(passengerSeat) } as Set
    )

    return dto
  }
}

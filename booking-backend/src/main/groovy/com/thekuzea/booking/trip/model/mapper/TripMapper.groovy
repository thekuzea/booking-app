package com.thekuzea.booking.trip.model.mapper

import java.time.ZoneId
import java.time.ZonedDateTime

import groovy.transform.CompileStatic
import groovy.transform.TupleConstructor
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.trip.model.dto.TripDto
import com.thekuzea.booking.trip.model.dto.TripResponseDto
import com.thekuzea.booking.location.model.entity.Location
import com.thekuzea.booking.trip.model.entity.PassengerSeat
import com.thekuzea.booking.plane.model.entity.Plane
import com.thekuzea.booking.trip.model.entity.Trip
import com.thekuzea.booking.location.model.exception.LocationNotFoundException
import com.thekuzea.booking.plane.model.exception.PlaneNotFoundException
import com.thekuzea.booking.location.repository.LocationRepository
import com.thekuzea.booking.plane.repository.PlaneRepository

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class TripMapper {

  private final ModelMapper mapper

  private final PassengerSeatMapper passengerSeatMapper

  private final PlaneRepository planeRepository

  private final LocationRepository locationRepository

  Trip toTripEntity(final TripDto dto) {
    final Trip entity = new Trip()
    mapper.map(dto, entity)

    final String planeId = dto.getPlaneId()
    if (planeId != null) {
      final Plane plane = planeRepository.findById(planeId)
          .orElseThrow(() -> new PlaneNotFoundException(planeId))
      entity.setPlane(plane)
    }

    if (dto.getDepartureTimestamp() != null) {
      entity.setDepartureTimestamp(dto.getDepartureTimestamp().toInstant())
    }
    if (dto.getArrivalTimestamp() != null) {
      entity.setArrivalTimestamp(dto.getArrivalTimestamp().toInstant())
    }

    return entity
  }

  TripResponseDto toTripResponseDto(final Trip entity) {
    final TripResponseDto dto = new TripResponseDto()
    mapper.map(entity, dto)

    final String departureLocationTimezone = getLocationTimezone(entity.getCountryOfDeparture(), entity.getCityOfDeparture())
    dto.setDepartureTimestamp(ZonedDateTime.ofInstant(entity.getDepartureTimestamp(), ZoneId.of(departureLocationTimezone)))

    final String arrivalLocationTimezone = getLocationTimezone(entity.getCountryOfArrival(), entity.getCityOfArrival())
    dto.setArrivalTimestamp(ZonedDateTime.ofInstant(entity.getArrivalTimestamp(), ZoneId.of(arrivalLocationTimezone)))

    dto.setPassengers(
        entity.getPassengerSeats()
            .collect { PassengerSeat passengerSeat -> passengerSeatMapper.toPassengerSeatDto(passengerSeat) } as Set
    )

    return dto
  }

  private String getLocationTimezone(final String country, final String city) {
    return locationRepository.findByCountryAndCity(country, city)
        .map { Location location -> location.getTimezone() }
        .orElseThrow(() -> new LocationNotFoundException(country, city))
  }
}

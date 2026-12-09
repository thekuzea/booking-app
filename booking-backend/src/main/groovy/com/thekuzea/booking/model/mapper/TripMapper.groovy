package com.thekuzea.booking.model.mapper

import groovy.transform.TupleConstructor
import groovy.transform.CompileStatic
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.model.dto.TripDto
import com.thekuzea.booking.model.dto.TripResponseDto
import com.thekuzea.booking.model.entity.Profile
import com.thekuzea.booking.model.entity.Trip

@Component
@TupleConstructor(includeFields = true, defaults = false)
@CompileStatic
class TripMapper {

  private final PlaneMapper planeMapper

  private final ProfileMapper profileMapper

  private final ModelMapper mapper = new ModelMapper()

  Trip toTripEntity(final TripDto dto) {
    final Trip entity = new Trip()
    entity.setCountryOfDeparture(dto.getCountryOfDeparture())
    entity.setCityOfDeparture(dto.getCityOfDeparture())
    entity.setDepartureTimestamp(dto.getDepartureTimestamp())
    entity.setCountryOfArrival(dto.getCountryOfArrival())
    entity.setCityOfArrival(dto.getCityOfArrival())
    entity.setArrivalTimestamp(dto.getArrivalTimestamp())
    entity.setTripClass(dto.getTripClass())

    if (dto.getPlane() != null) {
      entity.setPlane(planeMapper.toPlaneEntity(dto.getPlane()))
    }

    if (dto.getPassengers() != null) {
      final Map<Integer, Profile> passengers = new HashMap<>()
      for (Map.Entry<Integer, RegistrationProfileResponseDto> passenger : dto.getPassengers().entrySet()) {
        passengers.put(passenger.getKey(), profileMapper.toProfileEntity(passenger.getValue()))
      }
      entity.setPassengers(passengers)
    }

    return entity
  }

  TripResponseDto toTripResponseDto(final Trip entity) {
    final TripResponseDto dto = new TripResponseDto()
    mapper.map(entity, dto)

    if (entity.getPlane() != null) {
      dto.setPlane(planeMapper.toPlaneResponseDto(entity.getPlane()))
    }

    if (entity.getPassengers() != null) {
      dto.setPassengers(new HashMap<>())

      for (Map.Entry<Integer, Profile> passenger : entity.getPassengers().entrySet()) {
        final RegistrationProfileResponseDto passengerDto =
            profileMapper.toRegistrationProfileResponse(passenger.getValue())

        dto.getPassengers().put(passenger.getKey(), passengerDto)
      }
    }

    return dto
  }
}

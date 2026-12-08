package com.thekuzea.booking.model.mapper

import groovy.transform.TupleConstructor
import groovy.transform.CompileStatic
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Component

import com.thekuzea.booking.model.dto.RegistrationProfileResponseDto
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

package com.thekuzea.booking.contract

import io.restassured.module.mockmvc.RestAssuredMockMvc
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc

import com.thekuzea.booking.location.model.dto.LocationResponseDto
import com.thekuzea.booking.model.dto.PageableResponseDto
import com.thekuzea.booking.plane.model.dto.PlaneResponseDto
import com.thekuzea.booking.user.model.dto.RegistrationProfileResponseDto
import com.thekuzea.booking.trip.model.dto.TripResponseDto
import com.thekuzea.booking.trip.model.dto.TripSearchDto
import com.thekuzea.booking.user.service.AuthenticationService
import com.thekuzea.booking.location.service.LocationService
import com.thekuzea.booking.plane.service.PlaneService
import com.thekuzea.booking.user.service.ProfileService
import com.thekuzea.booking.trip.service.TripService

import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.anyInt
import static org.mockito.ArgumentMatchers.anyString
import static org.mockito.Mockito.when

@SpringBootTest(properties = ['booking.security.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY='])
@AutoConfigureMockMvc(addFilters = false)
abstract class ContractBase {

  @Autowired
  private MockMvc mockMvc

  @MockitoBean
  private AuthenticationService authenticationService

  @MockitoBean
  private LocationService locationService

  @MockitoBean
  private PlaneService planeService

  @MockitoBean
  private ProfileService profileService

  @MockitoBean
  private TripService tripService

  @MockitoBean
  private UserDetailsService userDetailsService

  @BeforeEach
  void configureContractTest() {
    RestAssuredMockMvc.mockMvc(mockMvc)
    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
        'admin', 'unused', [new SimpleGrantedAuthority('ROLE_ADMIN')]))

    defineAuthServiceMocks()
    defineProfileServiceMocks()
    definePlaneServiceMocks()
    defineLocationServiceMocks()
    defineTripServiceMocks()
  }

  @org.junit.jupiter.api.AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext()
  }

  void defineAuthServiceMocks() {
    when(authenticationService.generateToken(any())).thenReturn('contract-token')
  }

  void defineProfileServiceMocks() {
    when(profileService.register(any())).thenReturn(new RegistrationProfileResponseDto(
        username: 'jane.doe',
        firstName: 'Jane',
        lastName: 'Doe',
        email: 'jane.doe@example.com',
        phoneNumber: '+12025550123',
        role: 'USER'
    ))
  }

  void definePlaneServiceMocks() {
    when(planeService.getAll(anyInt(), anyInt())).thenAnswer { invocation ->
      new PageableResponseDto<PlaneResponseDto>(
          offset: invocation.getArgument(0),
          size: invocation.getArgument(1),
          totalItems: 1,
          content: [new PlaneResponseDto(id: 'plane-1', name: 'Airbus A320', numberOfRows: 20, numberOfColumns: 6)]
      )
    }

    when(planeService.save(any())).thenReturn(
        new PlaneResponseDto(id: 'plane-1', name: 'Airbus A320', numberOfRows: 20, numberOfColumns: 6)
    )
  }

  void defineLocationServiceMocks() {
    when(locationService.getAll(anyInt(), anyInt(), anyString(), anyString())).thenAnswer { invocation ->
      new PageableResponseDto<LocationResponseDto>(
          offset: invocation.getArgument(0),
          size: invocation.getArgument(1),
          totalItems: 1,
          content: [new LocationResponseDto(id: 'location-1', country: 'United States', city: 'New York', timezone: 'America/New_York')]
      )
    }
  }

  void defineTripServiceMocks() {
    when(tripService.getAll(anyInt(), anyInt())).thenAnswer { invocation ->
      new PageableResponseDto<TripResponseDto>(
          offset: invocation.getArgument(0),
          size: invocation.getArgument(1),
          totalItems: 1,
          content: [sampleTrip()]
      )
    }

    when(tripService.getSpecifiedTrip(any(TripSearchDto), anyInt(), anyInt())).thenAnswer { invocation ->
      new PageableResponseDto<TripResponseDto>(
          offset: invocation.getArgument(1),
          size: invocation.getArgument(2),
          totalItems: 1,
          content: [sampleTrip()]
      )
    }
    when(tripService.save(any())).thenReturn(sampleTrip())
    when(tripService.update(any(), any())).thenReturn(sampleTrip())
  }

  protected static TripResponseDto sampleTrip() {
    return new TripResponseDto(id: 'trip-1', cityOfDeparture: 'New York', cityOfArrival: 'London')
  }
}

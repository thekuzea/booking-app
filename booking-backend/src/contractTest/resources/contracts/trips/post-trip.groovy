package contracts.trips

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Creates a trip'

  request {
    method POST()
    url('/trips')
    headers {
      contentType(applicationJson())
    }
    body([
        countryOfDeparture: 'United States',
        cityOfDeparture: 'New York',
        departureTimestamp: '2026-01-01T10:00:00Z',
        countryOfArrival: 'United Kingdom',
        cityOfArrival: 'London',
        arrivalTimestamp: '2026-01-01T20:00:00Z',
        isOneway: true,
        tripClass: 'ECONOMY'
    ])
  }

  response {
    status CREATED()
    headers {
      contentType(applicationJson())
    }
    body([id: 'trip-1', cityOfDeparture: 'New York', cityOfArrival: 'London'])
  }
}

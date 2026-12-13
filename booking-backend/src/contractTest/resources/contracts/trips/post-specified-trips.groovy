package contracts.trips

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Returns trips matching the specified itinerary'

  request {
    method POST()
    url('/trips/specified')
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
    status OK()
    headers {
      contentType(applicationJson())
    }
    body([
        ONEWAY: [[id: 'trip-1', cityOfDeparture: 'New York', cityOfArrival: 'London']]
    ])
  }
}

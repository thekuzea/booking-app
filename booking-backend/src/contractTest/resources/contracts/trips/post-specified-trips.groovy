package contracts.trips

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Returns a page of trips matching the specified itinerary'

  request {
    method POST()
    urlPath('/trips/specified') {
      queryParameters {
        parameter 'offset', 0
        parameter 'size', 25
      }
    }
    headers {
      contentType(applicationJson())
    }
    body([
        countryOfDeparture: 'United States',
        cityOfDeparture: 'New York',
        countryOfArrival: 'United Kingdom',
        cityOfArrival: 'London',
        isOneway: true
    ])
  }

  response {
    status OK()
    headers {
      contentType(applicationJson())
    }
    body([
        offset: 0,
        size: 25,
        totalItems: 1,
        content: [[id: 'trip-1', cityOfDeparture: 'New York', cityOfArrival: 'London']]
    ])
  }
}

package contracts.trips

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Returns a page of trips for the requested offset and size'

  request {
    method GET()
    urlPath('/trips') {
      queryParameters {
        parameter 'offset', 1
        parameter 'size', 10
      }
    }
  }

  response {
    status OK()
    headers {
      contentType(applicationJson())
    }
    body([
        offset: 1,
        size: 10,
        totalItems: 1,
        content: [[id: 'trip-1', cityOfDeparture: 'New York', cityOfArrival: 'London']]
    ])
  }
}

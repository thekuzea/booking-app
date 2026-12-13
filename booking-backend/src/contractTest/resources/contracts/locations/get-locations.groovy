package contracts.locations

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Returns a page of locations using default pagination'

  request {
    method GET()
    url('/locations')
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
        content: [[id: 'location-1', country: 'United States', city: 'New York', timezone: 'America/New_York']]
    ])
  }
}

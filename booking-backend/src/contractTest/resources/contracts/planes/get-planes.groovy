package contracts.planes

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Returns a page of planes for the requested offset and size'

  request {
    method GET()
    urlPath('/planes') {
      queryParameters {
        parameter 'offset', 2
        parameter 'size', 5
      }
    }
  }

  response {
    status OK()
    headers {
      contentType(applicationJson())
    }
    body([
        offset: 2,
        size: 5,
        totalItems: 1,
        content: [[id: 'plane-1', name: 'Airbus A320', numberOfRows: 20, numberOfColumns: 6]]
    ])
  }
}

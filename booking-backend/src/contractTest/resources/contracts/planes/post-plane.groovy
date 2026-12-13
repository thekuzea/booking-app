package contracts.planes

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Creates a plane'

  request {
    method POST()
    url('/planes')
    headers {
      contentType(applicationJson())
    }
    body([
        name: 'Airbus A320',
        numberOfRows: 20,
        numberOfColumns: 6
    ])
  }

  response {
    status CREATED()
    headers {
      contentType(applicationJson())
    }
    body([
        id: 'plane-1',
        name: 'Airbus A320',
        numberOfRows: 20,
        numberOfColumns: 6
    ])
  }
}

package contracts.trips

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Books a trip for a profile'

  request {
    method POST()
    url('/trips/book-for-profile')
    headers {
      contentType(applicationJson())
    }
    body([
        tripId: 'trip-1',
        profileId: 'profile-1',
        column: 'A',
        row: 1
    ])
  }

  response {
    status ACCEPTED()
  }
}

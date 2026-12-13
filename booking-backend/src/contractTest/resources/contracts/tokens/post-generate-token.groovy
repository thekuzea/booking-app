package contracts.tokens

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Generates an authentication token'

  request {
    method POST()
    url('/tokens/generate-token')
    headers {
      contentType(applicationJson())
    }
    body([
        username: 'jane.doe',
        password: 'password'
    ])
  }

  response {
    status OK()
    headers {
      contentType(applicationJson())
    }
    body([token: 'contract-token'])
  }
}

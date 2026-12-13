package contracts.profiles

import org.springframework.cloud.contract.spec.Contract

Contract.make {
  description 'Registers a profile'

  request {
    method POST()
    url('/profiles/registration')
    headers {
      contentType(applicationJson())
    }
    body([
        username: 'jane.doe',
        firstName: 'Jane',
        lastName: 'Doe',
        email: 'jane.doe@example.com',
        password: 'password',
        confirmPassword: 'password',
        phoneNumber: '+12025550123'
    ])
  }

  response {
    status CREATED()
    headers {
      contentType(applicationJson())
    }
    body([
        username: 'jane.doe',
        firstName: 'Jane',
        lastName: 'Doe',
        email: 'jane.doe@example.com',
        phoneNumber: '+12025550123',
        role: 'USER'
    ])
  }
}
